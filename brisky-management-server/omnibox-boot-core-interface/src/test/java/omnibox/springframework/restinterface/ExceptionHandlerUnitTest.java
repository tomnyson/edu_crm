package omnibox.springframework.restinterface;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.SAXException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExceptionHandlerUnitTest {
    private static final String DEFAULT_MSG_KEY = "default_msg_key";

    private RestExceptionHandler restExceptionHandler;

    @Mock
    private WebRequest webRequest;

    @Mock
    private MessageSource messageSource;

    @BeforeEach
    public void setUp() {
        restExceptionHandler = new RestExceptionHandler();
    }

    @Test
    public void handleException_responseStatusExceptionWithReasonAsMessageKey() {
        String translatedMessage = "Translated Message";
        when(messageSource.getMessage(eq(DEFAULT_MSG_KEY), isNull(), any())).thenReturn(translatedMessage);

        //when introduce responseStatusException with status code: new ResponseStatusException(httpStatus, msg)
        var response = restExceptionHandler.handleResponseStatusException(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, DEFAULT_MSG_KEY), webRequest);
        //then expects correct status code & ErrorResponse
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        var errorResponse = (ErrorResponse) response.getBody();
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.getMessage()).isEqualTo(translatedMessage);
        assertThat(errorResponse.getReason()).isEqualTo(DEFAULT_MSG_KEY);
        assertThat(errorResponse.getMessageKey()).isEqualTo(DEFAULT_MSG_KEY);
    }

    @Test
    public void handleException_restClientException() {
        //when introduce client exceptions: new RestClientException(msg, throwable)
        var response =
                restExceptionHandler.handleRestClientException(new RestClientException(DEFAULT_MSG_KEY, new Throwable()), webRequest);

        //then expects 500: INTERNAL_SERVER_ERROR & correct ErrorResponse
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        var errorResponse = (ErrorResponse) response.getBody();
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.getMessage()).contains("internal technical error");
        assertThat(errorResponse.getMessage()).contains("Exception ID: ERR-");
        assertThat(errorResponse.getReason()).isEqualTo(DEFAULT_MSG_KEY);
        assertThat(errorResponse.getMessageKey()).isEqualTo(RestClientException.class.getSimpleName());
    }

    @Test
    public void handleException_unsupportedException() {
        //when introduce unsupported exceptions
        var response = restExceptionHandler.handleUnsupportedException(new SAXException(DEFAULT_MSG_KEY), webRequest);

        //then expects 500: INTERNAL_SERVER_ERROR & correct ErrorResponse with Error ID
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        var errorResponse = (ErrorResponse) response.getBody();
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.getMessage()).contains("internal technical error");
        assertThat(errorResponse.getMessage()).contains("Exception ID: ERR-");
        assertThat(errorResponse.getReason()).isEqualTo(DEFAULT_MSG_KEY);
        assertThat(errorResponse.getMessageKey()).isEqualTo(SAXException.class.getSimpleName());
    }
}
