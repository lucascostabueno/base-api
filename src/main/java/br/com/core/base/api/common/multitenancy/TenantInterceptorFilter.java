package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import static br.com.core.base.api.common.constant.SecurityConstants.HEADER_ACTING_TENANT;
import static java.util.function.Predicate.not;

import br.com.core.base.api.common.exception.BadRequestException;
import br.com.core.base.api.common.exception.BusinessException;
import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@RequiredArgsConstructor
public class TenantInterceptorFilter extends OncePerRequestFilter {

    private final TenantDirectory tenantDirectory;
    private final HandlerExceptionResolver exceptionResolver;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        Optional<Jwt> jwt = authenticatedJwt();

        if (jwt.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        TenantScope scope;
        try {
            scope = resolveScope(jwt.get(), request);
        } catch (BusinessException ex) {
            exceptionResolver.resolveException(request, response, null, ex);
            return;
        }

        try {
            TenantContext.callWithin(
                    scope,
                    () -> {
                        filterChain.doFilter(request, response);
                        return null;
                    });
        } catch (IOException | ServletException | RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    private static Optional<Jwt> authenticatedJwt() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(JwtAuthenticationToken.class::cast)
                .map(JwtAuthenticationToken::getToken);
    }

    private TenantScope resolveScope(Jwt jwt, HttpServletRequest request) {
        TenantScope tokenScope = withBranches(parseTokenScope(jwt));
        return actingTenantId(request)
                .map(targetTenantId -> actAs(tokenScope, targetTenantId))
                .orElse(tokenScope);
    }

    private static TenantScope parseTokenScope(Jwt jwt) {
        try {
            return TenantJwtClaims.toScope(jwt);
        } catch (IllegalArgumentException | TenantAccessDeniedException ex) {
            throw new InvalidBearerTokenException(MSG_TENANT_CLAIMS_INVALID, ex);
        }
    }

    private TenantScope withBranches(TenantScope scope) {
        return scope instanceof TenantScope.Matrix matrix
                ? matrix.withBranches(tenantDirectory.findBranchIds(matrix.tenantId()))
                : scope;
    }

    private static Optional<UUID> actingTenantId(HttpServletRequest request) {
        try {
            return Optional.ofNullable(request.getHeader(HEADER_ACTING_TENANT))
                    .map(String::strip)
                    .filter(not(String::isEmpty))
                    .map(UUID::fromString);
        } catch (IllegalArgumentException _) {
            throw new BadRequestException(MSG_TENANT_HEADER_INVALID);
        }
    }

    private TenantScope actAs(TenantScope tokenScope, UUID targetPublicId) {
        TenantNode target =
                TenantContext.callWithin(
                                tokenScope, () -> tenantDirectory.findVisible(targetPublicId))
                        .orElseThrow(
                                () ->
                                        tokenScope.canActOnOtherTenants()
                                                ? new ResourceNotFoundException(
                                                        MSG_TENANT_ACTING_NOT_FOUND)
                                                : new TenantAccessDeniedException(
                                                        MSG_TENANT_ACTING_FORBIDDEN));
        return tokenScope.actingAs(target);
    }
}
