package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_TENANT_CONTEXT_REQUIRED;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantContext {

    private static final ScopedValue<TenantScope> CURRENT_SCOPE = ScopedValue.newInstance();

    public static Optional<TenantScope> current() {
        return CURRENT_SCOPE.isBound() ? Optional.of(CURRENT_SCOPE.get()) : Optional.empty();
    }

    public static TenantScope require() {
        return current()
                .orElseThrow(() -> new TenantAccessDeniedException(MSG_TENANT_CONTEXT_REQUIRED));
    }

    public static Long requireWriteTenantId() {
        return require().writeTenantId();
    }

    public static <R, X extends Throwable> R callWithin(
            TenantScope scope, ScopedValue.CallableOp<? extends R, X> operation) throws X {
        return ScopedValue.where(CURRENT_SCOPE, Objects.requireNonNull(scope)).call(operation);
    }

    public static void runWithin(TenantScope scope, Runnable operation) {
        ScopedValue.where(CURRENT_SCOPE, Objects.requireNonNull(scope)).run(operation);
    }
}
