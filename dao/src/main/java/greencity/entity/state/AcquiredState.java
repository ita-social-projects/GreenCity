package greencity.entity.state;

import greencity.entity.HabitAssign;
import greencity.enums.HabitAssignStatus;

/**
 * The habit is acquired (all days are marked). The user can only unmark a day,
 * which returns the habit to the in-progress state.
 */
final class AcquiredState implements HabitAssignState {
    @Override
    public HabitAssignStatus status() {
        return HabitAssignStatus.ACQUIRED;
    }

    @Override
    public void unenroll(HabitAssign habitAssign) {
        habitAssign.setWorkingDays(habitAssign.getWorkingDays() - 1);
        habitAssign.setStatus(HabitAssignStatus.INPROGRESS);
    }
}
