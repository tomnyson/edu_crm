package omnibox.springframework.restadapter;

import lombok.RequiredArgsConstructor;
import omnibox.springframework.restadapter.propagation.GenericRequestHeaderInterceptor;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslOptions;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Providing initialized {@link RestTemplate} objects with all the necessary underlying Apache HttpClient customizations.
 */
@Component
@RequiredArgsConstructor
public class RestTemplateFactory {
    public static final Boolean INTERNAL_CLIENT = true;
    public static final Boolean EXTERNAL_CLIENT = false;

    private final GenericRequestHeaderInterceptor genericRequestHeaderInterceptor;
    private final List<InternalServiceClientHttpRequestInterceptor> internalServiceClientHttpRequestInterceptors;
    private final List<ThirdPartyServiceClientHttpRequestInterceptor> thirdPartyServiceClientHttpRequestInterceptors;

    public RestTemplate newInstance(Boolean isInternalClient, SslBundle sslBundle, long connectTimeoutInMillis, long requestTimeoutInMillis, long readTimeoutInMillis, int maxConnections) {
        return newInstance(isInternalClient, sslBundle, connectTimeoutInMillis, requestTimeoutInMillis, readTimeoutInMillis, maxConnections, null);
    }

    public RestTemplate newInstance(Boolean isInternalClient, SslBundle sslBundle, long connectTimeoutInMillis, long requestTimeoutInMillis, long readTimeoutInMillis, int maxConnections, Function<HttpClientBuilder, HttpClientBuilder> httpClientBuilderCustomizer) {
        final List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();
        interceptors.add(genericRequestHeaderInterceptor);
        if (isInternalClient) {
            interceptors.addAll(internalServiceClientHttpRequestInterceptors);
        } else {
            interceptors.addAll(thirdPartyServiceClientHttpRequestInterceptors);
        }

        return new RestTemplateBuilder()
                .interceptors(interceptors)
                .setSslBundle(sslBundle)
                .setReadTimeout(Duration.ofMillis(readTimeoutInMillis))
                .setConnectTimeout(Duration.ofMillis(connectTimeoutInMillis))
                .requestFactory(settings -> getRequestFactory(settings, maxConnections, Timeout.ofMilliseconds(requestTimeoutInMillis), httpClientBuilderCustomizer))
                .build();
    }

    private HttpComponentsClientHttpRequestFactory getRequestFactory(ClientHttpRequestFactorySettings settings, int maxConnections, Timeout requestTimeout, Function<HttpClientBuilder, HttpClientBuilder> httpClientBuilderCustomizer) {
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(createHttpClient(settings.readTimeout(), settings.sslBundle(), maxConnections, requestTimeout, httpClientBuilderCustomizer));
        PropertyMapper map = PropertyMapper.get().alwaysApplyingWhenNonNull();
        map.from(settings::connectTimeout).asInt(Duration::toMillis).to(requestFactory::setConnectTimeout);
        map.from(settings::bufferRequestBody).to(requestFactory::setBufferRequestBody);
        return requestFactory;
    }

    private HttpClient createHttpClient(Duration readTimeout, SslBundle sslBundle, int maxConnections, Timeout requestTimeout, Function<HttpClientBuilder, HttpClientBuilder> httpClientBuilderCustomizer) {
        PoolingHttpClientConnectionManagerBuilder connectionManagerBuilder = PoolingHttpClientConnectionManagerBuilder
                .create();
        if (readTimeout != null) {
            SocketConfig socketConfig = SocketConfig.custom()
                    .setSoTimeout((int) readTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .build();
            connectionManagerBuilder.setDefaultSocketConfig(socketConfig);
        }
        if (sslBundle != null) {
            SslOptions options = sslBundle.getOptions();
            SSLConnectionSocketFactory socketFactory = new SSLConnectionSocketFactory(sslBundle.createSslContext(),
                    options.getEnabledProtocols(), options.getCiphers(), new DefaultHostnameVerifier());
            connectionManagerBuilder.setSSLSocketFactory(socketFactory);
        }
        PoolingHttpClientConnectionManager connectionManager = connectionManagerBuilder.build();
        connectionManager.setMaxTotal(maxConnections);
        connectionManager.setDefaultMaxPerRoute(maxConnections);

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(requestTimeout)
                .build();

        final HttpClientBuilder httpClientBuilder = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .setConnectionManager(connectionManager);

        if (httpClientBuilderCustomizer != null) {
            httpClientBuilderCustomizer.apply(httpClientBuilder);
        }

        return httpClientBuilder
                .build();
    }
}
