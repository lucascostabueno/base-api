package br.com.core.base.api.config.cache;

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

import java.time.Duration;

import static br.com.core.base.api.common.constant.MessageConstants.*;

@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

  private static final String REDIS_KEY_SEPARATOR = "::";

  @Value("${base.cache.ttl-minutes:30}")
  private long defaultTtlMinutes;

  @Value("${base.cache.key-prefix:base-api}")
  private String keyPrefix;

  @Bean
  public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
    RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofMinutes(defaultTtlMinutes)).disableCachingNullValues()
        .computePrefixWith(
            cacheName -> keyPrefix + REDIS_KEY_SEPARATOR + cacheName + REDIS_KEY_SEPARATOR)
        .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(SerializationPair.fromSerializer(RedisSerializer.json()));

    return RedisCacheManager.builder(connectionFactory).cacheDefaults(defaultConfig)
        .transactionAware().build();
  }

  @Override
  public CacheErrorHandler errorHandler() {
    return new SimpleCacheErrorHandler() {
      @Override
      public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.error(LOG_CACHE_GET_ERROR, key, cache.getName(), exception);
      }

      @Override
      public void handleCachePutError(RuntimeException exception, Cache cache, Object key,
          Object value) {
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
