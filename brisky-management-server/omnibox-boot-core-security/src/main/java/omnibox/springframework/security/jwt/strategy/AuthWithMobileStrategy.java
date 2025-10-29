package omnibox.springframework.security.jwt.strategy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.security.authentication.MobilePrincipal;
import omnibox.springframework.security.authentication.UserDetails;
import omnibox.springframework.security.authentication.UserDetailsService;
import omnibox.springframework.security.provider.DefaultAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.List;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Component(AuthStrategy.MOBILE)
public class AuthWithMobileStrategy implements AuthStrategy {

    UserDetailsService userDetailsService;

    @Override
    public String strategy() {
        return AuthStrategy.MOBILE;
    }

    @Override
    public DefaultAuthenticationToken findAuthTokenFrom(Key key, String token) {
        UserDetails userDetails = getUserDetailsFrom(key, token);
        return new DefaultAuthenticationToken(strategy(), MobilePrincipal.of(userDetails.getCountryCode(),
                userDetails.getMobile()), userDetails.getPassword(), userDetails);
    }

    private UserDetails getUserDetailsFrom(Key key, String token) {
        Claims claims = getClaims(key, token);
        MobilePrincipal principal = extractMobilePrincipalFrom(claims);
        List<String> stringRoles = claims.get(DefaultConstant.AUTHORITIES, List.class);
        return userDetailsService.loadUserDetailsByMobile(principal.getCountryCode(), principal.getMobile(), stringRoles);
    }

    private MobilePrincipal extractMobilePrincipalFrom(Claims claims) {
        String countryCode = claims.get(DefaultConstant.COUNTRY_CODE, String.class);
        String mobile = claims.get(DefaultConstant.MOBILE, String.class);
        return MobilePrincipal.of(countryCode, mobile);
    }

    private Claims getClaims(Key key, String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
