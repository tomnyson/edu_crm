package omnibox.springframework.security.provider;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.security.authentication.MobilePrincipal;
import omnibox.springframework.security.authentication.UserDetails;
import omnibox.springframework.security.authentication.UserDetailsService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultMobilePasswordAuthenticationProvider implements AuthenticationProvider {

    UserDetailsService userDetailsService;
    PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        MobilePrincipal principal = (MobilePrincipal) authentication.getPrincipal();
        String credentials = authentication.getCredentials().toString();
        List<GrantedAuthority> authorities = (List<GrantedAuthority>) authentication.getAuthorities();
        UserDetails userDetails = userDetailsService.loadUserDetailsByMobile(principal.getCountryCode(), principal.getMobile(), authorities);
        if (Objects.equals(userDetails.getCountryCode(), principal.getCountryCode())
                && Objects.equals(userDetails.getMobile(), principal.getMobile())
                && (passwordEncoder.matches(credentials, userDetails.getPassword())
                || passwordEncoder.matches(credentials, userDetails.getBcryptPassword()))) {
            return new DefaultAuthenticationToken(authentication.getName(), principal, credentials, userDetails);
        } else {
            throw new BadCredentialsException("Invalid mobile and password credentials");
        }
    }

    @Override
    public boolean supports(Class<?> aClass) {
        return false;
    }
}
