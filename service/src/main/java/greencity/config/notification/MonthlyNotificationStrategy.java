package greencity.config.notification;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import java.util.List;
import static greencity.enums.EmailNotification.MONTHLY;

/**
 * Recipients of the monthly reminder.
 */
public class MonthlyNotificationStrategy implements HabitNotificationStrategy {
    @Override
    public List<UserVO> findRecipients(RestClient restClient) {
        return restClient.findAllByEmailNotification(MONTHLY);
    }
}
