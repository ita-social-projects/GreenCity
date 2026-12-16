package greencity.gamification;

import greencity.enums.AchievementAction;
import greencity.enums.AchievementCategoryType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * User activity that is rewarded (or penalized) by the gamification subsystem.
 * Each activity knows which achievement category it affects and which rating
 * rule (row of the {@code rating_points} table) must be applied, so business
 * services no longer have to know these details.
 */
@Getter
@RequiredArgsConstructor
public enum UserActivity {
    HABIT_DAY_ENROLLED(AchievementCategoryType.HABIT, AchievementAction.ASSIGN, "DAYS_OF_HABIT_IN_PROGRESS"),
    HABIT_DAY_UNENROLLED(AchievementCategoryType.HABIT, AchievementAction.DELETE, "UNDO_DAYS_OF_HABIT_IN_PROGRESS"),
    ECO_NEWS_CREATED(AchievementCategoryType.CREATE_NEWS, AchievementAction.ASSIGN, "CREATE_NEWS"),
    ECO_NEWS_DELETED(AchievementCategoryType.CREATE_NEWS, AchievementAction.DELETE, "UNDO_CREATE_NEWS"),
    ECO_NEWS_LIKED(AchievementCategoryType.LIKE_NEWS, AchievementAction.ASSIGN, "LIKE_NEWS"),
    ECO_NEWS_UNLIKED(AchievementCategoryType.LIKE_NEWS, AchievementAction.DELETE, "UNDO_LIKE_NEWS");

    private final AchievementCategoryType achievementCategory;
    private final AchievementAction achievementAction;
    private final String ratingPointsName;
}
