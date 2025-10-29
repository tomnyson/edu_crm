package omnibox.springframework.security.authentication;

import omnibox.springframework.security.SecurityHeader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ApplicationDetailsUnitTest {

    @Test
    void constructor_appLibVersionHeaderOnRequest_readsValue() {
        //given
        final String appLibVersion = "libVersion";
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(SecurityHeader.LIB_VERSION.getHeader(), appLibVersion);

        //when
        final ApplicationDetails applicationDetails = new ApplicationDetails(request);

        //then
        assertThat(applicationDetails.getLibVersion()).isEqualTo(appLibVersion);
    }

    @Test
    void constructor_appLibVersionHeaderMissingOnRequest_skipsField() {
        //given
        final MockHttpServletRequest request = new MockHttpServletRequest();

        //when
        final ApplicationDetails applicationDetails = new ApplicationDetails(request);

        //then
        assertThat(applicationDetails.getLibVersion()).isNull();
    }

}