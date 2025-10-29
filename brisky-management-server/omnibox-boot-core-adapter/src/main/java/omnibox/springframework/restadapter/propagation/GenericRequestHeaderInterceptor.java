package omnibox.springframework.restadapter.propagation;

import lombok.NonNull;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

/**
 * Propagating generic model headers (e.g. acceptLanguage) on REST calls.
 */
@Component
public class GenericRequestHeaderInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public @NonNull ClientHttpResponse intercept(HttpRequest request, byte @NonNull [] body, ClientHttpRequestExecution execution) throws IOException {
        HttpHeaders requestHeaders = request.getHeaders();
        requestHeaders.setAcceptLanguage(Collections.singletonList(new Locale.LanguageRange(LocaleContextHolder.getLocale().toLanguageTag())));
        return execution.execute(request, body);
    }
}
