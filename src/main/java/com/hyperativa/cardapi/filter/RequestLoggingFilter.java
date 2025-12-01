package com.hyperativa.cardapi.filter;

import com.hyperativa.cardapi.entity.ApiLog;
import com.hyperativa.cardapi.service.LoggingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter {

    private final LoggingService loggingService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        filterChain.doFilter(wrappedRequest, wrappedResponse);

        long executionTime = System.currentTimeMillis() - startTime;

        String requestBody = getContentAsString(wrappedRequest.getContentAsByteArray());
        String responseBody = getContentAsString(wrappedResponse.getContentAsByteArray());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication != null && authentication.isAuthenticated()
                ? authentication.getName() : "anonymous";

        ApiLog apiLog = ApiLog.builder()
                .endpoint(request.getRequestURI())
                .method(request.getMethod())
                .requestBody(requestBody)
                .statusCode(response.getStatus())
                .responseBody(responseBody.length() > 500 ? responseBody.substring(0, 500) + "..." : responseBody)
                .username(username)
                .executionTimeMs(executionTime)
                .build();

        loggingService.logApiRequest(apiLog);

        wrappedResponse.copyBodyToResponse();
    }

    private String getContentAsString(byte[] content) {
        if (content == null || content.length == 0) {
            return "";
        }
        return new String(content, StandardCharsets.UTF_8);
    }
}

