package br.com.core.base.api.config.async;

import static br.com.core.base.api.config.async.AsyncConstants.*;

import br.com.core.base.api.common.logging.MdcTaskDecorator;
import br.com.core.base.api.common.multitenancy.TenantContextTaskDecorator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.core.task.support.CompositeTaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.concurrent.DelegatingSecurityContextRunnable;

@Slf4j
@EnableAsync
@EnableScheduling
@Configuration(proxyBeanMethods = false)
public class AsyncConfig implements AsyncConfigurer {

    @Value("${base.async.core-pool-size}")
    private int corePoolSize;

    @Value("${base.async.max-pool-size}")
    private int maxPoolSize;

    @Value("${base.async.queue-capacity}")
    private int queueCapacity;

    @Value("${base.async.await-termination-seconds}")
    private int awaitTerminationSeconds;

    @Bean(name = ASYNC_EXECUTOR_BEAN)
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(THREAD_NAME_PREFIX);
        executor.setTaskDecorator(createRequestContextTaskDecorator());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(awaitTerminationSeconds);
        executor.initialize();
        return executor;
    }

    private TaskDecorator createRequestContextTaskDecorator() {
        List<TaskDecorator> decorators =
                List.of(
                        new MdcTaskDecorator(),
                        new TenantContextTaskDecorator(),
                        DelegatingSecurityContextRunnable::new);
        return new CompositeTaskDecorator(decorators);
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, _) -> log.error(LOG_ASYNC_ERROR, method.getName(), ex);
    }
}
