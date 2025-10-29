package brk.mgmt.rest.configuration;

import brk.mgmt.service.configuration.ApplicationConfiguration;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.security.AppSecurityContext;
import omnibox.springframework.security.authentication.UserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.UUID;

@Configuration
@Import(ApplicationConfiguration.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Log4j2
public class RestConfiguration implements WebMvcConfigurer {
    public final static String TARGET_BRANCH_UUID = "X-Target-Branch-Uuid";

    final ObjectMapper mapper;

    @Value("${security.ignore-paths}")
    String[] ignorePaths;

    @PostConstruct
    void configureObjectMapper() {
        SimpleModule simpleModule = new SimpleModule();
        mapper.registerModule(simpleModule);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
                // if the request is ignored or invalid (error) => skip branch check
                if (Arrays.stream(ignorePaths).map(AntPathRequestMatcher::new).anyMatch(x -> x.matches(request))
                        || request.getRequestURI().contains("/v1/user/profile")
                        || request.getRequestURI().contains("error")) {
                    return true;
                }

                String strTargetBranchUuid = request.getHeader(TARGET_BRANCH_UUID);
                try {
                    Authentication authentication = AppSecurityContext.getAuthentication();
                    if (authentication == null) {
                        log.warn("No authentication information found!");
                    } else {
                        UUID targetBranchUuid = UUID.fromString(strTargetBranchUuid);
                        if (((UserDetails) authentication.getDetails()).getBranchUuids().stream()
                                .anyMatch(targetBranchUuid::equals)) {
                            return true;
                        }
                    }
                } catch (Exception e) {
                    log.error("Target branch UUID required. Current value provided: {}", strTargetBranchUuid);
                    log.error("An exception occurred with the request: ", e);
                }
                throw new BusinessException("User does not belong to selected branch!");
            }
        });
    }
}
