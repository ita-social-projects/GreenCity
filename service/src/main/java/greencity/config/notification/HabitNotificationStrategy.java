package greencity.config.notification;

import greencity.client.RestClient;
import greencity.dto.user.UserVO;
import java.util.List;

/**
 * Strategy that selects who receives a habit reminder (see ADR003).
 */
public interface HabitNotificationStrategy {
    /**
     * Finds potential recipients of the reminder.
     *
     * @param restClient client of the user service.
     * @return list of users.
     */
    List<UserVO> findRecipients(RestClient restClient);
}
