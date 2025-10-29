package omnibox.springframework.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.restinterface.exceptions.UnauthorizedResourceAccessException;
import omnibox.springframework.security.jwt.strategy.AuthStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class JwtTokenProvider implements InitializingBean {
    static final String APP_STATIC_SECRET_KEY = "K3y4Us3r@11wqaAkGf3cRgIvwMogNiTdLB7sjnT3X";

    /**
     * TODO
     * THIS IS NOT A SECURE PRACTICE! For simplicity, we are storing a static key here.
     * Ideally, in a microservices environment, this key would be kept on a config-server.
     */
    @Value("${security.jwt.token.secret-key}")
    String secretKey;

    final Map<String, AuthStrategy> authStrategyMap;

    Key key;

    public JwtTokenProvider(Map<String, AuthStrategy> authStrategyMap) {
        this.authStrategyMap = authStrategyMap;
    }

    public Map<TokenTypeEnum, String> createTokens(String emailOrUsername, Collection<? extends GrantedAuthority> authorities) {
        Claims claims = Jwts.claims().setSubject(AuthStrategy.EMAIL_OR_USERNAME);
        claims.put(DefaultConstant.AUTHORITIES, toStringRoles(authorities));
        claims.put(DefaultConstant.EMAIL_OR_USERNAME, emailOrUsername);
        return createTokenMap(claims);
    }

    public Map<TokenTypeEnum, String> createTokens(String countryCode, String mobile, Collection<? extends GrantedAuthority> authorities) {
        Claims claims = Jwts.claims().setSubject(AuthStrategy.MOBILE);
        claims.put(DefaultConstant.AUTHORITIES, toStringRoles(authorities));
        claims.put(DefaultConstant.COUNTRY_CODE, countryCode);
        claims.put(DefaultConstant.MOBILE, mobile);
        return createTokenMap(claims);
    }

    public String renewAccessToken(String refreshToken) {
        if (StringUtils.isNotBlank(refreshToken) && validateToken(refreshToken)) {
            Authentication auth = getAuthentication(refreshToken);
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(refreshToken).getBody();
            claims.put(DefaultConstant.AUTHORITIES, toStringRoles(auth.getAuthorities()));
            return createToken(claims, false);
        }
        throw new BusinessException("Invalid token!");
    }

    public Authentication getAuthentication(String token) {
        String subject = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody().getSubject();
        AuthStrategy strategy =
                Optional.of(authStrategyMap.get(subject))
                        .orElseThrow(() -> new UnauthorizedResourceAccessException("No authentication strategy defined!"));
        return strategy.findAuthTokenFrom(key, token);
    }

    @Override
    public void afterPropertiesSet() {
        key = Keys.hmacShaKeyFor(Base64.getEncoder().encode((secretKey + APP_STATIC_SECRET_KEY).getBytes()));
    }

    public String resolveAccessToken(String bearerToken) {
        if (StringUtils.isNotBlank(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            if (!token.equals("null") && !token.equals("undefined")) {
                return bearerToken.substring(7);
            }
        }
        return null;
    }

    public boolean validateToken(String token) throws BusinessException {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException("Expired or invalid JWT token");
        }
    }

    private Map<TokenTypeEnum, String> createTokenMap(Claims claims) {
        Map<TokenTypeEnum, String> tokenMap = new HashMap<>();
        tokenMap.put(TokenTypeEnum.ACCESS_TOKEN, createToken(claims, false));
        // remove unusable property
        claims.remove(DefaultConstant.AUTHORITIES);
        tokenMap.put(TokenTypeEnum.REFRESH_TOKEN, createToken(claims, true));
        return tokenMap;
    }

    private String createToken(Claims claims, boolean isRefreshToken) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime validity = LocalDateTime.ofInstant(
                now.plusSeconds(isRefreshToken ? DefaultConstant.REFRESH_TOKEN_VALIDITY : DefaultConstant.
                        ACCESS_TOKEN_VALIDITY).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(Date.from(now.toInstant(ZoneOffset.UTC)))
                .setExpiration(Date.from(validity.toInstant(ZoneOffset.UTC)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private List<String> toStringRoles(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream().map(GrantedAuthority::getAuthority).distinct().toList();
    }
}
