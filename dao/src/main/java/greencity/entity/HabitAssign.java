package greencity.entity;

import greencity.entity.state.HabitAssignState;
import greencity.entity.state.HabitAssignStates;
import greencity.enums.HabitAssignStatus;
import greencity.exception.exceptions.IllegalHabitAssignStateException;
import jakarta.persistence.JoinColumn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder
@Table(name = "habit_assign")
public class HabitAssign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(name = "create_date", nullable = false)
    private ZonedDateTime createDate;

    @Column(name = "status", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private HabitAssignStatus status;

    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "working_days", nullable = false)
    private Integer workingDays;

    @Column(name = "habit_streak", nullable = false)
    private Integer habitStreak;

    @Column(name = "last_enrollment", nullable = false)
    private ZonedDateTime lastEnrollmentDate;

    /**
     * This variable shows that the progress notification has displayed and habit
     * has enough progress (from 80 to 100 %) to be in status ACQUIRED. Now user can
     * change status from INPROGRESS to ACQUIRED or continue to enroll habit to
     * 100%.
     *
     */
    @Column(name = "progress_notification_has_displayed", nullable = false)
    private Boolean progressNotificationHasDisplayed;

    @Column(name = "is_private", nullable = false)
    private Boolean isPrivate;

    @OneToMany(mappedBy = "habitAssign", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<UserToDoListItem> userToDoListItems;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id")
    private Habit habit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "habitAssign", cascade = CascadeType.ALL)
    private List<HabitStatistic> habitStatistic;

    @OneToMany(mappedBy = "habitAssign", cascade = CascadeType.ALL)
    private List<HabitStatusCalendar> habitStatusCalendars;

    @OneToMany(mappedBy = "inviterHabitAssign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HabitInvitation> invitationsSent;

    @OneToMany(mappedBy = "inviteeHabitAssign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HabitInvitation> invitationsReceived;

    /**
     * Marks one more day of the habit as done. Allowed only for habits in progress;
     * the habit becomes acquired when its duration is reached.
     */
    public void enroll() {
        currentState().enroll(this);
    }

    /**
     * Cancels a previously marked day. Allowed for habits in progress and acquired
     * habits (an acquired habit returns to progress).
     */
    public void unenroll() {
        currentState().unenroll(this);
    }

    /**
     * Accepts an invitation to the habit. Allowed only for requested habits.
     */
    public void acceptInvitation() {
        currentState().acceptInvitation(this);
    }

    /**
     * Cancels the habit. Allowed only for habits in progress.
     */
    public void cancel() {
        currentState().cancel(this);
    }

    /**
     * Marks the habit as expired. Allowed only for habits in progress.
     */
    public void expire() {
        currentState().expire(this);
    }

    /**
     * Changes the status through the corresponding life cycle operation, so that
     * only valid transitions are possible.
     *
     * @param target requested status.
     * @throws IllegalHabitAssignStateException if the transition is not allowed.
     */
    public void changeStatusTo(HabitAssignStatus target) {
        if (target == null) {
            throw new IllegalHabitAssignStateException("Target status must not be null");
        }
        if (target == status) {
            return;
        }
        switch (target) {
            case INPROGRESS -> acceptInvitation();
            case CANCELLED -> cancel();
            case EXPIRED -> expire();
            default -> throw new IllegalHabitAssignStateException(
                "Status " + target + " cannot be set directly, current status is " + status);
        }
    }

    private HabitAssignState currentState() {
        return HabitAssignStates.of(status);
    }
}
