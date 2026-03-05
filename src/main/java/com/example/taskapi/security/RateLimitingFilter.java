package com.example.taskapi.security;

import com.example.taskapi.config.RateLimitProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final Bandwidth loginBandwidth;
    private final Bandwidth apiBandwidth;

    private final ConcurrentHashMap<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> apiBuckets = new ConcurrentHashMap<>();

    public RateLimitingFilter(RateLimitProperties properties) {
        this.loginBandwidth = Bandwidth.classic(
                properties.getLoginCapacity(),
                Refill.intervally(properties.getLoginCapacity(), Duration.ofMinutes(properties.getLoginRefillMinutes()))
        );
        this.apiBandwidth = Bandwidth.classic(
                properties.getApiCapacity(),
                Refill.intervally(properties.getApiCapacity(), Duration.ofSeconds(properties.getApiRefillSeconds()))
        );
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            ConsumptionProbe probe = resolveBucket(request).tryConsumeAndReturnRemaining(1);
            if (!probe.isConsumed()) {
                writeTooManyRequestsResponse(response, probe.getNanosToWaitForRefill());
                return;
            }

            response.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } catch (Exception exception) {
            log.error("Rate limiter filter failed for {} {}: {}", request.getMethod(), request.getRequestURI(),
                    exception.getMessage(), exception);
            throw exception;
        }
    }

    private Bucket resolveBucket(HttpServletRequest request) {
        if (isLoginRequest(request)) {
            return loginBuckets.computeIfAbsent(loginKey(request), key -> Bucket.builder().addLimit(loginBandwidth).build());
        }
        return apiBuckets.computeIfAbsent(apiKey(request), key -> Bucket.builder().addLimit(apiBandwidth).build());
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        return HttpMethod.POST.matches(request.getMethod()) && "/api/auth/login".equals(request.getRequestURI());
    }

    private String loginKey(HttpServletRequest request) {
        return "login:" + clientIp(request);
    }

    private String apiKey(HttpServletRequest request) {
        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7).trim();
            if (!token.isEmpty()) {
                return "api:token:" + token;
            }
        }
        return "api:ip:" + clientIp(request);
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void writeTooManyRequestsResponse(HttpServletResponse response, long nanosToWaitForRefill) throws IOException {
        if (response.isCommitted()) {
            log.warn("Response already committed before writing 429");
            return;
        }

        long secondsToWait = Math.max(1L, (long) Math.ceil(nanosToWaitForRefill / 1_000_000_000.0));
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(secondsToWait));
        String body = "{\"timestamp\":\"" + OffsetDateTime.now() + "\","
                + "\"status\":429,"
                + "\"error\":\"Too Many Requests\","
                + "\"message\":\"Rate limit exceeded. Retry later.\","
                + "\"details\":[\"retryAfterSeconds: " + secondsToWait + "\"]}";
        response.getWriter().write(body);
    }
}
