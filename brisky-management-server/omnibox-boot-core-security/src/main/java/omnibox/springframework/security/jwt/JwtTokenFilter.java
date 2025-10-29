package omnibox.springframework.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {
    JwtTokenProvider jwtTokenProvider;
    List<RequestMatcher> ignoredRequests;

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String token = null;
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isNotBlank(bearerToken)) {
            token = jwtTokenProvider.resolveAccessToken(bearerToken);
        }

        if (token == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies == null || cookies.length == 0) {
                if (ignoredRequests.stream().anyMatch(x -> x.matches(request))) {
                    filterChain.doFilter(request, response);
                    return;
                }
                // Guarantees the user is not authenticated
                SecurityContextHolder.clearContext();
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "Empty credentials!");
                return;
            }
            token = Arrays.stream(cookies)
                    .filter(c -> c.getName().equals(DefaultConstant.PRIMARY_CREDENTIALS))
                    .findFirst().map(Cookie::getValue).orElse(null);
        }

        try {
            if (StringUtils.isNotBlank(token) && jwtTokenProvider.validateToken(token)) {
                Authentication auth = jwtTokenProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (BusinessException ex) {
            // Guarantees the user is not authenticated
            SecurityContextHolder.clearContext();
            response.sendError(HttpStatus.UNAUTHORIZED.value(), ex.getMessage());
            return;
        }
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        filterChain.doFilter(request, response);
    }
}
