package br.com.core.base.api.config.async;

import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskDecorator;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncConfigTest {

  private final TaskDecorator decorator = new AsyncConfig().requestContextTaskDecorator();
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  private final AtomicReference<Optional<TenantScope>> capturedScope = new AtomicReference<>();
  private final AtomicReference<Authentication> capturedAuthentication = new AtomicReference<>();
  private final Runnable capturingTask = () -> {
    capturedScope.set(TenantContext.current());
    capturedAuthentication.set(SecurityContextHolder.getContext().getAuthentication());
  };

  @AfterEach
  void cleanUp() {
    SecurityContextHolder.clearContext();
    executor.shutdownNow();
  }

  @Test
  void propagatesTenantAndSecurityContextsToTheWorkerThread() throws Exception {
    TenantScope scope = new TenantScope.Matrix(UUID.randomUUID());
    Authentication authentication = new TestingAuthenticationToken("user", "credentials");
    SecurityContextHolder.getContext().setAuthentication(authentication);

    Runnable decorated = TenantContext.callWithin(scope, () -> decorator.decorate(capturingTask));
    executor.submit(decorated).get();

    assertThat(capturedScope.get()).contains(scope);
    assertThat(capturedAuthentication.get()).isSameAs(authentication);
  }

  @Test
  void contextsAreNotLeakedToSubsequentTasksOnTheSameThread() throws Exception {
    SecurityContextHolder.getContext()
        .setAuthentication(new TestingAuthenticationToken("user", "credentials"));
    Runnable decorated = TenantContext.callWithin(new TenantScope.Matrix(UUID.randomUUID()),
        () -> decorator.decorate(() -> {
        }));
    executor.submit(decorated).get();

    executor.submit(capturingTask).get();

    assertThat(capturedScope.get()).isEmpty();
    assertThat(capturedAuthentication.get()).isNull();
  }
}
