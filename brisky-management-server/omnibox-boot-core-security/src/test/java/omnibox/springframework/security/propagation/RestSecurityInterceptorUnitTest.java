package omnibox.springframework.security.propagation;

import omnibox.springframework.security.AppSecurityContext;
import omnibox.springframework.security.SecurityHeader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.mock.http.client.MockClientHttpRequest;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestSecurityInterceptorUnitTest {

    private final RestSecurityInterceptor restSecurityInterceptor = new RestSecurityInterceptor();

    @BeforeAll
    static void beforeAll() {
        mockStatic(AppSecurityContext.class);
    }

    @Test
    void securityInterceptor_addsAppLibVersionHeader() throws IOException {
        //given
        final String headerValue = "libVersion";
        when(AppSecurityContext.getLibVersion()).thenReturn(headerValue);
        final HttpRequest request = new MockClientHttpRequest();

        //when
        restSecurityInterceptor.intercept(request, null, mock(ClientHttpRequestExecution.class));

        //then
        assertThat(Objects.requireNonNull(request.getHeaders().get(SecurityHeader.LIB_VERSION.getHeader())).get(0)).isSameAs(headerValue);
    }

    @Test
    void securityInterceptor_addsEachHeaderDefined() throws IOException {
        //given
        final HttpRequest request = new MockClientHttpRequest();

        //when
        restSecurityInterceptor.intercept(request, null, mock(ClientHttpRequestExecution.class));

        //then
        final List<String> headers = Arrays.stream(SecurityHeader.values())
                .map(SecurityHeader::getHeader)
                .collect(Collectors.toList());
        assertThat(request.getHeaders()).containsOnlyKeys(headers);
    }

}