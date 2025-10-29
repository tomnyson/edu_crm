package omnibox.springframework.security.authentication;

import java.util.List;
import java.util.Optional;

final class NoopAuthenticationAdapterImpl implements AuthenticationAdapter {
    private static final NoopAuthenticationAdapterImpl INSTANCE = new NoopAuthenticationAdapterImpl();

    static AuthenticationAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public Optional<?> findByEmailOrUsername(String email, List<?> authorities) {
        return Optional.empty();
    }

    @Override
    public Optional<?> findByUserMobile(String countryCode, String mobile, List<?> authorities) {
        return Optional.empty();
    }

    @Override
    public String toString() {
        return NoopAuthenticationAdapterImpl.class.getSimpleName();
    }
}
