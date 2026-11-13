package br.com.core.base.api.config.cache;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import static br.com.core.base.api.config.cache.CacheConstants.*;

import java.time.Duration;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    private static final String REDIS_KEY_SEPARATOR = "::";

    @Value("${base.cache.ttl-minutes}")
    private long defaultTtlMinutes;

    @Value("${base.cache.permissions-ttl-minutes}")
    private long permissionsTtlMinutes;

    @Value("${base.cache.tenant-ttl-minutes}")
    private long tenantTtlMinutes;

    @Value("${base.cache.profiles-ttl-minutes}")
    private long profilesTtlMinutes;

    @Value("${base.cache.companies-ttl-minutes}")
    private long companiesTtlMinutes;

    @Value("${base.cache.key-prefix}")
    private String keyPrefix;

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaultConfig =
                buildCacheConfig(Duration.ofMinutes(defaultTtlMinutes));

        Map<String, RedisCacheConfiguration> customConfigs =
                Map.of(
                        PERMISSIONS_BY_PROFILE,
                                buildCacheConfig(Duration.ofMinutes(permissionsTtlMinutes)),
                        TENANT_BRANCHES, buildCacheConfig(Duration.ofMinutes(tenantTtlMinutes)),
                        TENANT_NODES, buildCacheConfig(Duration.ofMinutes(tenantTtlMinutes)),
                        TENANT_ACCESS_LEVEL, buildCacheConfig(Duration.ofMinutes(tenantTtlMinutes)),
                        PROFILES, buildCacheConfig(Duration.ofMinutes(profilesTtlMinutes)),
                        COMPANIES, buildCacheConfig(Duration.ofMinutes(companiesTtlMinutes)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(customConfigs)
                .transactionAware()
                .build();
    }

    private RedisCacheConfiguration buildCacheConfig(Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .disableCachingNullValues()
                .computePrefixWith(
                        cacheName ->
                                keyPrefix + REDIS_KEY_SEPARATOR + cacheName + REDIS_KEY_SEPARATOR)
                .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(SerializationPair.fromSerializer(RedisSerializer.json()));
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
                log.error(LOG_CACHE_GET_ERROR, key, cache.getName(), exception);
            }

            @Override
            public void handleCachePutError(
                    RuntimeException exception, Cache cache, Object key, Object value) {
                log.error(LOG_CACHE_PUT_ERROR, key, cache.getName(), exception);
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
                log.error(LOG_CACHE_EVICT_ERROR, key, cache.getName(), exception);
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {
                log.error(LOG_CACHE_CLEAR_ERROR, cache.getName(), exception);
            }
        };
    }
}
