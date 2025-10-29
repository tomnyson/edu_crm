package omnibox.springframework.security;

import omnibox.springframework.security.authentication.ApplicationDetails;
import omnibox.springframework.security.authentication.UserDetails;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

/**
 * Utility methods providing easy access to the data related security.
 */
public class AppSecurityContext {
    @Deprecated
    public static String getLibVersion() {
        return getApplicationDetails().getLibVersion();
    }

    @Deprecated
    private static ApplicationDetails getApplicationDetails() {
        final Object details = getAuthentication().getDetails();
        if (details instanceof ApplicationDetails applicationDetails) {
            return applicationDetails;
        } else {
            throw new InsufficientAuthenticationException("Provided applicationDetails object is not type of " + ApplicationDetails.class + ". Please check the security configuration.");
        }
    }

    public static Authentication getAuthentication() {
        return Optional.of(SecurityContextHolder.getContext())
                .map(org.springframework.security.core.context.SecurityContext::getAuthentication)
                .orElseThrow(() -> new InsufficientAuthenticationException("Incomplete AppSecurityContext. Please check " +
                        "the security configuration."));
    }

    public static UserDetails getUserDetails() {
        final Object details = getAuthentication().getDetails();
        if (details instanceof UserDetails userDetails) {
            return userDetails;
        } else {
            throw new InsufficientAuthenticationException("Provided userDetails object is not type of " + UserDetails.class + ". Please check the security configuration.");
        }
    }

    public static UUID getUserUuid() {
        return getUserDetails().getUuid();
    }
}
