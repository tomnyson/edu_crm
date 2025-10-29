package omnibox.springframework.restadapter.propagation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.mock.http.client.MockClientHttpRequest;

import java.io.IOException;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenericRequestHeaderInterceptorUnitTest {

    @InjectMocks
    private GenericRequestHeaderInterceptor genericRequestHeaderInterceptor;

    @Test
    void intercept_languageSet_acceptLanguageHeaderSet() throws IOException {
        //given
        final MockClientHttpRequest request = new MockClientHttpRequest();
        mockStatic(LocaleContextHolder.class);
        when(LocaleContextHolder.getLocale()).thenReturn(Locale.ENGLISH);


        //when
        genericRequestHeaderInterceptor.intercept(request, null, mock(ClientHttpRequestExecution.class));

        //then
        assertThat(request.getHeaders()).containsKey(HttpHeaders.ACCEPT_LANGUAGE);
        assertThat(request.getHeaders().get(HttpHeaders.ACCEPT_LANGUAGE)).containsExactly(Locale.ENGLISH.getLanguage());
    }

}