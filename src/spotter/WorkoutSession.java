
package spotter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a completed workout session.
 *
 * @author Gowri Pajjur
 * @version 2026.12.02
 */
public final class WorkoutSession
{
    private final LocalDateTime completedAt;
    private final int partnerId;
    private final List<Workout.Exercise> exercises;

    /**
     * Creates a completed workout session.
     *
     * @param completedAt
     *            the completion time
     * @param partnerId
     *            the workout partner's ID
     * @param exercises
     *            the completed exercises
     */
    public WorkoutSession(
        LocalDateTime completedAt,
        int partnerId,
        List<Workout.Exercise> exercises)
    {
        if (completedAt == null || partnerId <= 0 || exercises == null
            || exercises.isEmpty() || exercises.stream().anyMatch(e -> e == null))
        {
            throw new IllegalArgumentException(
                "Invalid completed workout session");
        }

        this.completedAt = completedAt;
        this.partnerId = partnerId;
        this.exercises = List.copyOf(exercises);
    }

    public LocalDateTime getCompletedAt()
    {
        return completedAt;
    }

    public int getPartnerId()
    {
        return partnerId;
    }

    public List<Workout.Exercise> getExercises()
    {
        return exercises;
    }
}
