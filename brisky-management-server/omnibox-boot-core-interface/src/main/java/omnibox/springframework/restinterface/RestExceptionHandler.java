package omnibox.springframework.restinterface;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.exceptions.ResourceNotFoundException;
import omnibox.springframework.restinterface.exceptions.UnauthorizedResourceAccessException;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.lang.reflect.UndeclaredThrowableException;

@Log4j2
@ControllerAdvice
@RequiredArgsConstructor
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String TECHNICAL_ERROR_MSG = "internal technical error";
    private static final String ERROR_ID_PREFIX = "Exception ID: ERR-";
    private static final int ERROR_ID_LENGTH = 8;

    private static String appendErrorIdToMessage() {
        return String.format("%s%s %s",
                ERROR_ID_PREFIX,
                RandomStringUtils.randomAlphanumeric(ERROR_ID_LENGTH).toLowerCase(),
                RestExceptionHandler.TECHNICAL_ERROR_MSG);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnsupportedException(Exception ex, WebRequest webRequest) {
        var coreException = unwrapException(ex);
        var statusCode = getStatusCode(coreException);
        // unsupported exceptions, wrapped by default technical exceptions
        var errorResponse = toErrorResponse(statusCode,
                appendErrorIdToMessage(),
                coreException.getClass().getSimpleName(),
                coreException.getMessage());
        return handleExceptionInternal(ex, errorResponse, HttpHeaders.EMPTY, HttpStatus.valueOf(statusCode), webRequest);
    }

    private static int getStatusCode(Throwable unsupportedException) {
        if (unsupportedException instanceof UnauthorizedResourceAccessException) {
            return HttpStatus.UNAUTHORIZED.value();
        } else if (unsupportedException instanceof ResourceNotFoundException) {
            return HttpStatus.NOT_FOUND.value();
        } else if (unsupportedException instanceof AccessDeniedException) {
            return HttpStatus.FORBIDDEN.value();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Object> handleRestClientException(RestClientException clientException, WebRequest webRequest) {
        // handle REST client exceptions from external services
        var errorResponse = toErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                appendErrorIdToMessage(),
                clientException.getClass().getSimpleName(),
                clientException.getMessage());
        return handleExceptionInternal(clientException, errorResponse, HttpHeaders.EMPTY, HttpStatus.INTERNAL_SERVER_ERROR, webRequest);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Object> handleResponseStatusException(ResponseStatusException exception, WebRequest webRequest) {
        // handle ResponseStatusException
        var errorResponse = toErrorResponse(exception.getStatusCode().value(),
                translateMessage(exception.getReason()),
                exception.getReason(),
                exception.getReason());
        return handleExceptionInternal(exception, errorResponse, HttpHeaders.EMPTY, exception.getStatusCode(), webRequest);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(@NonNull Exception ex,
                                                             @Nullable Object body,
                                                             @NonNull HttpHeaders headers,
                                                             HttpStatusCode statusCode,
                                                             @NonNull WebRequest request) {
        log.error("An exceptions occurred while processing the model: ", ex);
        log.debug("Exception mapped to REST response: {}", body);
        return new ResponseEntity<>(body, HttpStatus.valueOf(statusCode.value()));
    }

    private static Throwable unwrapException(Throwable throwable) {
        var coreException = throwable;
        int counter = 0;
        Throwable tmp;
        while ((tmp = tryUnwrap(coreException)) != null) {    //NOSONAR
            coreException = tmp;
            if (counter > 100) {
                log.error("failed to unwind throwable to extract UndeclaredThrowableException. stopping after "
                        + counter + " iterations of causedBy's", throwable);
                break;
            }
            counter++;
        }
        return coreException;
    }

    private static Throwable tryUnwrap(Throwable e) {
        Throwable c = null;
        // Unwrap UndeclaredThrowableException given by Resilience4j
        if (e instanceof UndeclaredThrowableException) {
            c = e.getCause();
        }
        // The reference comparison is to make sure that we don't loop needlessly when `e.cause == e`
        if (c != e) {
            return c;
        }
        return null;
    }

    private static ErrorResponse toErrorResponse(int httpStatusCode,
                                                 String message,
                                                 String messageKey,
                                                 String reason) {
        return ErrorResponse.builder()
                .httpStatus(httpStatusCode)
                .message(message)
                .messageKey(messageKey)
                .reason(reason)
                .build();
    }

    private String translateMessage(String reason) {
        if (StringUtils.isBlank(reason)) {
            return null;
        }
        return reason;
    }
}
