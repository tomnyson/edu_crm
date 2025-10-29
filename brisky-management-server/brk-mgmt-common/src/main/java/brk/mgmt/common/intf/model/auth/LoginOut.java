package brk.mgmt.common.intf.model.auth;

import brk.mgmt.common.intf.enums.LoginStatusEnum;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Builder
@Getter
@Setter(AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginOut {
    LoginStatusEnum status;
    String accessToken;
    String refreshToken;
    String validUntil;

    public static LoginOut ofAuthenticationFailed() {
        return ofLoginStatus(LoginStatusEnum.FAILED, null, null,null);
    }

    public static LoginOut ofLoginSuccess(String refreshToken, String accessToken, String validUntil) {
        return ofLoginStatus(LoginStatusEnum.SUCCESS, refreshToken, accessToken, validUntil);
    }

    private static LoginOut ofLoginStatus(LoginStatusEnum status, String refreshToken, String accessToken, String validUntil) {
        return LoginOut.builder()
                .status(status)
                .refreshToken(refreshToken)
                .accessToken(accessToken)
                .validUntil(validUntil)
                .build();
    }
}
