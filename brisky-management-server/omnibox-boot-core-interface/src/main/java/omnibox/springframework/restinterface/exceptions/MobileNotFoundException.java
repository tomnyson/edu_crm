package omnibox.springframework.restinterface.exceptions;

import org.springframework.security.core.AuthenticationException;

public class MobileNotFoundException extends AuthenticationException {
    public MobileNotFoundException(String msg) {
        super(msg);
    }
}
