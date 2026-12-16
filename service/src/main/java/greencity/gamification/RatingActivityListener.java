package greencity.gamification;

import greencity.rating.RatingCalculation;
import greencity.repository.RatingPointsRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Observer that changes user rating when a {@link UserActivityEvent} is
 * published. Runs synchronously inside the publisher's transaction.
 */
@Component
@RequiredArgsConstructor
public class RatingActivityListener {
    private final RatingCalculation ratingCalculation;
    private final RatingPointsRepo ratingPointsRepo;

    /**
     * Applies the rating rule of the activity to the user.
     *
     * @param event published {@link UserActivityEvent}.
     */
    @Order(2)
    @EventListener
    public void onUserActivity(UserActivityEvent event) {
        ratingCalculation.ratingCalculation(
            ratingPointsRepo.findByNameOrThrow(event.activity().getRatingPointsName()), event.user());
    }
}
