package omnibox.springframework.security;

import lombok.Getter;
import org.springframework.util.Assert;

/**
 * Enumeration of custom security headers used during a model flow.
 */
@Getter
public enum SecurityHeader {
    LIB_VERSION("X-LIB-VERSION");

    private final String header;

    SecurityHeader(String header) {
        Assert.hasText(header, this.name() + ": Hey Dev, please provide the header name as an argument!");
        this.header = header;
    }

}
