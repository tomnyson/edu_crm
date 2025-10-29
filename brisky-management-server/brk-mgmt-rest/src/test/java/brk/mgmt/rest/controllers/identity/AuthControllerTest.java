package brk.mgmt.rest.controllers.identity;

import brk.mgmt.service.services.identity.AuthService;
import brk.mgmt.common.intf.model.auth.LoginOut;
import brk.mgmt.rest.controllers.AuthController;
import brk.mgmt.common.intf.model.auth.LoginEmailOrUsernameRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    AuthService authService;
    @InjectMocks
    AuthController authController;

    @Test
    void login_should_be_OK() {
        // Given
        LoginEmailOrUsernameRequest dto = mock(LoginEmailOrUsernameRequest.class);
        HttpServletResponse servletResponse = mock(HttpServletResponse.class);
        LoginOut out = mock(LoginOut.class);
        String email = "thiennguyen.kt@gmail.com";
        String password = "12345678x@X";

        doReturn(email).when(dto).getEmailOrUsername();
        doReturn(password).when(dto).getPassword();
        doReturn(out).when(authService).loginWithEmailOrUsername(servletResponse, email, password);

        // When
        LoginOut actual = authController.loginWithEmailOrUsername(dto, servletResponse);

        // Then
        verify(dto).getEmailOrUsername();
        verify(dto).getPassword();
        verify(authService).loginWithEmailOrUsername(servletResponse, email, password);
        assertThat(actual).isSameAs(out);
    }
}
