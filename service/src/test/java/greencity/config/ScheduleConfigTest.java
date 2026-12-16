package greencity.config;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import greencity.entity.HabitAssign;
import greencity.enums.EmailNotification;
import greencity.enums.HabitAssignStatus;
import greencity.message.SendHabitNotification;
import greencity.repository.HabitAssignRepo;
import greencity.repository.RatingStatisticsRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleConfigTest {
    @Mock
    private HabitAssignRepo habitAssignRepo;
    @Mock
    private RatingStatisticsRepo ratingStatisticsRepo;
    @Mock
    private RestClient restClient;

    @InjectMocks
    private ScheduleConfig scheduleConfig;

    private static UserVO user(Long id, String name) {
        return UserVO.builder().id(id).name(name).build();
    }

    private static HabitAssign habitAssign(int daysAgoCreated, int duration) {
        return HabitAssign.builder()
            .id(1L)
            .createDate(ZonedDateTime.now().minusDays(daysAgoCreated))
            .duration(duration)
            .status(HabitAssignStatus.INPROGRESS)
            .build();
    }

    @Test
    void setExpiredStatusMarksTimedOutHabitAssignAsExpiredTest() {
        HabitAssign timedOut = habitAssign(10, 5);
        when(habitAssignRepo.findAllInProgressHabitAssigns()).thenReturn(List.of(timedOut));

        scheduleConfig.setExpiredStatus();

        assertEquals(HabitAssignStatus.EXPIRED, timedOut.getStatus());
    }

    @Test
    void setExpiredStatusKeepsActiveHabitAssignInProgressTest() {
        HabitAssign active = habitAssign(1, 14);
        when(habitAssignRepo.findAllInProgressHabitAssigns()).thenReturn(List.of(active));

        scheduleConfig.setExpiredStatus();

        assertEquals(HabitAssignStatus.INPROGRESS, active.getStatus());
    }

    @Test
    void setExpiredStatusProcessesOnlyTimedOutHabitAssignsInMixedListTest() {
        HabitAssign timedOut = habitAssign(30, 21);
        HabitAssign active = habitAssign(3, 21);
        when(habitAssignRepo.findAllInProgressHabitAssigns()).thenReturn(List.of(timedOut, active));

        scheduleConfig.setExpiredStatus();

        assertEquals(HabitAssignStatus.EXPIRED, timedOut.getStatus());
        assertEquals(HabitAssignStatus.INPROGRESS, active.getStatus());
    }

    @Test
    void setExpiredStatusWithEmptyListDoesNothingTest() {
        when(habitAssignRepo.findAllInProgressHabitAssigns()).thenReturn(Collections.emptyList());

        scheduleConfig.setExpiredStatus();

        verify(habitAssignRepo).findAllInProgressHabitAssigns();
    }

    @Test
    void scheduledDeleteRatingStatisticsOlderThanDelegatesToRepoTest() {
        scheduleConfig.scheduledDeleteRatingStatisticsOlderThan();

        verify(ratingStatisticsRepo).scheduledDeleteOlderThan();
    }

    @Test
    void sendHabitNotificationEveryDayNotifiesOnlyUsersWithoutMarkedHabitsTest() {
        UserVO inactive = user(1L, "Inactive");
        UserVO active = user(2L, "Active");
        when(restClient.findAllByEmailNotification(EmailNotification.IMMEDIATELY))
            .thenReturn(new ArrayList<>(List.of(inactive)));
        when(restClient.findAllByEmailNotification(EmailNotification.DAILY))
            .thenReturn(new ArrayList<>(List.of(active)));
        when(habitAssignRepo.countMarkedHabitAssignsByUserIdAndPeriod(eq(1L), any(), any())).thenReturn(0);
        when(habitAssignRepo.countMarkedHabitAssignsByUserIdAndPeriod(eq(2L), any(), any())).thenReturn(3);

        scheduleConfig.sendHabitNotificationEveryDay();

        ArgumentCaptor<SendHabitNotification> captor = ArgumentCaptor.forClass(SendHabitNotification.class);
        verify(restClient, times(1)).sendHabitNotification(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
        assertEquals("Inactive", captor.getValue().getName());
    }

    @Test
    void sendHabitNotificationEveryDayChecksLastThreeDaysPeriodTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.IMMEDIATELY))
            .thenReturn(new ArrayList<>(List.of(user(1L, "User"))));
        when(restClient.findAllByEmailNotification(EmailNotification.DAILY)).thenReturn(new ArrayList<>());
        when(habitAssignRepo.countMarkedHabitAssignsByUserIdAndPeriod(eq(1L), any(), any())).thenReturn(1);

        scheduleConfig.sendHabitNotificationEveryDay();

        ArgumentCaptor<ZonedDateTime> start = ArgumentCaptor.forClass(ZonedDateTime.class);
        ArgumentCaptor<ZonedDateTime> end = ArgumentCaptor.forClass(ZonedDateTime.class);
        verify(habitAssignRepo).countMarkedHabitAssignsByUserIdAndPeriod(eq(1L), start.capture(), end.capture());
        assertEquals(end.getValue().minusDays(3), start.getValue());
        verify(restClient, never()).sendHabitNotification(any());
    }

    @Test
    void sendHabitNotificationEveryWeekUsesWeeklyPreferenceTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.WEEKLY))
            .thenReturn(new ArrayList<>(List.of(user(5L, "Weekly"))));
        when(habitAssignRepo.countMarkedHabitAssignsByUserIdAndPeriod(eq(5L), any(), any())).thenReturn(0);

        scheduleConfig.sendHabitNotificationEveryWeek();

        verify(restClient).findAllByEmailNotification(EmailNotification.WEEKLY);
        verify(restClient).sendHabitNotification(any(SendHabitNotification.class));
    }

    @Test
    void sendHabitNotificationEveryMonthWithNoUsersSendsNothingTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.MONTHLY)).thenReturn(new ArrayList<>());

        scheduleConfig.sendHabitNotificationEveryMonth();

        verify(restClient).findAllByEmailNotification(EmailNotification.MONTHLY);
        verify(restClient, never()).sendHabitNotification(any());
    }
}
