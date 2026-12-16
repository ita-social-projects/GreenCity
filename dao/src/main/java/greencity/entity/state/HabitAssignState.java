package greencity.entity.state;

import greencity.entity.HabitAssign;
import greencity.enums.HabitAssignStatus;
import greencity.exception.exceptions.IllegalHabitAssignStateException;

/**
 * State of a {@link HabitAssign} life cycle (State pattern, see ADR002). Every
 * operation is forbidden by default; a concrete state overrides only the
 * operations that are allowed in it and performs the status transition.
 */
public interface HabitAssignState {
    /**
     * Status that corresponds to this state.
     *
     * @return {@link HabitAssignStatus}.
     */
    HabitAssignStatus status();

    /**
     * Marks one more day of the habit as done.
     *
     * @param habitAssign habit assign to change.
     */
    default void enroll(HabitAssign habitAssign) {
        throw forbidden("enroll");
    }

    /**
     * Cancels a previously marked day of the habit.
     *
     * @param habitAssign habit assign to change.
     */
    default void unenroll(HabitAssign habitAssign) {
        throw forbidden("unenroll");
    }

    /**
     * Accepts an invitation to track the habit together with a friend.
     *
     * @param habitAssign habit assign to change.
     */
    default void acceptInvitation(HabitAssign habitAssign) {
        throw forbidden("accept invitation");
    }

    /**
     * Cancels the habit by the user.
     *
     * @param habitAssign habit assign to change.
     */
    default void cancel(HabitAssign habitAssign) {
        throw forbidden("cancel");
    }

    /**
     * Marks the habit as expired because its duration is over.
     *
     * @param habitAssign habit assign to change.
     */
    default void expire(HabitAssign habitAssign) {
        throw forbidden("expire");
    }

    private IllegalHabitAssignStateException forbidden(String operation) {
        return new IllegalHabitAssignStateException(
            "Operation '" + operation + "' is not allowed for habit assign with status " + status());
    }
}
