package spotter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.ImageIcon;

final class SpotterProfilePhoto
{
    private SpotterProfilePhoto()
    {
    }

    static byte[] read(Path photo) throws IOException
    {
        try (var input = Files.newInputStream(photo))
        {
            return SpotterAccounts.normalizePhoto(
                input.readNBytes(SpotterAccounts.MAX_PHOTO_BYTES + 1));
        }
    }

    static ImageIcon icon(UserProfile profile)
    {
        byte[] photo = profile.getPhoto();
        if (photo != null)
        {
            return new ImageIcon(photo);
        }
        String file = switch (profile.getUserId())
        {
            case 1 -> "demo-1.jpg";
            case 2 -> "demo-2.jpg";
            case 3 -> "demo-7.jpg";
            case 4 -> "demo-3.jpg";
            default -> null;
        };
        var resource = file == null ? null
            : SpotterProfilePhoto.class.getResource("photos/" + file);
        return resource == null ? null : new ImageIcon(resource);
    }
}
