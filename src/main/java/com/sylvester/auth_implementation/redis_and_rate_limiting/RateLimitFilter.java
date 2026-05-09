package com.sylvester.auth_implementation.redis_and_rate_limiting;


import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitingService rateLimitingService;


    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {

        if (!request.getRequestURI().startsWith("/api")) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        Bucket tokenBucket = rateLimitingService.resolveBucket(clientIp);
        var probe = tokenBucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()){
            response.addHeader("X-Rate-Limit-Remaining",String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        }else  {
            var waitForRefill = probe.getNanosToWaitForRefill() / 1_000_000_000;
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.addHeader("X-Rate-Limit-Retry-After-Seconds",String.valueOf(waitForRefill));
            response.setContentType("application/json");
            String jsonResponse = """
                    {
                        "status: %s,
                        "error": "Too Many Requests",
                        "message": "You have exhausted your API request quota",
                        "retryAfterSeconds": %s
                    
                    }
                    """.formatted(HttpStatus.TOO_MANY_REQUESTS.value(), waitForRefill);
            response.getWriter().write(jsonResponse);

        }

    }

    private String getClientIp(HttpServletRequest request) {
        String header = request.getHeader("x-forwarded-for");
        if (header == null || header.isEmpty()) {
            return request.getRemoteAddr();
        }
        return  header.split(",")[0].trim();
    }
}
