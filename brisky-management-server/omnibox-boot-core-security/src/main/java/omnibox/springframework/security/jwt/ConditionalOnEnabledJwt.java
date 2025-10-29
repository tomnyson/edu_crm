package omnibox.springframework.security.jwt;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
@ConditionalOnProperty(prefix = "security.jwt", name = "enabled")
public @interface ConditionalOnEnabledJwt {
}
