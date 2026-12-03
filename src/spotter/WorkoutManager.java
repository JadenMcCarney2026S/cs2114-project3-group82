package spotter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.ArrayList;

public final class WorkoutManager
{
    private record Pair(int first, int second)
    {
        static Pair of(int first, int second)
        {
            return new Pair(Math.min(first, second), Math.max(first, second));
        }
    }

    private final MatchManager matches;
    private final Map<Pair, Workout> sharedWorkouts = new HashMap<>();
    private final Map<Integer, Workout> personalWorkouts = new HashMap<>();
    private final Map<Integer, List<WorkoutSession>> workoutHistory =
        new HashMap<>();

    public WorkoutManager()
    {
        matches = null;
    }

    public WorkoutManager(MatchManager matches)
    {
        if (matches == null)
        {
            throw new IllegalArgumentException("Match manager cannot be null");
        }
        this.matches = matches;
    }

    boolean uses(MatchManager matchManager)
    {
        return matches == matchManager;
    }

    public boolean addWorkoutExercise(int userId, int otherId, String name, int sets,
        int reps, double weight)
    {
        if (matches == null || !matches.areMatched(userId, otherId))
        {
            return false;
        }
        Workout.Exercise exercise;
        try
        {
            exercise = new Workout.Exercise(name, sets, reps, weight);
        }
        catch (IllegalArgumentException invalidExercise)
        {
            return false;
        }
        Pair pair = Pair.of(userId, otherId);
        Workout updated = sharedWorkouts.getOrDefault(pair, Workout.EMPTY)
            .appendSharedExercise(exercise);
        sharedWorkouts.put(pair, updated);
        return true;
    }

    public boolean editWorkoutExercise(int userId, int otherId, int position,
        String name, int sets, int reps, double weight)
    {
        List<Workout.Exercise> exercises = getWorkout(userId, otherId);
        if (position < 1 || position > exercises.size())
        {
            return false;
        }
        Workout.Exercise exercise;
        try
        {
            exercise = new Workout.Exercise(name, sets, reps, weight);
        }
        catch (IllegalArgumentException invalidExercise)
        {
            return false;
        }
        Pair pair = Pair.of(userId, otherId);
        sharedWorkouts.put(pair, sharedWorkouts.get(pair)
            .replaceSharedExercise(position - 1, exercise));
        return true;
    }

    public List<Workout.Exercise> getWorkout(int userId, int otherId)
    {
        if (matches == null || !matches.areMatched(userId, otherId))
        {
            return List.of();
        }
        return sharedWorkouts.getOrDefault(Pair.of(userId, otherId), Workout.EMPTY)
            .getSharedExercises();
    }

    public void addWorkout(int userId, Workout workout)
    {
        if (workout == null)
        {
            throw new IllegalArgumentException("Workout cannot be null");
        }
        personalWorkouts.put(userId, workout);
    }

    public Workout getWorkout(int userId)
    {
        return personalWorkouts.get(userId);
    }
    

    /**
     * Saves a completed shared workout for both matched users.
     *
     * @param userId
     *            the current user's ID
     * @param otherId
     *            the workout partner's ID
     * @return true if the workout was completed
     */
    public boolean completeWorkout(int userId, int otherId)
    {
        if (matches == null || !matches.areMatched(userId, otherId))
        {
            return false;
        }

        List<Workout.Exercise> exercises = getWorkout(userId, otherId);

        if (exercises.isEmpty())
        {
            return false;
        }

        LocalDateTime completedAt = LocalDateTime.now();

        WorkoutSession userSession =
            new WorkoutSession(completedAt, otherId, exercises);
        WorkoutSession partnerSession =
            new WorkoutSession(completedAt, userId, exercises);

        workoutHistory.computeIfAbsent(userId, id -> new ArrayList<>())
            .add(userSession);

        workoutHistory.computeIfAbsent(otherId, id -> new ArrayList<>())
            .add(partnerSession);

        return true;
    }

    /**
     * Returns the completed workout history for a user.
     *
     * @param userId
     *            the user's ID
     * @return a copy of the user's workout history
     */
    public List<WorkoutSession> getWorkoutHistory(int userId)
    {
        return List.copyOf(
            workoutHistory.getOrDefault(userId, List.of()));
    }

}
