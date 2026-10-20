package br.com.core.base.api.common.multitenancy;

import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;

import java.util.Optional;

public final class TenantContextTaskDecorator implements TaskDecorator {

  @Override
  @NonNull
  public Runnable decorate(@NonNull Runnable runnable) {
    Optional<TenantScope> capturedScope = TenantContext.current();
    return capturedScope.<Runnable>map(scope -> () -> TenantContext.runWithin(scope, runnable))
        .orElse(runnable);
  }
}
