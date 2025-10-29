package omnibox.springframework.security.provider;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.security.authentication.UserDetails;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import javax.security.auth.Subject;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultAuthenticationToken extends AbstractAuthenticationToken {
    Object principal;
    Object credentials;
    String authStrategy;

    /**
     * Creates a token with the supplied array of authorities.
     *
     * @param userDetails the information of <tt>authenticated user</tt>s for the principal
     *                    represented by this authentication object.
     */
    public DefaultAuthenticationToken(String authStrategy, Object principal, Object credentials, UserDetails userDetails) {
        super(userDetails.getAuthorities());
        this.authStrategy = authStrategy;
        this.principal = principal;
        this.credentials = credentials;
        this.setDetails(userDetails);
        this.setAuthenticated(true);
    }

    public DefaultAuthenticationToken(String authStrategy, Object principal, Object credentials) {
        super(null);
        this.authStrategy = authStrategy;
        this.principal = principal;
        this.credentials = credentials;
        this.setAuthenticated(false);
    }

    @Override
    public Object getCredentials() {
        return credentials;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public boolean implies(Subject subject) {
        return super.implies(subject);
    }

    @Override
    public String getName() {
        return authStrategy;
    }
}
