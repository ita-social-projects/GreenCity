package greencity.gamification;

import greencity.achievement.AchievementCalculation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Observer that updates user achievements when a {@link UserActivityEvent} is
 * published. Runs synchronously inside the publisher's transaction, so the
 * behaviour is the same as the former direct call from business services.
 */
@Component
@RequiredArgsConstructor
public class AchievementActivityListener {
    private final AchievementCalculation achievementCalculation;

    /**
     * Recalculates achievements of the user for the activity category.
     *
     * @param event published {@link UserActivityEvent}.
     */
    @Order(1)
    @EventListener
    public void onUserActivity(UserActivityEvent event) {
        UserActivity activity = event.activity();
        if (event.habitId() == null) {
            achievementCalculation.calculateAchievement(event.user(),
                activity.getAchievementCategory(), activity.getAchievementAction());
        } else {
            achievementCalculation.calculateAchievement(event.user(),
                activity.getAchievementCategory(), activity.getAchievementAction(), event.habitId());
        }
    }
}
