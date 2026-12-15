package greencity.exception.exceptions;

import lombok.experimental.StandardException;

/**
 * Thrown when an operation is not allowed for the current status of a habit
 * assign (State pattern, see ADR002). Extends {@link BadRequestException}, so
 * the client receives 400 Bad Request.
 */
@StandardException
public class IllegalHabitAssignStateException extends BadRequestException {
}
