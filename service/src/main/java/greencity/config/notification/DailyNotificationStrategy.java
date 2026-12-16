package greencity.config.notification;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import java.util.ArrayList;
import java.util.List;
import static greencity.enums.EmailNotification.DAILY;
import static greencity.enums.EmailNotification.IMMEDIATELY;

/**
 * Recipients of the daily reminder: immediate and daily subscribers.
 */
public class DailyNotificationStrategy implements HabitNotificationStrategy {
    @Override
    public List<UserVO> findRecipients(RestClient restClient) {
        List<UserVO> users = new ArrayList<>(restClient.findAllByEmailNotification(IMMEDIATELY));
        users.addAll(restClient.findAllByEmailNotification(DAILY));
        return users;
    }
}
