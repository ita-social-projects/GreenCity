package greencity.gamification;

import greencity.achievement.AchievementCalculation;
import greencity.dto.user.UserVO;
import greencity.entity.RatingPoints;
import greencity.enums.AchievementAction;
import greencity.enums.AchievementCategoryType;
import greencity.rating.RatingCalculation;
import greencity.repository.RatingPointsRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GamificationListenersTest {
    private static final UserVO USER = UserVO.builder().id(1L).email("user@greencity.ua").build();

    @Mock
    private AchievementCalculation achievementCalculation;
    @Mock
    private RatingCalculation ratingCalculation;
    @Mock
    private RatingPointsRepo ratingPointsRepo;

    @InjectMocks
    private AchievementActivityListener achievementListener;
    @InjectMocks
    private RatingActivityListener ratingListener;

    @Test
    void achievementListenerUsesHabitOverloadForHabitActivityTest() {
        achievementListener.onUserActivity(UserActivityEvent.of(USER, UserActivity.HABIT_DAY_ENROLLED, 5L));

        verify(achievementCalculation)
            .calculateAchievement(USER, AchievementCategoryType.HABIT, AchievementAction.ASSIGN, 5L);
        verify(achievementCalculation, never()).calculateAchievement(any(), any(), any());
    }

    @Test
    void achievementListenerUsesPlainOverloadWithoutHabitTest() {
        achievementListener.onUserActivity(UserActivityEvent.of(USER, UserActivity.ECO_NEWS_LIKED));

        verify(achievementCalculation)
            .calculateAchievement(USER, AchievementCategoryType.LIKE_NEWS, AchievementAction.ASSIGN);
        verify(achievementCalculation, never()).calculateAchievement(any(), any(), any(), anyLong());
    }

    @ParameterizedTest
    @EnumSource(UserActivity.class)
    void ratingListenerAppliesRatingRuleOfEveryActivityTest(UserActivity activity) {
        RatingPoints points = RatingPoints.builder().id(1L).name(activity.getRatingPointsName()).points(1).build();
        when(ratingPointsRepo.findByNameOrThrow(activity.getRatingPointsName())).thenReturn(points);

        ratingListener.onUserActivity(UserActivityEvent.of(USER, activity));

        verify(ratingCalculation).ratingCalculation(points, USER);
    }

    @Test
    void undoActivitiesUseUndoRatingRulesTest() {
        for (UserActivity activity : UserActivity.values()) {
            boolean isUndo = activity.getAchievementAction() == AchievementAction.DELETE;
            boolean hasUndoRule = activity.getRatingPointsName().startsWith("UNDO_");
            assertEquals(isUndo, hasUndoRule, activity.name());
        }
    }

    @Test
    void eventRequiresUserAndActivityTest() {
        assertThrows(NullPointerException.class, () -> UserActivityEvent.of(null, UserActivity.ECO_NEWS_CREATED));
        assertThrows(NullPointerException.class, () -> UserActivityEvent.of(USER, null));
    }
}
