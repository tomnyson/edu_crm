package omnibox.springframework.security.authentication;

import jakarta.servlet.http.HttpServletRequest;
import lombok.EqualsAndHashCode;
import lombok.Value;
import omnibox.springframework.security.SecurityHeader;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

/**
 * This class provides access to model related information provided in the HTTP model as headers.
 */
@EqualsAndHashCode(callSuper = true)
@Value
public class ApplicationDetails extends WebAuthenticationDetails {

    String libVersion;

    public ApplicationDetails(HttpServletRequest request) {
        super(request);
        libVersion = getHeader(request);
    }

    private String getHeader(HttpServletRequest request) {
        return request.getHeader(SecurityHeader.LIB_VERSION.getHeader());
    }

}
