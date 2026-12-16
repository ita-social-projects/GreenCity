package greencity.entity.state;

import greencity.entity.HabitAssign;
import greencity.enums.HabitAssignStatus;

/**
 * The habit is being tracked: days can be marked and unmarked, the habit can be
 * cancelled or expire. When the last day is marked the habit becomes acquired.
 */
final class InProgressState implements HabitAssignState {
    @Override
    public HabitAssignStatus status() {
        return HabitAssignStatus.INPROGRESS;
    }

    @Override
    public void enroll(HabitAssign habitAssign) {
        habitAssign.setWorkingDays(habitAssign.getWorkingDays() + 1);
        if (habitAssign.getWorkingDays() >= habitAssign.getDuration()) {
            habitAssign.setStatus(HabitAssignStatus.ACQUIRED);
        }
    }

    @Override
    public void unenroll(HabitAssign habitAssign) {
        habitAssign.setWorkingDays(habitAssign.getWorkingDays() - 1);
    }

    @Override
    public void cancel(HabitAssign habitAssign) {
        habitAssign.setStatus(HabitAssignStatus.CANCELLED);
    }

    @Override
    public void expire(HabitAssign habitAssign) {
        habitAssign.setStatus(HabitAssignStatus.EXPIRED);
    }
}
