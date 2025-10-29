package omnibox.springframework.security.jwt.strategy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.security.authentication.UserDetails;
import omnibox.springframework.security.authentication.UserDetailsService;
import omnibox.springframework.security.provider.DefaultAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Component(AuthStrategy.EMAIL_OR_USERNAME)
public class AuthWithEmailStrategy implements AuthStrategy {

    UserDetailsService userDetailsService;

    @Override
    public String strategy() {
        return AuthStrategy.EMAIL_OR_USERNAME;
    }

    @Override
    public DefaultAuthenticationToken findAuthTokenFrom(Key key, String token) {
        UserDetails userDetails = getUserDetails(key, token);
        String principal = Optional.ofNullable(userDetails.getEmail()).orElse(userDetails.getUsername());
        return new DefaultAuthenticationToken(strategy(), principal, userDetails.getPassword(), userDetails);
    }

    private UserDetails getUserDetails(Key key, String token) {
        Claims claims = getClaims(key, token);
        String emailFromToken = claims.get(DefaultConstant.EMAIL_OR_USERNAME, String.class);
        List<String> stringRoles = claims.get(DefaultConstant.AUTHORITIES, List.class);
        return userDetailsService.loadUserDetailsByEmailOrUsername(emailFromToken, stringRoles);
    }

    private Claims getClaims(Key key, String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
