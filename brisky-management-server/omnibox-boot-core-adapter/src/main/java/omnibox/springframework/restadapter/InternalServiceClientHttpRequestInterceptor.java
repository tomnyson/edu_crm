package omnibox.springframework.restadapter;

import org.springframework.http.client.ClientHttpRequestInterceptor;

/**
 * Marker interface to mark an interceptor which is meant to be used on a {@link org.springframework.web.client.RestTemplate}
 * object which is targeting an internal services.
 */
public interface InternalServiceClientHttpRequestInterceptor extends ClientHttpRequestInterceptor {
}
