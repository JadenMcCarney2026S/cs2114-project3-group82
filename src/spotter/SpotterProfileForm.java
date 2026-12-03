package spotter;

import static spotter.SpotterSwingTheme.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;

final class SpotterProfileForm extends JPanel
{
    private final JTextField name = textField("profileName");
    private final JTextField age = textField("profileAge");
    private final JTextField goal = textField("profileGoal");
    private final JTextField time = textField("profilePreferredTime");
    private final JTextArea bio = new JTextArea(3, 1);
    private final JLabel error = new JLabel(" ");
    private final JLabel photoPreview = new JLabel("No photo", SwingConstants.CENTER);
    private final JButton removePhoto = action("Remove", "profileRemovePhoto", SURFACE, INK);
    private byte[] photo;
    private final JComboBox<String> gym;
    private final JComboBox<String> activity = choice("profileActivity",
        "Running", "Swimming", "Strength training", "Cycling", "Basketball",
        "Volleyball", "Badminton", "Pickleball", "Tennis", "Table tennis",
        "Racquetball", "Squash", "Boxing", "Yoga", "Pilates", "Dance",
        "CrossFit", "Bouldering", "Climbing", "Soccer", "Flag football",
        "Ultimate frisbee", "Golf", "Disc golf", "Roller hockey", "Calisthenics");
    private final JComboBox<String> level = choice("profileLevel",
        "Beginner", "Intermediate", "Advanced");

    SpotterProfileForm(boolean nearby, IntSupplier nextId, Predicate<UserProfile> save,
        Runnable cancel)
    {
        super(new BorderLayout());
        setName("profileForm");
        setBackground(BACKGROUND);

        gym = choice("profileGym", nearby ? SpotterApp.nearbyGymNames() : new String[] {
            "", "War Memorial Hall", "McComas Hall", "Venture Out Center",
            "Rec Sports Field House", "Washington Street Courts",
            "Prairie Quad Fitness Park", "VT Intramural Fields",
            "Sand Volleyball Courts", "VT Golf Course", "Disc Golf Course",
            "Drillfield", "Roller Hockey Rink", "Venture Out Challenge Course",
            "Blacksburg Health & Fitness at The Weight Club", "Anytime Fitness",
            "Zeffer Fitness", "460 Fitness", "Blacksburg Boxing and Fitness",
            "In Balance Yoga", "Blacksburg Community Center",
            "Crimper's Climbing Gym", "Blacksburg Aquatic Center",
            "Christiansburg Aquatic Center" });
        gym.setEditable(!nearby);
        if (gym.getEditor().getEditorComponent() instanceof JTextField editor)
        {
            editor.setBackground(FIELD);
            editor.setForeground(INK);
            editor.setCaretColor(INK);
            editor.setBorder(null);
        }
        bio.setName("profileBio");
        bio.setForeground(INK);
        bio.setBackground(FIELD);
        bio.setCaretColor(INK);
        bio.setFont(new Font(FONT, Font.PLAIN, 14));
        bio.setLineWrap(true);
        bio.setWrapStyleWord(true);
        bio.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

        JPanel fields = new JPanel();
        fields.setBackground(BACKGROUND);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBorder(BorderFactory.createEmptyBorder(16, 20, 24, 20));
        append(fields, heading("Create your profile", 28, INK), 20);
        append(fields, photoField(), 24);
        append(fields, pair(field("Name", name), field("Age", age), 0.68), 14);
        append(fields, pair(field("Activity", activity), field("Experience", level), 0.5), 14);
        append(fields, field(nearby ? "Gym" : "Gym (optional)", gym), 20);

        JPanel optional = new JPanel();
        optional.setOpaque(false);
        optional.setLayout(new BoxLayout(optional, BoxLayout.Y_AXIS));
        optional.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        append(optional, field("Training goal", goal), 14);
        append(optional, field("Preferred time", time), 14);
        JScrollPane bioInput = new JScrollPane(bio);
        bioInput.setName("profileBioScroll");
        bioInput.setBorder(BorderFactory.createLineBorder(LINE));
        bioInput.setPreferredSize(new Dimension(100, 86));
        append(optional, field("About you", bioInput, bio), 0);
        optional.setVisible(false);
        JButton more = action("Add more details  +", "profileMoreDetails", SURFACE, INK);
        more.addActionListener(event -> {
            boolean expanded = !optional.isVisible();
            optional.setVisible(expanded);
            more.setText(expanded ? "Hide extra details  −" : "Add more details  +");
        });
        append(fields, more, 0);
        append(fields, optional, 0);

        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI()
        {
            @Override
            protected void configureScrollBarColors()
            {
                trackColor = BACKGROUND;
                thumbColor = LINE;
                thumbDarkShadowColor = LINE;
                thumbHighlightColor = LINE;
                thumbLightShadowColor = LINE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation)
            {
                return scrollSpacer();
            }

            @Override
            protected JButton createIncreaseButton(int orientation)
            {
                return scrollSpacer();
            }
        });
        add(scroll, BorderLayout.CENTER);

