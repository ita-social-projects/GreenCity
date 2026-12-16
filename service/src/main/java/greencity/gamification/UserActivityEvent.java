package greencity.gamification;

import greencity.dto.user.UserVO;
import java.util.Objects;

/**
 * Domain event published by business services when a user performs an activity
 * that matters for gamification (Observer pattern, see ADR001).
 *
 * @param user     user who performed the activity.
 * @param activity performed activity.
 * @param habitId  id of the related habit or {@code null} if the activity is
 *                 not related to a habit.
 */
public record UserActivityEvent(UserVO user, UserActivity activity, Long habitId) {
    /**
     * Validates mandatory event fields.
     */
    public UserActivityEvent {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(activity, "activity must not be null");
    }

    /**
     * Creates an event that is not related to a habit.
     *
     * @param user     user who performed the activity.
     * @param activity performed activity.
     * @return new {@link UserActivityEvent}.
     */
    public static UserActivityEvent of(UserVO user, UserActivity activity) {
        return new UserActivityEvent(user, activity, null);
    }

    /**
     * Creates an event related to a habit.
     *
     * @param user     user who performed the activity.
     * @param activity performed activity.
     * @param habitId  id of the related habit.
     * @return new {@link UserActivityEvent}.
     */
    public static UserActivityEvent of(UserVO user, UserActivity activity, Long habitId) {
        return new UserActivityEvent(user, activity, habitId);
    }
}
