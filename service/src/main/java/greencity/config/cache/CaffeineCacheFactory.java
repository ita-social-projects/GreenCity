package greencity.config.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;

/**
 * Factory Method for Caffeine caches that share one expiration policy (see
 * ADR004).
 */
public final class CaffeineCacheFactory {
    private final int expirationTimeInMinutes;

    /**
     * Creates a factory.
     *
     * @param expirationTimeInMinutes time after which an entry expires since its
     *                                last write.
     */
    public CaffeineCacheFactory(int expirationTimeInMinutes) {
        this.expirationTimeInMinutes = expirationTimeInMinutes;
    }

    /**
     * Creates a cache with the shared expiration policy.
     *
     * @param maximumSize maximum number of entries in the cache.
     * @param <K>         type of keys.
     * @param <V>         type of values.
     * @return new Caffeine {@link Cache}.
     */
    public <K, V> Cache<K, V> create(long maximumSize) {
        return Caffeine.newBuilder()
            .expireAfterWrite(expirationTimeInMinutes, TimeUnit.MINUTES)
            .maximumSize(maximumSize)
            .build();
    }
}
