package brk.mgmt.persistence.jpa.listener;

import lombok.NonNull;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.security.AppSecurityContext;
import omnibox.springframework.security.authentication.UserDetails;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;

import java.util.Optional;

@Log4j2
public class SecurityAuditorAware implements AuditorAware<String> {
    private static final String ANONYMOUS = "Anonymous";

    public @NonNull Optional<String> getCurrentAuditor() {
        Authentication authentication = null;
        try {
            authentication = AppSecurityContext.getAuthentication();
        } catch (Exception e) {
            log.warn("No authentication found for saving auditor!", e);
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.of(ANONYMOUS);
        }
        return Optional
                .of(authentication)
                .map(Authentication::getDetails)
                // User UUID
                .map(x -> (x instanceof UserDetails ? ((UserDetails) x).getUuid() : ANONYMOUS))
                .map(Object::toString);
    }
}
