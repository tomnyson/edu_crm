package omnibox.springframework.security.context;

import omnibox.springframework.security.AppSecurityContext;
import omnibox.springframework.security.SecurityHeader;
import omnibox.springframework.security.authentication.ApplicationDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class AppSecurityContextUnitTest {

    @Test
    void getAppLibVersion_correctSetup() {
        //given
        final String version = "LIB_VERSION";

        final MockHttpServletRequest httpRequest = new MockHttpServletRequest();
        httpRequest.addHeader(SecurityHeader.LIB_VERSION.getHeader(), version);

        final TestingAuthenticationToken authentication = new TestingAuthenticationToken(null, null);
        authentication.setDetails(new ApplicationDetails(httpRequest));

        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);

        //when
        final String appLibVersion = AppSecurityContext.getLibVersion();

        //then
        assertThat(appLibVersion).isEqualTo(version);
    }

    @Test
    void getAppLibVersion_missingAuthenticationDetails_exception() {
        //given
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(null, null));

        //when
        //then
        assertThatThrownBy(AppSecurityContext::getLibVersion)
                .isInstanceOf(InsufficientAuthenticationException.class);

    }

    @Test
    void getAppLibVersion_missingAuthentication_exception() {
        //given
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(null);

        //when
        //then
        assertThatThrownBy(AppSecurityContext::getLibVersion)
                .isInstanceOf(InsufficientAuthenticationException.class);

    }

    @Test
    void getAppLibVersion_wrongAuthenticationDetails_exception() {
        //given

        final TestingAuthenticationToken authentication = new TestingAuthenticationToken(null, null);
        authentication.setDetails(new WebAuthenticationDetails(new MockHttpServletRequest()));

        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);

        //when
        //then
        assertThatThrownBy(AppSecurityContext::getLibVersion)
                .isInstanceOf(InsufficientAuthenticationException.class);

    }
}