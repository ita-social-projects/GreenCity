package greencity.config.notification;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import java.util.List;
import static greencity.enums.EmailNotification.WEEKLY;

/**
 * Recipients of the weekly reminder.
 */
public class WeeklyNotificationStrategy implements HabitNotificationStrategy {
    @Override
    public List<UserVO> findRecipients(RestClient restClient) {
        return restClient.findAllByEmailNotification(WEEKLY);
    }
}
