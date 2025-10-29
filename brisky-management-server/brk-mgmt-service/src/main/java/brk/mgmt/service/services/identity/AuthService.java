package brk.mgmt.service.services.identity;

import brk.mgmt.common.intf.model.auth.LoginOut;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.security.authentication.MobilePrincipal;
import omnibox.springframework.security.jwt.JwtTokenProvider;
import omnibox.springframework.security.jwt.TokenTypeEnum;
import omnibox.springframework.security.jwt.strategy.AuthStrategy;
import omnibox.springframework.security.provider.DefaultAuthenticationToken;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Log4j2
@Service
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {

    JwtTokenProvider jwtTokenProvider;
    AuthenticationManager authenticationManager;

    public LoginOut loginWithEmailOrUsername(@NonNull HttpServletResponse response, String emailOrUsername, String password) {
        try {
            Authentication auth =
                    authenticationManager.authenticate(new DefaultAuthenticationToken(AuthStrategy.EMAIL_OR_USERNAME, emailOrUsername,
                            password));
            Map<TokenTypeEnum, String> tokenMap = jwtTokenProvider.createTokens(emailOrUsername, auth.getAuthorities());
            return buildSucceedLogin(response, tokenMap.get(TokenTypeEnum.ACCESS_TOKEN), tokenMap.get(TokenTypeEnum.REFRESH_TOKEN));
        } catch (AuthenticationException exception) {
            log.error("Exception while login with email or username: {}", emailOrUsername, exception);
            return LoginOut.ofAuthenticationFailed();
        }
    }

    public LoginOut loginWithPhoneNumber(@NonNull HttpServletResponse response, String countryCode, String mobile,
                                         String password) {
        try {
            Authentication auth =
                    authenticationManager.authenticate(new DefaultAuthenticationToken(AuthStrategy.MOBILE,
                            MobilePrincipal.of(countryCode, mobile), password));
            Map<TokenTypeEnum, String> tokenMap = jwtTokenProvider.createTokens(countryCode, mobile, auth.getAuthorities());
            return buildSucceedLogin(response, tokenMap.get(TokenTypeEnum.ACCESS_TOKEN), tokenMap.get(TokenTypeEnum.REFRESH_TOKEN));
        } catch (AuthenticationException exception) {
            log.error("Exception while login with phone number: +{} {}", countryCode, mobile, exception);
            return LoginOut.ofAuthenticationFailed();
        }
    }

    public LoginOut renewAuthentication(@NonNull HttpServletResponse response, String refreshToken) {
        try {
            String accessToken = jwtTokenProvider.renewAccessToken(refreshToken);
            return buildSucceedLogin(response, accessToken, refreshToken);
        } catch (Exception exception) {
            log.error("Exception while refreshing authentication", exception);
            return LoginOut.ofAuthenticationFailed();
        }
    }

    private LoginOut buildSucceedLogin(@NonNull HttpServletResponse response, String accessToken, String refreshToken) {
        ResponseCookie jwtAccessTokenCookie = ResponseCookie.from(DefaultConstant.PRIMARY_CREDENTIALS, accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(DefaultConstant.ACCESS_TOKEN_VALIDITY)
                .build();
        ResponseCookie jwtRefreshTokenCookie = ResponseCookie.from(DefaultConstant.REFRESH_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(DefaultConstant.REFRESH_TOKEN_VALIDITY)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, jwtAccessTokenCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, jwtRefreshTokenCookie.toString());

        long currentTs = new Date().getTime();
        return LoginOut.ofLoginSuccess(refreshToken, accessToken,
                new Date(currentTs + DefaultConstant.ACCESS_TOKEN_VALIDITY).toString());
    }
}
