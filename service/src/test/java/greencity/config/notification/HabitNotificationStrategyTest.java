package greencity.config.notification;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import greencity.enums.EmailNotification;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class HabitNotificationStrategyTest {
    private final RestClient restClient = mock(RestClient.class);
    private final UserVO first = UserVO.builder().id(1L).build();
    private final UserVO second = UserVO.builder().id(2L).build();

    @Test
    void dailyStrategyCombinesImmediateAndDailyUsersTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.IMMEDIATELY)).thenReturn(List.of(first));
        when(restClient.findAllByEmailNotification(EmailNotification.DAILY)).thenReturn(List.of(second));

        assertEquals(List.of(first, second), new DailyNotificationStrategy().findRecipients(restClient));
    }

    @Test
    void weeklyStrategyReturnsWeeklyUsersTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.WEEKLY)).thenReturn(List.of(first));

        assertEquals(List.of(first), new WeeklyNotificationStrategy().findRecipients(restClient));
    }

    @Test
    void monthlyStrategyReturnsMonthlyUsersTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.MONTHLY)).thenReturn(List.of(second));

        assertEquals(List.of(second), new MonthlyNotificationStrategy().findRecipients(restClient));
    }

    @Test
    void dailyStrategyReturnsEmptyListWhenNoSubscribersTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.IMMEDIATELY)).thenReturn(List.of());
        when(restClient.findAllByEmailNotification(EmailNotification.DAILY)).thenReturn(List.of());

        assertTrue(new DailyNotificationStrategy().findRecipients(restClient).isEmpty());
    }

    @Test
    void dailyStrategyDoesNotModifyImmutableListFromClientTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.IMMEDIATELY)).thenReturn(List.of(first));
        when(restClient.findAllByEmailNotification(EmailNotification.DAILY)).thenReturn(List.of(second));

        assertDoesNotThrow(() -> new DailyNotificationStrategy().findRecipients(restClient));
    }

    @Test
    void weeklyStrategyAsksOnlyForWeeklyUsersTest() {
        when(restClient.findAllByEmailNotification(EmailNotification.WEEKLY)).thenReturn(List.of(first));

        new WeeklyNotificationStrategy().findRecipients(restClient);

        verify(restClient).findAllByEmailNotification(EmailNotification.WEEKLY);
        verifyNoMoreInteractions(restClient);
    }
}