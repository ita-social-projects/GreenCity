package greencity.scheduler;

import greencity.repository.EcoNewsRelevanceRepo;
import greencity.repository.EcoNewsRepo;
import greencity.service.AIServiceImpl;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobExecutionContext;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EcoNewsRelevanceJobTest {
    @Mock
    private AIServiceImpl aiServiceImpl;
    @Mock
    private EcoNewsRepo ecoNewsRepo;
    @Mock
    private EcoNewsRelevanceRepo ecoNewsRelevanceRepo;
    @Mock
    private JobExecutionContext context;

    @InjectMocks
    private EcoNewsRelevanceJob job;

    @Test
    void executeUpdatesOutdatedAndInsertsRecentRelevanceTest() {
        List<Long> outdated = List.of(1L, 2L);
        List<Long> recent = List.of(3L);
        when(ecoNewsRelevanceRepo.findOutdatedEcoNewsIds()).thenReturn(outdated);
        when(ecoNewsRepo.findIdsCreatedAfter(any(ZonedDateTime.class))).thenReturn(recent);

        job.execute(context);

        InOrder order = inOrder(aiServiceImpl);
        order.verify(aiServiceImpl).updateRelevanceBatch(outdated);
        order.verify(aiServiceImpl).insertRelevanceBatch(recent);
    }

    @Test
    void executeLooksForNewsCreatedDuringLastThreeHoursTest() {
        when(ecoNewsRelevanceRepo.findOutdatedEcoNewsIds()).thenReturn(Collections.emptyList());
        when(ecoNewsRepo.findIdsCreatedAfter(any(ZonedDateTime.class))).thenReturn(Collections.emptyList());
        ZonedDateTime expected = ZonedDateTime.now(ZoneId.of("UTC")).minusHours(3);

        job.execute(context);

        ArgumentCaptor<ZonedDateTime> since = ArgumentCaptor.forClass(ZonedDateTime.class);
        verify(ecoNewsRepo).findIdsCreatedAfter(since.capture());
        long diffSeconds = Math.abs(Duration.between(expected, since.getValue()).getSeconds());
        assertTrue(diffSeconds < 60, "lastRunTime must be about now - 3h, diff was " + diffSeconds + "s");
    }

    @Test
    void executeWithNoNewsStillCallsBatchMethodsWithEmptyListsTest() {
        when(ecoNewsRelevanceRepo.findOutdatedEcoNewsIds()).thenReturn(Collections.emptyList());
        when(ecoNewsRepo.findIdsCreatedAfter(any(ZonedDateTime.class))).thenReturn(Collections.emptyList());

        job.execute(context);

        verify(aiServiceImpl).updateRelevanceBatch(Collections.emptyList());
        verify(aiServiceImpl).insertRelevanceBatch(Collections.emptyList());
    }
}
