package greencity.config;

import greencity.exception.exceptions.InvalidCronException;
import greencity.exception.exceptions.TriggerException;
import greencity.scheduler.EcoNewsGenerationJob;
import greencity.scheduler.EcoNewsRelevanceJob;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.CronTrigger;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import static greencity.constant.QuartzConstants.ECO_NEWS_GENERATION_JOB_IDENTITY;
import static greencity.constant.QuartzConstants.ECO_NEWS_GENERATION_TRIGGER_IDENTITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class QuartzConfigTest {
    @Mock
    private ApplicationContext applicationContext;

    private QuartzConfig quartzConfig;

    @BeforeEach
    void setUp() {
        quartzConfig = new QuartzConfig(applicationContext);
        ReflectionTestUtils.setField(quartzConfig, "generateEcoNewsCron", "0 0 20 * * SAT");
        ReflectionTestUtils.setField(quartzConfig, "calculateRelevanceCron", "0 0 0/3 * * *");
    }

    @Test
    void ecoNewsGenerationJobDetailIsDurableAndBoundToJobClassTest() {
        JobDetail jobDetail = quartzConfig.ecoNewsGenerationJobDetail();

        assertEquals(ECO_NEWS_GENERATION_JOB_IDENTITY, jobDetail.getKey().getName());
        assertEquals(EcoNewsGenerationJob.class, jobDetail.getJobClass());
        assertTrue(jobDetail.isDurable());
    }

    @Test
    void ecoNewsRelevanceJobDetailIsBoundToRelevanceJobTest() {
        JobDetail jobDetail = quartzConfig.ecoNewsRelevanceJobDetail();

        assertEquals("ecoNewsRelevanceJob", jobDetail.getKey().getName());
        assertEquals(EcoNewsRelevanceJob.class, jobDetail.getJobClass());
        assertTrue(jobDetail.isDurable());
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @CsvSource({
        "0 0 20 * * SAT, 0 0 20 ? * SAT",
        "0 0 12 15 * MON, 0 0 12 ? * MON",
        "0 0 12 15 * ?, 0 0 12 15 * ?",
        "0 30 9 ? * MON-FRI, 0 30 9 ? * MON-FRI",
        "'  0   0   20 *  * SAT ', 0 0 20 ? * SAT"
    })
    void ecoNewsGenerationTriggerFixesCronExpressionTest(String configured, String expected) {
        ReflectionTestUtils.setField(quartzConfig, "generateEcoNewsCron", configured);
        JobDetail jobDetail = quartzConfig.ecoNewsGenerationJobDetail();

        Trigger trigger = quartzConfig.ecoNewsGenerationTrigger(jobDetail);

        CronTrigger cronTrigger = assertInstanceOf(CronTrigger.class, trigger);
        assertEquals(expected, cronTrigger.getCronExpression());
        assertEquals(ECO_NEWS_GENERATION_TRIGGER_IDENTITY, trigger.getKey().getName());
        assertEquals(jobDetail.getKey(), trigger.getJobKey());
    }

    @Test
    void ecoNewsRelevanceTriggerReplacesWildcardDayOfMonthTest() {
        Trigger trigger = quartzConfig.ecoNewsRelevanceTrigger();

        CronTrigger cronTrigger = assertInstanceOf(CronTrigger.class, trigger);
        assertEquals("0 0 0/3 ? * *", cronTrigger.getCronExpression());
        assertEquals("ecoNewsRelevanceTrigger", trigger.getKey().getName());
    }

    @Test
    void ecoNewsGenerationTriggerWithWrongFieldsCountThrowsInvalidCronExceptionTest() {
        ReflectionTestUtils.setField(quartzConfig, "generateEcoNewsCron", "0 20 * * SAT");
        JobDetail jobDetail = quartzConfig.ecoNewsGenerationJobDetail();

        assertThrows(InvalidCronException.class, () -> quartzConfig.ecoNewsGenerationTrigger(jobDetail));
    }

    @Test
    void ecoNewsGenerationTriggerWithInvalidValueThrowsTriggerExceptionTest() {
        ReflectionTestUtils.setField(quartzConfig, "generateEcoNewsCron", "0 0 25 ? * SAT");
        JobDetail jobDetail = quartzConfig.ecoNewsGenerationJobDetail();

        TriggerException exception =
            assertThrows(TriggerException.class, () -> quartzConfig.ecoNewsGenerationTrigger(jobDetail));
        assertTrue(exception.getMessage().contains("0 0 25 ? * SAT"));
    }

    @Test
    void ecoNewsRelevanceTriggerWithWrongFieldsCountThrowsInvalidCronExceptionTest() {
        ReflectionTestUtils.setField(quartzConfig, "calculateRelevanceCron", "* * *");

        assertThrows(InvalidCronException.class, () -> quartzConfig.ecoNewsRelevanceTrigger());
    }
}
