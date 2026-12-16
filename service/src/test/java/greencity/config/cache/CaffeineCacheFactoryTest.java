package greencity.config.cache;

import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaffeineCacheFactoryTest {
    private final CaffeineCacheFactory factory = new CaffeineCacheFactory(5);

    @Test
    void createdCacheStoresAndReturnsValuesTest() {
        Cache<Long, String> cache = factory.create(10);

        cache.put(1L, "first");

        assertEquals("first", cache.getIfPresent(1L));
        assertNull(cache.getIfPresent(2L));
    }

    @Test
    void createdCacheRespectsMaximumSizeTest() {
        Cache<Long, String> cache = factory.create(1);

        cache.put(1L, "first");
        cache.put(2L, "second");
        cache.put(3L, "third");
        cache.cleanUp();

        assertTrue(cache.estimatedSize() <= 1);
    }

    @Test
    void eachCallCreatesIndependentCacheTest() {
        Cache<Long, String> first = factory.create(10);
        Cache<Long, String> second = factory.create(10);

        first.put(1L, "value");

        assertNotSame(first, second);
        assertNull(second.getIfPresent(1L));
    }

    @Test
    void createdCacheIsNotNullTest() {
        assertNotNull(factory.create(1));
    }
}
