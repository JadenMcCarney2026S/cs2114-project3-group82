package spotter;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiPredicate;

public class ProfileManager
{
    private final LinkedQueue<UserProfile> profileQueue;
    private final Set<Integer> seenProfileIds;
    private final UserProfile currentUser;
    private final BiPredicate<UserProfile, UserProfile> locationFilter;
    
    public ProfileManager(UserProfile currentUser)
    {
        this(currentUser, (user, candidate) -> true);
    }

    ProfileManager(UserProfile currentUser, BiPredicate<UserProfile, UserProfile> locationFilter)
    {
        if (currentUser == null)
        {
            throw new IllegalArgumentException("Current user cannot be null");
        }
        
        this.currentUser = currentUser;
        this.locationFilter = locationFilter;
        profileQueue = new LinkedQueue<>();
        seenProfileIds = new HashSet<>();
    }
    
    public boolean addProfile(UserProfile profile)
    {
        if (profile == null)
        {
            throw new IllegalArgumentException("Profile cannot be null");
        }
        
        if (profile.getUserId() == currentUser.getUserId()
            || seenProfileIds.contains(profile.getUserId()))
        {
            return false;
        }
        
        boolean sharedInterest = false;
        
        for (String activity : currentUser.getWorkoutExperience().keySet())
        {
            if (profile.getWorkoutExperience().containsKey(activity))
            {
                sharedInterest = true;
                break;
            }
        }

        if (!sharedInterest || !locationFilter.test(currentUser, profile))
        {
            return false;
        }

        profileQueue.enqueue(profile);
        seenProfileIds.add(profile.getUserId());
        return true;
     }
    
    UserProfile getCurrentUser()
    {
        return currentUser;
    }

    ProfileManager forUser(UserProfile user)
    {
        return new ProfileManager(user, locationFilter);
    }

    public UserProfile getNextProfile()
    {
        if (profileQueue.isEmpty())
        {
            return null;
        }
        
        return profileQueue.peek();
    }
    
    public UserProfile removeNextProfile()
    {
        if (profileQueue.isEmpty())
        {
            return null;
        }
        return profileQueue.dequeue();
    }
    
    public boolean isEmpty()
    {
        return profileQueue.isEmpty();
    }
}
