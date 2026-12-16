package greencity.entity.state;

import greencity.enums.HabitAssignStatus;

/**
 * Final state of the habit life cycle (cancelled or expired): no operation is
 * allowed, so all defaults of {@link HabitAssignState} apply.
 */
final class TerminalState implements HabitAssignState {
    private final HabitAssignStatus status;

    TerminalState(HabitAssignStatus status) {
        this.status = status;
    }

    @Override
    public HabitAssignStatus status() {
        return status;
    }
}
