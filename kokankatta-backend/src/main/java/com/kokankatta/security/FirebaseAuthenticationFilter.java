package com.kokankatta.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseToken;
import com.kokankatta.common.constants.AppConstants;
import com.kokankatta.common.constants.UserRole;
import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FirebaseAuthenticationFilter extends OncePerRequestFilter {

    private final FirebaseTokenVerifier tokenVerifier;
    private final RoleAuthorizationService roleAuthorizationService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader(AppConstants.AUTHORIZATION_HEADER);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(AppConstants.BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String idToken = authHeader.substring(AppConstants.BEARER_PREFIX.length()).trim();
        if (!StringUtils.hasText(idToken)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            FirebaseToken decodedToken = tokenVerifier.verifyIdToken(idToken);
            UserRole trustedRole = roleAuthorizationService.resolveTrustedRole(decodedToken);

            FirebaseUserPrincipal principal = FirebaseUserPrincipal.builder()
                    .uid(decodedToken.getUid())
                    .email(decodedToken.getEmail())
                    .displayName(decodedToken.getName())
                    .role(trustedRole)
                    .emailVerified(decodedToken.isEmailVerified())
                    .claims(decodedToken.getClaims())
                    .build();

            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + trustedRole.name());
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, List.of(authority));
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (AppException ex) {
            SecurityContextHolder.clearContext();
            response.setStatus(ex.getErrorCode().getStatus().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getOutputStream(),
                    ApiResponse.error(ex.getMessage(), ex.getErrorCode().getCode(), null)
            );
        }
    }
}
