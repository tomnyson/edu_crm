package omnibox.springframework.security.authentication;

import java.util.List;
import java.util.Optional;

public interface AuthenticationAdapter {
    AuthenticationAdapter NOOP = NoopAuthenticationAdapterImpl.getInstance();

    Optional<?> findByEmailOrUsername(String email, List<?> authorities);

    Optional<?> findByUserMobile(String countryCode, String mobile, List<?> authorities);

}
