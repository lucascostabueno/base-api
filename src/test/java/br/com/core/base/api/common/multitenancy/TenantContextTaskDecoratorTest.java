package br.com.core.base.api.common.multitenancy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class TenantContextTaskDecoratorTest {

  private static final UUID TENANT = UUID.randomUUID();

  private final TenantContextTaskDecorator decorator = new TenantContextTaskDecorator();
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  private final AtomicReference<Optional<TenantScope>> captured = new AtomicReference<>();
  private final Runnable capturingTask = () -> captured.set(TenantContext.current());

  @AfterEach
  void shutdownExecutor() {
    executor.shutdownNow();
  }

  @Test
  void propagatesSubmittingScopeToTheWorkerThread() throws Exception {
    TenantScope scope = new TenantScope.Matrix(TENANT);

    Runnable decorated = TenantContext.callWithin(scope, () -> decorator.decorate(capturingTask));
    executor.submit(decorated).get();

    assertThat(captured.get()).contains(scope);
  }

  @Test
  void scopeIsNotLeakedToSubsequentTasksOnTheSameThread() throws Exception {
    Runnable decorated =
        TenantContext.callWithin(new TenantScope.Matrix(TENANT), () -> decorator.decorate(() -> {
        }));
    executor.submit(decorated).get();

    Future<?> next = executor.submit(capturingTask);
    next.get();

    assertThat(captured.get()).isEmpty();
  }

  @Test
  void taskSubmittedWithoutScopeRunsWithoutScope() throws Exception {
    executor.submit(decorator.decorate(capturingTask)).get();

    assertThat(captured.get()).isEmpty();
  }
}
