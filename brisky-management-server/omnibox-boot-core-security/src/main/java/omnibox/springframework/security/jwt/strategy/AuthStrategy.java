package omnibox.springframework.security.jwt.strategy;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.security.Key;

public interface AuthStrategy {
    String EMAIL_OR_USERNAME = "EMAIL_OR_USERNAME";
    String MOBILE = "MOBILE";

    String strategy();

    AbstractAuthenticationToken findAuthTokenFrom(Key key, String token);
}
