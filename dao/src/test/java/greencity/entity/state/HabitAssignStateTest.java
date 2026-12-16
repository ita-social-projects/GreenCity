package greencity.entity.state;

import greencity.entity.HabitAssign;
import greencity.enums.HabitAssignStatus;
import greencity.exception.exceptions.BadRequestException;
import greencity.exception.exceptions.IllegalHabitAssignStateException;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HabitAssignStateTest {
    private static HabitAssign habitAssign(HabitAssignStatus status, int workingDays, int duration) {
        return HabitAssign.builder()
            .id(1L)
            .status(status)
            .workingDays(workingDays)
            .duration(duration)
            .build();
    }

    private static Consumer<HabitAssign> operation(String name) {
        return switch (name) {
            case "enroll" -> HabitAssign::enroll;
            case "unenroll" -> HabitAssign::unenroll;
            case "acceptInvitation" -> HabitAssign::acceptInvitation;
            case "cancel" -> HabitAssign::cancel;
            case "expire" -> HabitAssign::expire;
            default -> throw new IllegalArgumentException(name);
        };
    }

    /**
     * Full life cycle table: status x operation -> resulting status, or
     * {@code null} if the operation is forbidden.
     */
    static Stream<Arguments> transitions() {
        return Stream.of(
            Arguments.of(HabitAssignStatus.INPROGRESS, "enroll", HabitAssignStatus.INPROGRESS),
            Arguments.of(HabitAssignStatus.INPROGRESS, "unenroll", HabitAssignStatus.INPROGRESS),
            Arguments.of(HabitAssignStatus.INPROGRESS, "acceptInvitation", null),
            Arguments.of(HabitAssignStatus.INPROGRESS, "cancel", HabitAssignStatus.CANCELLED),
            Arguments.of(HabitAssignStatus.INPROGRESS, "expire", HabitAssignStatus.EXPIRED),

            Arguments.of(HabitAssignStatus.REQUESTED, "enroll", null),
            Arguments.of(HabitAssignStatus.REQUESTED, "unenroll", null),
            Arguments.of(HabitAssignStatus.REQUESTED, "acceptInvitation", HabitAssignStatus.INPROGRESS),
            Arguments.of(HabitAssignStatus.REQUESTED, "cancel", null),
            Arguments.of(HabitAssignStatus.REQUESTED, "expire", null),

            Arguments.of(HabitAssignStatus.ACQUIRED, "enroll", null),
            Arguments.of(HabitAssignStatus.ACQUIRED, "unenroll", HabitAssignStatus.INPROGRESS),
            Arguments.of(HabitAssignStatus.ACQUIRED, "acceptInvitation", null),
            Arguments.of(HabitAssignStatus.ACQUIRED, "cancel", null),
            Arguments.of(HabitAssignStatus.ACQUIRED, "expire", null),

            Arguments.of(HabitAssignStatus.CANCELLED, "enroll", null),
            Arguments.of(HabitAssignStatus.CANCELLED, "unenroll", null),
            Arguments.of(HabitAssignStatus.CANCELLED, "acceptInvitation", null),
            Arguments.of(HabitAssignStatus.CANCELLED, "cancel", null),
            Arguments.of(HabitAssignStatus.CANCELLED, "expire", null),

            Arguments.of(HabitAssignStatus.EXPIRED, "enroll", null),
            Arguments.of(HabitAssignStatus.EXPIRED, "unenroll", null),
            Arguments.of(HabitAssignStatus.EXPIRED, "acceptInvitation", null),
            Arguments.of(HabitAssignStatus.EXPIRED, "cancel", null),
            Arguments.of(HabitAssignStatus.EXPIRED, "expire", null));
    }

    @ParameterizedTest(name = "{0} --{1}--> {2}")
    @MethodSource("transitions")
    void lifeCycleTransitionTableTest(HabitAssignStatus from, String operation, HabitAssignStatus expected) {
        HabitAssign assign = habitAssign(from, 5, 21);

        if (expected == null) {
            IllegalHabitAssignStateException exception = assertThrows(IllegalHabitAssignStateException.class,
                () -> operation(operation).accept(assign));
            assertTrue(exception.getMessage().contains(from.name()));
            assertEquals(from, assign.getStatus(), "status must not change on forbidden operation");
            assertEquals(5, assign.getWorkingDays(), "working days must not change on forbidden operation");
        } else {
            operation(operation).accept(assign);
            assertEquals(expected, assign.getStatus());
        }
    }

    @Test
    void enrollChangesWorkingDaysTest() {
        HabitAssign assign = habitAssign(HabitAssignStatus.INPROGRESS, 5, 21);

        assign.enroll();

        assertEquals(6, assign.getWorkingDays());
    }

    @Test
    void enrollOfLastDayMakesHabitAcquiredTest() {
        HabitAssign assign = habitAssign(HabitAssignStatus.INPROGRESS, 20, 21);

        assign.enroll();

        assertEquals(21, assign.getWorkingDays());
        assertEquals(HabitAssignStatus.ACQUIRED, assign.getStatus());
    }

    @Test
    void unenrollOfAcquiredHabitReturnsItToProgressTest() {
        HabitAssign assign = habitAssign(HabitAssignStatus.ACQUIRED, 21, 21);

        assign.unenroll();

        assertEquals(20, assign.getWorkingDays());
        assertEquals(HabitAssignStatus.INPROGRESS, assign.getStatus());
    }

    @Test
    void enrollOfCancelledHabitIsForbiddenTest() {
        // Bug fixed by ADR002: before the refactoring a cancelled habit could still be
        // enrolled.
        HabitAssign assign = habitAssign(HabitAssignStatus.CANCELLED, 3, 21);

        assertThrows(IllegalHabitAssignStateException.class, assign::enroll);
    }

    @Test
    void illegalStateExceptionIsBadRequestTest() {
        HabitAssign assign = habitAssign(HabitAssignStatus.EXPIRED, 3, 21);

        BadRequestException exception = assertThrows(BadRequestException.class, assign::cancel);
        assertInstanceOf(IllegalHabitAssignStateException.class, exception);
    }

    @ParameterizedTest
    @EnumSource(HabitAssignStatus.class)
    void everyStatusHasStateTest(HabitAssignStatus status) {
        HabitAssignState state = HabitAssignStates.of(status);

        assertEquals(status, state.status());
        assertSame(state, HabitAssignStates.of(status));
    }

    @Test
    void nullStatusHasNoStateTest() {
        assertThrows(IllegalStateException.class, () -> HabitAssignStates.of(null));
    }

    @Test
    void changeStatusToSameStatusIsNoOpTest() {
        HabitAssign assign = habitAssign(HabitAssignStatus.ACQUIRED, 21, 21);

        assertDoesNotThrow(() -> assign.changeStatusTo(HabitAssignStatus.ACQUIRED));
        assertEquals(HabitAssignStatus.ACQUIRED, assign.getStatus());
    }

    @Test
    void changeStatusToUsesLifeCycleOperationsTest() {
        HabitAssign requested = habitAssign(HabitAssignStatus.REQUESTED, 0, 21);
        requested.changeStatusTo(HabitAssignStatus.INPROGRESS);
        assertEquals(HabitAssignStatus.INPROGRESS, requested.getStatus());

        HabitAssign inProgress = habitAssign(HabitAssignStatus.INPROGRESS, 3, 21);
        inProgress.changeStatusTo(HabitAssignStatus.CANCELLED);
        assertEquals(HabitAssignStatus.CANCELLED, inProgress.getStatus());
    }

    @Test
    void changeStatusToForbidsDirectAcquiredAndBackwardTransitionsTest() {
        HabitAssign inProgress = habitAssign(HabitAssignStatus.INPROGRESS, 3, 21);
        assertThrows(IllegalHabitAssignStateException.class,
            () -> inProgress.changeStatusTo(HabitAssignStatus.ACQUIRED));

        HabitAssign acquired = habitAssign(HabitAssignStatus.ACQUIRED, 21, 21);
        assertThrows(IllegalHabitAssignStateException.class,
            () -> acquired.changeStatusTo(HabitAssignStatus.REQUESTED));
        assertThrows(IllegalHabitAssignStateException.class,
            () -> acquired.changeStatusTo(null));
    }
}
