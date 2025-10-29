package omnibox.springframework.security.propagation;

import omnibox.springframework.restadapter.InternalServiceClientHttpRequestInterceptor;
import omnibox.springframework.security.AppSecurityContext;
import omnibox.springframework.security.SecurityHeader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Propagating the custom security headers on REST calls.
 */
@Component
public class RestSecurityInterceptor implements InternalServiceClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        HttpHeaders requestHeaders = request.getHeaders();
        addHeader(requestHeaders, SecurityHeader.LIB_VERSION, AppSecurityContext.getLibVersion());
        return execution.execute(request, body);
    }

    private void addHeader(HttpHeaders requestHeaders, SecurityHeader securityHeader, String headerValue) {
        requestHeaders.add(securityHeader.getHeader(), headerValue);
    }
}
