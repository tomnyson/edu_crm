package omnibox.springframework.restinterface.exceptions;

public class UnauthorizedResourceAccessException extends BusinessException {
    public UnauthorizedResourceAccessException(String message) {
        super(message);
    }
}
