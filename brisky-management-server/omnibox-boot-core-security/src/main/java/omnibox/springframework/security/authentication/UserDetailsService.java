package omnibox.springframework.security.authentication;

import omnibox.springframework.restinterface.exceptions.EmailNotFoundException;
import omnibox.springframework.restinterface.exceptions.MobileNotFoundException;
import omnibox.springframework.restinterface.exceptions.UsernameNotFoundException;

import java.util.List;

public interface UserDetailsService {

    UserDetails loadUserDetailsByEmailOrUsername(String emailOrUsername, List<?> authorities) throws EmailNotFoundException, UsernameNotFoundException;

    UserDetails loadUserDetailsByMobile(String countryCode, String mobile, List<?> authorities) throws MobileNotFoundException;
}
