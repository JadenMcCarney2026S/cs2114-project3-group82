package spotter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

final class SpotterProfilePresentation extends JPanel
{
    private final JPanel content = new JPanel();

    SpotterProfilePresentation()
    {
        super(new BorderLayout());
        setName("profileScreen");
        setBackground(SpotterSwingTheme.BACKGROUND);
        content.setBackground(SpotterSwingTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);
    }

    void showProfile(UserProfile profile)
    {
        content.removeAll();
        JLabel name = label(profile.getName() + ", " + profile.getAge(), 30, SpotterSwingTheme.INK);
        Portrait portrait = new Portrait(profile);
        if (portrait.image != null)
        {
            addBlock(name, 16);
            addBlock(portrait, 20);
        }
        else
        {
            JPanel heading = new JPanel(new BorderLayout(16, 0));
            heading.setOpaque(false);
            heading.add(portrait, BorderLayout.WEST);
            heading.add(name, BorderLayout.CENTER);
            heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            addBlock(heading, 24);
        }
        if (!profile.getBio().isBlank())
        {
            JTextArea bio = new JTextArea(profile.getBio());
            bio.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            bio.setForeground(SpotterSwingTheme.INK);
            bio.setBackground(SpotterSwingTheme.BACKGROUND);
            bio.setEditable(false);
            bio.setLineWrap(true);
            bio.setWrapStyleWord(true);
            bio.setMaximumSize(new Dimension(Integer.MAX_VALUE, bio.getPreferredSize().height * 4));
            addBlock(bio, 16);
        }
        addBlock(label("TRAINING", 13, SpotterSwingTheme.MUTED), 8);
        profile.getWorkoutExperience().entrySet().stream().sorted(Map.Entry.comparingByKey())
            .forEach(activity -> addChip(activity.getKey() + "  ·  " + activity.getValue()));
        if (!profile.getPreferredTime().isBlank())
        {
            addChip("Preferred time  ·  " + profile.getPreferredTime());
        }
        if (!profile.getGym().isBlank())
        {
            addChip("Gym  ·  " + profile.getGym());
        }
        if (!profile.getGoal().isBlank())
        {
            addChip("Goal  ·  " + profile.getGoal());
        }
        content.revalidate();
        content.repaint();
    }

    private void addChip(String text)
    {
        JLabel chip = new JLabel(text)
        {
            @Override
            protected void paintComponent(Graphics graphics)
            {
                Graphics2D background = (Graphics2D)graphics.create();
                background.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                background.setColor(SpotterSwingTheme.SURFACE);
                background.fillRoundRect(0, 0, getWidth(), getHeight(),
                    getHeight(), getHeight());
                background.dispose();
                super.paintComponent(graphics);
            }
        };
        style(chip, 14, SpotterSwingTheme.INK);
        chip.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        chip.setToolTipText(text);
        addBlock(chip, 8);
    }

    private void addBlock(javax.swing.JComponent component, int gap)
    {
        component.setAlignmentX(LEFT_ALIGNMENT);
        content.add(component);
        content.add(Box.createVerticalStrut(gap));
    }

    private static JLabel label(String text, int size, Color color)
    {
        JLabel result = new JLabel(text);
        style(result, size, color);
        return result;
    }

    private static void style(JLabel label, int size, Color color)
    {
        label.putClientProperty("html.disable", true);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        label.setForeground(color);
    }

    private static final class Portrait extends JPanel
    {
        private final Image image;
        private final String initial;

        Portrait(UserProfile profile)
        {
            ImageIcon photo = SpotterProfilePhoto.icon(profile);
            image = photo == null ? null : photo.getImage();
            initial = profile.getName().substring(0, profile.getName().offsetByCodePoints(0, 1));
            setOpaque(false);
            setPreferredSize(image == null ? new Dimension(72, 72) : new Dimension(320, 400));
            setMaximumSize(image == null ? new Dimension(72, 72)
                : new Dimension(Integer.MAX_VALUE, 440));
            getAccessibleContext().setAccessibleName("Profile photo for " + profile.getName());
        }

        @Override
        protected void paintComponent(Graphics graphics)
        {
            super.paintComponent(graphics);
            Graphics2D portrait = (Graphics2D)graphics.create();
            portrait.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            portrait.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24);
            portrait.setColor(SpotterSwingTheme.SURFACE);
            portrait.fill(clip);
            portrait.clip(clip);
            if (image != null && image.getWidth(this) > 0 && image.getHeight(this) > 0)
            {
                double scale = Math.max((double)getWidth() / image.getWidth(this),
                    (double)getHeight() / image.getHeight(this));
                int width = (int)Math.ceil(image.getWidth(this) * scale);
                int height = (int)Math.ceil(image.getHeight(this) * scale);
                portrait.drawImage(image, (getWidth() - width) / 2,
                    (getHeight() - height) / 3, width, height, this);
            }
            else
            {
                portrait.setColor(SpotterSwingTheme.ACCENT);
                portrait.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
                var metrics = portrait.getFontMetrics();
                portrait.drawString(initial, (getWidth() - metrics.stringWidth(initial)) / 2,
                    (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            }
            portrait.dispose();
        }
    }
}
