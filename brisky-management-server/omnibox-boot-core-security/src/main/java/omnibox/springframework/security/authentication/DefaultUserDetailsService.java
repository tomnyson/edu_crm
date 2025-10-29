package omnibox.springframework.security.authentication;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.exceptions.EmailNotFoundException;
import omnibox.springframework.restinterface.exceptions.MobileNotFoundException;
import omnibox.springframework.restinterface.exceptions.UsernameNotFoundException;
import omnibox.springframework.restinterface.constants.DefaultConstant;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultUserDetailsService implements UserDetailsService {
    AuthenticationAdapter authenticationAdapter;

    @Override
    public UserDetails loadUserDetailsByEmailOrUsername(String emailOrUsername, List<?> authorities) throws EmailNotFoundException, UsernameNotFoundException {
        Optional<?> optionalUser = authenticationAdapter.findByEmailOrUsername(emailOrUsername, authorities);
        if (optionalUser.isEmpty()) {
            if (isValidEmail(emailOrUsername)) {
                throw new EmailNotFoundException("User with email '" + emailOrUsername + "' is not found");
            }
            throw new UsernameNotFoundException("Username '" + emailOrUsername + "' is not found");
        }
        return buildUserInfo(optionalUser.get());
    }

    @Override
    public UserDetails loadUserDetailsByMobile(String countryCode, String mobile, List<?> authorities) throws MobileNotFoundException {
        Optional<?> optionalUser = authenticationAdapter.findByUserMobile(countryCode, mobile, authorities);
        if (optionalUser.isEmpty()) {
            throw new MobileNotFoundException("User with mobile '" + countryCode + " " + mobile + "' is not found");
        }
        return buildUserInfo(optionalUser.get());
    }

    protected boolean isValidEmail(String value) {
        return Pattern.compile(DefaultConstant.EMAIL_PATTERN).matcher(value).matches();
    }

    protected UserDetails buildUserInfo(Object userInfo) {
        if (userInfo instanceof UserDetails userDetails) {
            return AuthUser
                    .withUsername(userDetails.getUsername())
                    .uuid(userDetails.getUuid())
                    .password(userDetails.getPassword())
                    .authorities(userDetails.getAuthorities())
                    .accountExpired(!userDetails.isAccountNonExpired())
                    .accountLocked(!userDetails.isAccountNonLocked())
                    .credentialsExpired(!userDetails.isCredentialsNonExpired())
                    .disabled(!userDetails.isEnabled())
                    .build();
        }
        return null;
    }
}
