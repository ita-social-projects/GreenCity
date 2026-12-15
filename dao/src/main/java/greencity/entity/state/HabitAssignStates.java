package greencity.entity.state;

import greencity.enums.HabitAssignStatus;
import java.util.EnumMap;
import java.util.Map;

/**
 * Factory that resolves the {@link HabitAssignState} for a persisted
 * {@link HabitAssignStatus}. States are stateless, so one instance per status
 * is shared.
 */
public final class HabitAssignStates {
    private static final Map<HabitAssignStatus, HabitAssignState> STATES = new EnumMap<>(HabitAssignStatus.class);

    static {
        register(new InProgressState());
        register(new RequestedState());
        register(new AcquiredState());
        register(new TerminalState(HabitAssignStatus.CANCELLED));
        register(new TerminalState(HabitAssignStatus.EXPIRED));
    }

    private HabitAssignStates() {
    }

    private static void register(HabitAssignState state) {
        STATES.put(state.status(), state);
    }

    /**
     * Returns the state object for the given status.
     *
     * @param status persisted status of a habit assign.
     * @return {@link HabitAssignState}.
     * @throws IllegalStateException if the status is {@code null} or unknown.
     */
    public static HabitAssignState of(HabitAssignStatus status) {
        HabitAssignState state = status == null ? null : STATES.get(status);
        if (state == null) {
            throw new IllegalStateException("No state registered for habit assign status " + status);
        }
        return state;
    }
}
