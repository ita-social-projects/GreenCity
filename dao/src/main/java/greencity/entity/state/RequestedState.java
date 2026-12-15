package greencity.entity.state;

import greencity.entity.HabitAssign;
import greencity.enums.HabitAssignStatus;

/**
 * A friend invited the user to the habit; the only allowed operation is to
 * accept the invitation (rejection deletes the habit assign).
 */
final class RequestedState implements HabitAssignState {
    @Override
    public HabitAssignStatus status() {
        return HabitAssignStatus.REQUESTED;
    }

    @Override
    public void acceptInvitation(HabitAssign habitAssign) {
        habitAssign.setStatus(HabitAssignStatus.INPROGRESS);
    }
}
