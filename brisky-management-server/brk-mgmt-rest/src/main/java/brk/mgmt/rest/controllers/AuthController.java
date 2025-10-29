package brk.mgmt.rest.controllers;

import brk.mgmt.service.services.identity.AuthService;
import brk.mgmt.common.intf.model.auth.LoginEmailOrUsernameRequest;
import brk.mgmt.common.intf.model.auth.LoginMobileRequest;
import brk.mgmt.common.intf.model.auth.LoginOut;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {
    AuthService authService;

    @PostMapping("/emailOrUsername")
    public LoginOut loginWithEmailOrUsername(@RequestBody LoginEmailOrUsernameRequest loginRequest, @NonNull HttpServletResponse response) {
        return authService.loginWithEmailOrUsername(response, loginRequest.getEmailOrUsername(),
                loginRequest.getPassword());
    }

    @PostMapping("/mobile")
    public LoginOut loginWithMobile(@RequestBody LoginMobileRequest mobileRequest, @NonNull HttpServletResponse response) {
        return authService
                .loginWithPhoneNumber(response, mobileRequest.getCountryCode(), mobileRequest.getMobile(), mobileRequest.getPassword());
    }

    @GetMapping("/refresh")
    public LoginOut refreshToken(@NonNull HttpServletResponse response, @CookieValue(name =
            DefaultConstant.REFRESH_COOKIE, defaultValue = "") String refreshToken) {
        return authService.renewAuthentication(response, refreshToken);
    }
}
