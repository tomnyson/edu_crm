package omnibox.springframework.security.provider;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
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
public class DefaultEmailUsernamePasswordAuthenticationProvider implements AuthenticationProvider {

    UserDetailsService userDetailsService;
    PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String principal = (String) authentication.getPrincipal();
        String credentials = authentication.getCredentials().toString();
        List<GrantedAuthority> authorities = (List<GrantedAuthority>) authentication.getAuthorities();
        UserDetails userDetails = userDetailsService.loadUserDetailsByEmailOrUsername(principal, authorities);
        if ((Objects.equals(userDetails.getEmail(), principal) || Objects.equals(userDetails.getUsername(), principal))
                && (passwordEncoder.matches(credentials, userDetails.getPassword())
                || passwordEncoder.matches(credentials, userDetails.getBcryptPassword()))) {
            return new DefaultAuthenticationToken(authentication.getName(), principal, credentials, userDetails);
        } else {
            throw new BadCredentialsException("Invalid email and password credentials");
        }
    }

    @Override
    public boolean supports(Class<?> aClass) {
        return aClass.equals(DefaultAuthenticationToken.class);
    }
}
