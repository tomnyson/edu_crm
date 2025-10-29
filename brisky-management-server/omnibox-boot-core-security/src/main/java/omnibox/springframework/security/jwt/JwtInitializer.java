package omnibox.springframework.security.jwt;

import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.security.authentication.UserDetailsService;
import omnibox.springframework.security.jwt.strategy.AuthStrategy;
import omnibox.springframework.security.provider.DefaultEmailUsernamePasswordAuthenticationProvider;
import omnibox.springframework.security.provider.DefaultMobilePasswordAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

@Configuration
@ConditionalOnEnabledJwt
public class JwtInitializer {

    @Bean
    public JwtTokenProvider jwtTokenProvider(Map<String, AuthStrategy> authStrategyMap) {
        return new JwtTokenProvider(authStrategyMap);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(DefaultConstant.BCRYPT_STRENGTH);
    }

    @Bean
    public DefaultMobilePasswordAuthenticationProvider mobilePasswordAuthenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        return new DefaultMobilePasswordAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Bean
    public DefaultEmailUsernamePasswordAuthenticationProvider emailUsernamePasswordAuthenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        return new DefaultEmailUsernamePasswordAuthenticationProvider(userDetailsService, passwordEncoder);
    }
}
