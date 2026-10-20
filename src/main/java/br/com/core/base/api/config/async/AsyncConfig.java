package br.com.core.base.api.config.async;

import br.com.core.base.api.common.multitenancy.TenantContextTaskDecorator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.core.task.support.CompositeTaskDecorator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.concurrent.DelegatingSecurityContextRunnable;

import java.util.List;

@EnableAsync
@Configuration(proxyBeanMethods = false)
public class AsyncConfig {

  @Bean
  public TaskDecorator requestContextTaskDecorator() {
    List<TaskDecorator> decorators =
        List.of(new TenantContextTaskDecorator(), DelegatingSecurityContextRunnable::new);
    return new CompositeTaskDecorator(decorators);
  }
}
