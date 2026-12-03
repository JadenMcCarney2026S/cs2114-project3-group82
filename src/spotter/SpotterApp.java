package spotter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SpotterApp
{
    static final int NEARBY_RADIUS_KM = 2;

    private record GymPoint(double eastKm, double northKm) { }

    // Illustrative coordinates for the demo, in kilometers from a common origin.
    private static final Map<String, GymPoint> DEMO_GYMS = Map.of(
        "McComas Hall", new GymPoint(0, 0),
        "War Memorial Hall", new GymPoint(0.6, 0.3),
        "Blacksburg Aquatic Center", new GymPoint(1.2, 1.6),
        "Blacksburg Health & Fitness at The Weight Club", new GymPoint(3.5, 0.8));

    static String[] nearbyGymNames()
    {
        return DEMO_GYMS.keySet().stream().sorted().toArray(String[]::new);
    }

    private static boolean nearby(UserProfile user, UserProfile candidate)
    {
        return demoDistanceKm(user, candidate) <= NEARBY_RADIUS_KM;
    }

    static double demoDistanceKm(UserProfile user, UserProfile candidate)
    {
        GymPoint origin = DEMO_GYMS.get(user.getGym());
        GymPoint destination = DEMO_GYMS.get(candidate.getGym());
        if (origin == null || destination == null)
        {
            return Double.NaN;
        }
        return Math.hypot(origin.eastKm() - destination.eastKm(),
            origin.northKm() - destination.northKm());
    }

    public static void main(String[] args)
    {
        Map<Integer, MainLogic> sessions = createSessions();
        SpotterView view = new SpotterView(System.out);
        view.showInfo("Spotter demo: 1 Alice, 2 Bob, 3 Carol, 4 Dave. Active user: 1");
        view.showInfo("Alice, Bob, Dave: Running | Carol: Swimming + Running");
        SpotterController controller = new SpotterController(sessions, 1, view);
        Scanner input = new Scanner(System.in);
        if (args.length == 1 && args[0].equals("--demo"))
        {
            runGuidedDemo(controller, view, input);
        }
        else
        {
            controller.run(input);
        }
    }

    static Map<Integer, MainLogic> createSessions()
    {
        return createSessions(false, List.of());
    }

    static Map<Integer, MainLogic> createNearbySessions()
    {
        return createSessions(true, List.of());
    }

    static Map<Integer, MainLogic> createDesktopSessions(boolean nearby)
    {
        return createSessions(nearby, List.of(
            new UserProfile(5, "Eli", 22, Map.of("Running", "Intermediate",
                "Strength training", "Advanced"), "Build strength", "McComas Hall",
                "Afternoon", "Looking for a lifting partner and an occasional easy run.",
                demoPhoto("demo-eli.jpg")),
            new UserProfile(6, "Noah", 24, Map.of("Running", "Beginner",
                "Strength training", "Intermediate"), "Train consistently",
                "War Memorial Hall", "Evening", "Happy to alternate cardio and lifting days.",
                demoPhoto("demo-noah.jpg")),
            new UserProfile(7, "Leo", 21, Map.of("Running", "Intermediate",
                "Cycling", "Beginner"), "Build endurance", "McComas Hall",
                "Morning", "Up for a steady pace and a workout before class.",
                demoPhoto("demo-leo.jpg"))));
    }

    static Map<Integer, MainLogic> createPresentationSessions()
    {
        Map<Integer, MainLogic> sessions = createDesktopSessions(true);
        MainLogic alice = sessions.get(1);
        MainLogic bob = sessions.get(2);
        alice.swipeCurrentProfile(SwipeAction.RIGHT);
        bob.swipeCurrentProfile(SwipeAction.RIGHT);
        bob.sendMessage(1, "Meet at War Memorial before our run?");
        alice.sendMessage(2, "Sounds good. I added two exercises to our routine.");
        alice.addWorkoutExercise(2, "Goblet squat", 3, 10, 25);
        alice.addWorkoutExercise(2, "Push-up", 3, 12, 0);
        alice.completeWorkout(2);
        return sessions;
    }

    private static byte[] demoPhoto(String file)
    {
        try (var photo = SpotterApp.class.getResourceAsStream("photos/" + file))
        {
            return photo == null ? null : photo.readAllBytes();
        }
        catch (java.io.IOException error)
        {
            throw new java.io.UncheckedIOException("Cannot load demo photo " + file, error);
        }
    }

    private static Map<Integer, MainLogic> createSessions(boolean nearby,
        List<UserProfile> extraProfiles)
    {
        List<UserProfile> users = new ArrayList<>(List.of(
            new UserProfile(1, "Alice", 20, Map.of("Running", "Beginner"),
                "Build endurance", "McComas Hall", "Morning", "Looking for a steady workout partner."),
            new UserProfile(2, "Bob", 21, Map.of("Running", "Intermediate"),
                "Train for a 10K", "War Memorial Hall", "Evening", "Easy runs and good company."),
            new UserProfile(3, "Carol", 22, Map.of("Swimming", "Beginner", "Running", "Beginner"),
                "Improve technique", "Blacksburg Aquatic Center", "Afternoon", "Learning one lap at a time."),
            new UserProfile(4, "Dave", 23, Map.of("Running", "Beginner"),
                "Stay consistent", "Blacksburg Health & Fitness at The Weight Club", "Weekend", "Always up for a relaxed run.")));
        users.addAll(extraProfiles);
        MatchManager matches = new MatchManager();
        ChatManager chat = new ChatManager(matches);
        WorkoutManager workouts = new WorkoutManager(matches);
        Map<Integer, MainLogic> sessions = new LinkedHashMap<>();
        for (UserProfile user : users)
        {
            ProfileManager profiles = nearby
                ? new ProfileManager(user, SpotterApp::nearby) : new ProfileManager(user);
            MainLogic model = new MainLogic(profiles, chat, workouts);
            for (UserProfile candidate : users)
            {
                model.addProfile(candidate);
            }
            sessions.put(user.getUserId(), model);
        }
        return sessions;
    }

    private static void runGuidedDemo(SpotterController controller,
        SpotterView view, Scanner input)
    {
        String[][] steps = {
            {"Retrieve Bob without consuming the queue", "profile"},
            {"A message before matching must be rejected", "send 2 Hello"},
            {"Alice likes Bob; Carol becomes the next profile", "right"},
            {"One-sided like does not create a match", "matches"},
            {"Alice passes Carol; Dave becomes the next profile", "left"},
            {"Alice passes Dave; the queue is now empty", "left"},
            {"Swiping an empty queue is safe", "right"},
            {"Switch to Bob's independent session", "user 2"},
            {"Bob likes Alice: a real mutual match is created", "right"},
            {"Inspect the mutual match", "matches"},
            {"Bob adds a bodyweight exercise to the shared routine", "exercise 1 3 12 0 Push ups"},
            {"Reject an exercise with zero sets", "exercise 1 0 12 0 Invalid"},
            {"Bob sends Alice a message", "send 1 Hello Alice"},
            {"Return to Alice's existing session", "user 1"},
            {"Alice can also see the match", "matches"},
            {"Alice reads Bob's exercise", "workout 2"},
            {"Alice edits the first exercise in their shared routine", "editexercise 2 1 4 10 0 Push ups"},
            {"Switch to Bob to check the updated exercise", "user 2"},
            {"Bob sees the same updated routine", "workout 1"},
            {"Return to Alice to reply", "user 1"},
            {"Alice replies", "send 2 Hi Bob"},
            {"Read both messages", "chat 2"},
            {"Switch to Carol, who shares Running but has no mutual match", "user 3"},
            {"Carol cannot read Alice and Bob's messages", "chat 1"},
            {"Carol cannot read Alice and Bob's routine", "workout 1"},
            {"Malformed IDs produce an error, not a crash", "user abc"}
        };
        view.showInfo("\nGUIDED DEMO - press Enter for each step; type quit to stop.");
        for (int i = 0; i < steps.length; i++)
        {
            view.showInfo("\n[" + (i + 1) + "/" + steps.length + "] " + steps[i][0]);
            view.showInfo("Command: " + steps[i][1] + "  (Enter to run)");
            if (!input.hasNextLine() || input.nextLine().trim().equalsIgnoreCase("quit"))
            {
                view.showInfo("Demo stopped.");
                return;
            }
            controller.handleCommand(steps[i][1]);
        }
        view.showInfo("\nDemo complete. Restart without --demo for free input.");
    }
}
