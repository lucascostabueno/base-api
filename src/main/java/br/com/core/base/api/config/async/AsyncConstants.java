package br.com.core.base.api.config.async;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AsyncConstants {

    public static final String ASYNC_EXECUTOR_BEAN = "applicationTaskExecutor";
    public static final String THREAD_NAME_PREFIX = "base-async-";
    public static final String LOG_ASYNC_ERROR =
            "Erro não tratado em execução assíncrona no método '{}'";
}