        JButton saveButton = action("Create profile", "profileSave", ACCENT, BACKGROUND);
        JButton cancelButton = action("Cancel", "profileCancel", SURFACE, INK);
        saveButton.addActionListener(event -> submit(nearby, nextId, save));
        cancelButton.addActionListener(event -> cancel.run());
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);
        actions.add(cancelButton);
        actions.add(saveButton);

        error.setName("profileError");
        error.setForeground(new Color(0xFFB39D));
        error.setFont(new Font(FONT, Font.PLAIN, 13));
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setBackground(BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 20, 12, 20));
        footer.add(error, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel photoField()
    {
        photoPreview.setName("profilePhotoPreview");
        photoPreview.setPreferredSize(new Dimension(104, 126));
        photoPreview.setOpaque(true);
        photoPreview.setBackground(SURFACE);
        photoPreview.setForeground(MUTED);
        photoPreview.getAccessibleContext().setAccessibleName("Profile photo preview");

        JButton choose = action("Choose photo", "profileChoosePhoto", SURFACE, INK);
        choose.addActionListener(event -> {
            JFileChooser picker = new JFileChooser();
            picker.setDialogTitle("Choose profile photo");
            picker.setAcceptAllFileFilterUsed(false);
            picker.setFileFilter(new FileNameExtensionFilter("JPEG and PNG photos", "jpg", "jpeg", "png"));
            if (picker.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            {
                selectPhoto(picker.getSelectedFile().toPath());
            }
        });
        removePhoto.setVisible(false);
        removePhoto.addActionListener(event -> {
            photo = null;
            photoPreview.setIcon(null);
            photoPreview.setText("No photo");
            removePhoto.setVisible(false);
            error.setText(" ");
        });
        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        append(controls, heading("Photo (optional)", 13, MUTED), 8);
        append(controls, choose, 4);
        append(controls, removePhoto, 0);

        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.add(photoPreview, BorderLayout.WEST);
        row.add(controls, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    void selectPhoto(Path path)
    {
        try
        {
            byte[] selected = SpotterProfilePhoto.read(path);
            ImageIcon source = new ImageIcon(selected);
            double scale = Math.min(104.0 / source.getIconWidth(), 126.0 / source.getIconHeight());
            Image preview = source.getImage().getScaledInstance(
                Math.max(1, (int)(source.getIconWidth() * scale)),
                Math.max(1, (int)(source.getIconHeight() * scale)), Image.SCALE_SMOOTH);
            photo = selected;
            photoPreview.setIcon(new ImageIcon(preview));
            photoPreview.setText("");
            removePhoto.setVisible(true);
            error.setText(" ");
        }
        catch (IOException unreadable)
        {
            error.setText("The photo couldn’t be read.");
        }
        catch (IllegalArgumentException invalid)
        {
            error.setText(invalid.getMessage());
        }
    }

    void focusName()
    {
        SwingUtilities.invokeLater(name::requestFocusInWindow);
    }

    private void submit(boolean nearby, IntSupplier nextId, Predicate<UserProfile> save)
    {
        String displayName = name.getText().strip();
        if (displayName.isEmpty())
        {
            error.setText("Enter your name.");
            name.requestFocusInWindow();
            return;
        }

        int years;
        try
        {
            years = Integer.parseInt(age.getText().strip());
            if (years < 1)
            {
                throw new NumberFormatException();
            }
        }
        catch (NumberFormatException invalidAge)
        {
            error.setText("Enter a positive whole-number age.");
            age.requestFocusInWindow();
            return;
        }

        String gymName = (String)(nearby ? gym.getSelectedItem() : gym.getEditor().getItem());
        UserProfile profile = new UserProfile(nextId.getAsInt(), displayName, years,
            Map.of((String)activity.getSelectedItem(), (String)level.getSelectedItem()),
            goal.getText(), gymName == null ? "" : gymName, time.getText(), bio.getText(), photo);
        error.setText(" ");
        if (!save.test(profile))
        {
            error.setText("Couldn’t create the profile. Try again.");
        }
    }

    private static JPanel field(String label, JComponent input)
    {
        return field(label, input, input);
    }

    private static JPanel field(String label, JComponent input, JComponent labelTarget)
    {
        JPanel field = new JPanel(new BorderLayout(0, 5));
        field.setOpaque(false);
        JLabel caption = heading(label, 13, MUTED);
        caption.setLabelFor(labelTarget);
        field.add(caption, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
        return field;
    }

    private static JPanel pair(JPanel left, JPanel right, double leftWeight)
    {
        JPanel pair = new JPanel(new java.awt.GridBagLayout());
        pair.setOpaque(false);
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.weightx = leftWeight;
        constraints.insets = new java.awt.Insets(0, 0, 0, 8);
        pair.add(left, constraints);
        constraints.weightx = 1 - leftWeight;
        constraints.insets = new java.awt.Insets(0, 0, 0, 0);
        pair.add(right, constraints);
        pair.setMaximumSize(new Dimension(Integer.MAX_VALUE, pair.getPreferredSize().height));
        return pair;
    }

    private static void append(JPanel fields, JComponent control, int gap)
    {
        control.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(control);
        if (gap > 0)
        {
            fields.add(Box.createVerticalStrut(gap));
        }
    }

    private static JLabel heading(String text, int size, Color color)
    {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font(FONT, Font.BOLD, size));
        return label;
    }

    private static JTextField textField(String id)
    {
        JTextField input = new JTextField();
        decorate(id, input, "profileAge".equals(id) ? 70 : 100);
        input.setCaretColor(INK);
        return input;
    }

    private static JComboBox<String> choice(String id, String... items)
    {
        JComboBox<String> input = new JComboBox<>(items);
        input.setUI(new BasicComboBoxUI()
        {
            @Override
            protected JButton createArrowButton()
            {
                return new BasicArrowButton(SwingConstants.SOUTH, FIELD, FIELD, MUTED, FIELD);
            }
        });
        decorate(id, input, 100);
        return input;
    }

    private static void decorate(String id, JComponent input, int width)
    {
        input.setName(id);
        input.setPreferredSize(new Dimension(width, TOUCH_TARGET));
        input.setMinimumSize(new Dimension(40, TOUCH_TARGET));
        input.setBackground(FIELD);
        input.setForeground(INK);
        input.setFont(new Font(FONT, Font.PLAIN, 14));
        Border line = BorderFactory.createLineBorder(LINE);
        input.setBorder(BorderFactory.createCompoundBorder(line,
            BorderFactory.createEmptyBorder(0, 10, 0, 10)));
    }

    private static JButton scrollSpacer()
    {
        JButton spacer = new JButton();
        spacer.setPreferredSize(new Dimension(0, 0));
        spacer.setFocusable(false);
        return spacer;
    }

    private static JButton action(String text, String id, Color fill, Color ink)
    {
        JButton button = new JButton(text)
        {
            @Override
            protected void paintComponent(Graphics graphics)
            {
                Graphics2D shape = (Graphics2D)graphics.create();
                shape.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                shape.setColor(getModel().isArmed() ? fill.darker() : fill);
                shape.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                shape.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setName(id);
        button.setForeground(ink);
        button.setBackground(fill);
        button.setFont(new Font(FONT, Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        int width = button.getFontMetrics(button.getFont()).stringWidth(text) + 24;
        button.setMinimumSize(new Dimension(44, TOUCH_TARGET));
        button.setPreferredSize(new Dimension(width, TOUCH_TARGET));
        button.setMaximumSize(new Dimension(width, TOUCH_TARGET));
        return button;
    }
}
