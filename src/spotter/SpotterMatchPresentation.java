package spotter;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Celebration screen for an already-established mutual match. */
final class SpotterMatchPresentation extends JPanel
{
    private final JButton messageButton;

    SpotterMatchPresentation(UserProfile current, UserProfile partner,
        Runnable message, Runnable continueDiscovery)
    {
        setName("matchPresentation");
        setBackground(SpotterSwingTheme.BACKGROUND);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        getAccessibleContext().setAccessibleName("It's a match");
        setFocusCycleRoot(true);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
            javax.swing.KeyStroke.getKeyStroke("ESCAPE"), "dismissMatch");
        getActionMap().put("dismissMatch", new javax.swing.AbstractAction()
        {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event)
            {
                continueDiscovery.run();
            }
        });

        add(Box.createVerticalGlue());
        add(heading("IT'S A MATCH", 36, Font.BOLD | Font.ITALIC, SpotterSwingTheme.ACCENT));
        add(Box.createVerticalStrut(8));
        add(heading("You both liked each other.", 15, Font.PLAIN, SpotterSwingTheme.MUTED));
        add(Box.createVerticalStrut(24));

        Box people = Box.createHorizontalBox();
        people.setAlignmentX(Component.CENTER_ALIGNMENT);
        people.add(person(current));
        people.add(Box.createHorizontalStrut(16));
        people.add(person(partner));
        add(people);

        add(Box.createVerticalStrut(28));
        messageButton = action("Send a message", "matchMessage", true, message);
        add(messageButton);
        add(Box.createVerticalStrut(8));
        add(action("Keep discovering", "matchContinue", false, continueDiscovery));
        add(Box.createVerticalGlue());
    }

    @Override
    public void addNotify()
    {
        super.addNotify();
        javax.swing.SwingUtilities.invokeLater(messageButton::requestFocusInWindow);
    }

    private static JLabel heading(String text, int size, int weight, Color color)
    {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", true);
        label.setForeground(color);
        label.setFont(new Font(Font.SANS_SERIF, weight, size));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private static Box person(UserProfile profile)
    {
        Box card = Box.createVerticalBox();
        JLabel avatar = heading(profile.getName().substring(0, 1).toUpperCase(
            java.util.Locale.ROOT), 40, Font.BOLD, SpotterSwingTheme.INK);
        avatar.setHorizontalAlignment(JLabel.CENTER);
        avatar.setBackground(SpotterSwingTheme.SURFACE);
        avatar.setOpaque(true);
        avatar.setPreferredSize(new Dimension(120, 120));
        avatar.setMaximumSize(new Dimension(120, 120));
        ImageIcon photo = portrait(profile, 120, 120);
        if (photo != null)
        {
            avatar.setIcon(photo);
            avatar.setText("");
            avatar.setOpaque(false);
        }
        avatar.getAccessibleContext().setAccessibleName(profile.getName() + "'s photo");
        card.add(avatar);
        card.add(Box.createVerticalStrut(8));
        JLabel name = heading(profile.getName(), 16, Font.BOLD, SpotterSwingTheme.INK);
        name.setHorizontalAlignment(JLabel.CENTER);
        name.setMaximumSize(new Dimension(120, 24));
        card.add(name);
        return card;
    }

    private static JButton action(String title, String name, boolean primary, Runnable handler)
    {
        JButton button = new JButton(title)
        {
            @Override
            protected void paintComponent(Graphics graphics)
            {
                Graphics2D draw = (Graphics2D)graphics.create();
                draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                draw.setColor(primary ? SpotterSwingTheme.ACCENT : SpotterSwingTheme.SURFACE);
                draw.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 48, 48);
                if (getModel().isRollover() || getModel().isPressed())
                {
                    draw.setComposite(AlphaComposite.SrcOver.derive(getModel().isPressed() ? .20f : .10f));
                    draw.setColor(primary ? SpotterSwingTheme.BACKGROUND : SpotterSwingTheme.INK);
                    draw.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 48, 48);
                    draw.setComposite(AlphaComposite.SrcOver);
                }
                if (hasFocus())
                {
                    draw.setColor(primary ? SpotterSwingTheme.BACKGROUND : SpotterSwingTheme.ACCENT);
                    draw.setStroke(new BasicStroke(2));
                    draw.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 40, 40);
                }
                draw.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setName(name);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        button.setForeground(primary ? SpotterSwingTheme.BACKGROUND : SpotterSwingTheme.INK);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setPreferredSize(new Dimension(264, 48));
        button.setMaximumSize(new Dimension(264, 48));
        button.addActionListener(event -> handler.run());
        return button;
    }

    @Override
    protected void paintComponent(Graphics graphics)
    {
        super.paintComponent(graphics);
        Graphics2D draw = (Graphics2D)graphics.create();
        int width = getWidth();
        int height = getHeight();
        draw.setPaint(new RadialGradientPaint(width / 2f, height / 2f,
            Math.max(1, Math.min(width, height) * .60f), new float[] { 0f, 1f },
            new Color[] { new Color(0x293512), SpotterSwingTheme.BACKGROUND }));
        draw.fillRect(0, 0, width, height);
        draw.dispose();
    }

    static ImageIcon portrait(UserProfile profile, int width, int height)
    {
        ImageIcon source = SpotterProfilePhoto.icon(profile);
        if (source == null || source.getIconWidth() < 1 || source.getIconHeight() < 1)
        {
            return null;
        }
        double scale = Math.max((double)width / source.getIconWidth(),
            (double)height / source.getIconHeight());
        int scaledWidth = (int)Math.ceil(source.getIconWidth() * scale);
        int scaledHeight = (int)Math.ceil(source.getIconHeight() * scale);
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D draw = image.createGraphics();
        draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        draw.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        draw.setColor(Color.WHITE);
        int arc = Math.min(24, Math.min(width, height));
        draw.fill(new RoundRectangle2D.Double(0, 0, width, height, arc, arc));
        draw.setComposite(AlphaComposite.SrcIn);
        draw.drawImage(source.getImage(), (width - scaledWidth) / 2,
            (int)((height - scaledHeight) * .30), scaledWidth, scaledHeight, null);
        draw.dispose();
        return new ImageIcon(image);
    }
}
