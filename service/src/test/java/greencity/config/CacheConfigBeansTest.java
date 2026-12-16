package greencity.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class CacheConfigBeansTest {
    private final CacheConfig config = new CacheConfig();

    CacheConfigBeansTest() {
        ReflectionTestUtils.setField(config, "expirationTimeInMinutes", 5);
    }

    @Test
    void allCachesAreCreatedTest() {
        assertNotNull(config.userRelevanceNewsCache());
        assertNotNull(config.averageUserVectorsCache());
        assertNotNull(config.tagsCoherenceCache());
    }

    @Test
    void everyBeanCallReturnsNewCacheTest() {
        assertNotSame(config.averageUserVectorsCache(), config.averageUserVectorsCache());
    }
}
