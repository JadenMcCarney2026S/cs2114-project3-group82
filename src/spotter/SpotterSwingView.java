package spotter;

import static spotter.SpotterSwingTheme.*;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Optional desktop presentation; business rules stay in the existing model. */
public class SpotterSwingView extends SpotterView
{
    private static final int MESSAGES_TAB = 1;
    private static final int WORKOUT_TAB = 2;
    private static final int HISTORY_TAB = 3;
    private static final int MATCHES_TAB = 4;
    private static final int PROFILE_TAB = 5;
    private static final int PORTRAIT_WIDTH = 348;
    private static final int PORTRAIT_HEIGHT = 420;
    private record Activity(int recipient, int partner, int tab) { }

    private final Map<Activity, Integer> unread = new HashMap<>();
    private final JTabbedPane sections = new JTabbedPane();
    private final JPanel panel = new JPanel(new BorderLayout(SPACE, SPACE));
    private final CardLayout screenLayout = new CardLayout();
    private final JPanel screens = new JPanel(screenLayout);
    private SpotterProfileForm profileForm;
    private final SwipeCard card = new SwipeCard();
    private final JLabel name = new JLabel("Discover");
    private final JPanel trainingChips = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
    private JButton workoutShortcut;
    private final JTextArea details = new JTextArea();
    private final JLabel avatar = new DiscoveryPhoto();
    private final JLabel status = new JLabel();
    private final JButton pass = button("Pass", "pass");
    private final JButton like = button("Like", "like");
    private final DefaultListModel<UserProfile> matchItems = new DefaultListModel<>();
    private final JList<UserProfile> matches = new JList<>(matchItems);
    private final JLabel conversationTitle = screenTitle("Messages");
    private final JLabel routineTitle = screenTitle("Shared workout");
    private final JTextArea conversation = new JTextArea();
    private final SpotterChatPresentation chatBubbles = new SpotterChatPresentation();
    private final SpotterProfilePresentation profilePage = new SpotterProfilePresentation();
    private final Map<Integer, JButton> navigation = new java.util.LinkedHashMap<>();
    private final JPanel matchGallery = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 8));
    private final JTextArea workout = new JTextArea();
    private final SpotterWorkoutHistoryPanel workoutHistory = new SpotterWorkoutHistoryPanel();
    private final JTextField exerciseName = new JTextField();
    private final JTextField exerciseSets = new JTextField();
    private final JTextField exerciseReps = new JTextField();
    private final JTextField exerciseWeight = new JTextField();
    private final JButton addExercise = button("Add exercise", "addExercise");
    private final JButton completeWorkout = button("Complete workout", "completeWorkout");
    private final JTextField message = new JTextField();
    private final JButton send = button("Send", "send");
    private final JButton workoutFromChat = button("Shared workout", "workoutFromChat");
    private final JComboBox<String> users = new JComboBox<>();
    private final Map<Integer, MainLogic> sessions;
    private final PropertyChangeSupport updates;
    private final PropertyChangeListener updateListener = this::refreshPeer;
    private final PropertyChangeListener messageListener = this::refreshConversation;
    private final ChatManager chat;
    private final SpotterController controller;
    private final boolean nearby;
    private boolean closed;
    private boolean candidateAvailable;
    private UserProfile candidate;
    private int workoutReturnTab = PROFILE_TAB;
    private int historyReturnTab = PROFILE_TAB;
    private Timer tabMotion;
    private Timer saveFeedback;

    public SpotterSwingView()
    {
        this(SpotterApp.createSessions(), 1);
    }

    SpotterSwingView(Map<Integer, MainLogic> sessions, int userId)
    {
        this(sessions, userId, new PropertyChangeSupport(sessions), false);
    }

    private SpotterSwingView(Map<Integer, MainLogic> sessions, int userId,
        PropertyChangeSupport updates, boolean nearby)
    {
        super(System.out);
        this.sessions = sessions;
        this.updates = updates;
        this.nearby = nearby;
        chat = sessions.get(userId).getChatManager();
        controller = new SpotterController(sessions, userId, this, true);
        sessions.values().forEach(session -> addAccount(session.getCurrentUser()));
        users.setSelectedItem(accountLabel(sessions.get(userId).getCurrentUser()));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));
        panel.setPreferredSize(new Dimension(960, 800));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 4, 0, 0));
        JLabel brand = new JLabel("Spotter");
        brand.setFont(new Font(FONT, Font.BOLD, 26));
        brand.setForeground(INK);
        brand.setVerticalAlignment(SwingConstants.CENTER);
        header.add(brand, BorderLayout.WEST);
        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        account.setOpaque(false);
        users.setToolTipText("Switch demo account");
        users.setName("users");
        users.setUI(new javax.swing.plaf.basic.BasicComboBoxUI()
        {
            @Override
            protected JButton createArrowButton()
            {
                return new javax.swing.plaf.basic.BasicArrowButton(
                    SwingConstants.SOUTH, FIELD, FIELD, MUTED, FIELD);
            }
        });
        users.setPreferredSize(new Dimension(104, 44));
        users.setBackground(FIELD);
        users.setForeground(INK);
        users.getAccessibleContext().setAccessibleName("Demo account");
        account.add(users);
        JButton create = button("+ Profile", "create");
        create.setPreferredSize(new Dimension(96, TOUCH_TARGET));
        create.getAccessibleContext().setAccessibleName("Create profile");
        create.addActionListener(event -> showCreateProfile());
        account.add(create);
        header.add(account, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        card.setBorder(new EmptyBorder(0, 0, 0, 0));
        avatar.setForeground(INK);
        avatar.setFont(new Font(FONT, Font.BOLD, 72));
        avatar.setName("avatar");
        avatar.getAccessibleContext().setAccessibleName("Profile photo");
        avatar.setLayout(new BorderLayout());
        JPanel profileInfo = new JPanel(new BorderLayout(0, SPACE));
        profileInfo.setOpaque(false);
        profileInfo.setBorder(new EmptyBorder(16, 20, 20, 20));
        name.setFont(new Font(FONT, Font.BOLD | Font.ITALIC, 33));
        name.setForeground(INK);
        name.putClientProperty("html.disable", true);
        JPanel profileHeading = new JPanel(new BorderLayout(0, 8));
        profileHeading.setOpaque(false);
        profileHeading.add(name, BorderLayout.NORTH);
        trainingChips.setOpaque(false);
        JScrollPane chips = new JScrollPane(trainingChips,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        chips.setBorder(BorderFactory.createEmptyBorder());
        chips.setOpaque(false);
        chips.getViewport().setOpaque(false);
        profileHeading.add(chips, BorderLayout.CENTER);
        profileInfo.add(profileHeading, BorderLayout.NORTH);
        details.setForeground(INK);
        details.setName("details");
        details.setOpaque(false);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setRows(5);
        details.setFont(new Font(FONT, Font.PLAIN, 14));
        JScrollPane intro = new JScrollPane(details);
        intro.setBorder(BorderFactory.createEmptyBorder());
        intro.setOpaque(false);
        intro.getViewport().setOpaque(false);
        profileInfo.add(intro, BorderLayout.CENTER);
        avatar.add(profileInfo, BorderLayout.SOUTH);
        card.add(avatar, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        actions.setOpaque(false);
        pass.setText("");
        pass.setIcon(new LineIcon("cross"));
        pass.getAccessibleContext().setAccessibleName("Pass");
        pass.setToolTipText("Pass");
        like.setText("");
        like.setIcon(new LineIcon("heart"));
        like.getAccessibleContext().setAccessibleName("Like");
        like.setToolTipText("Like");
        pass.setFont(new Font(FONT, Font.BOLD, 32));
        like.setFont(new Font(FONT, Font.BOLD, 31));
        pass.setPreferredSize(new Dimension(56, 56));
        like.setPreferredSize(new Dimension(56, 56));
        actions.add(labeledSwipe(pass, "Pass"));
        actions.add(labeledSwipe(like, "Like"));
        card.add(actions, BorderLayout.SOUTH);
        card.installDrag(avatar);

        matches.setName("matches");
        styleMatches(matches);
        conversation.setName("conversation");
        conversation.setBackground(FIELD);
        conversation.setForeground(INK);
        conversation.setEditable(false);
        conversation.setLineWrap(true);
        conversation.setWrapStyleWord(true);
        conversation.setFont(new Font(FONT, Font.PLAIN, 15));
        conversation.setMargin(new Insets(12, 12, 12, 12));
        JPanel compose = new JPanel(new BorderLayout(8, 0));
        compose.setOpaque(false);
        message.setName("message");
        message.getAccessibleContext().setAccessibleName("Message");
        message.setBackground(FIELD);
        message.setForeground(INK);
        message.setCaretColor(ACCENT);
        message.setDisabledTextColor(MUTED);
        message.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LINE),
            new EmptyBorder(8, 10, 8, 10)));
        compose.add(message, BorderLayout.CENTER);
        compose.add(send, BorderLayout.EAST);
        JPanel messages = new JPanel(new BorderLayout(0, 10));
        messages.setOpaque(false);
        JPanel conversationHeading = new JPanel(new BorderLayout(8, 0));
        conversationHeading.setOpaque(false);
        conversationHeading.add(conversationTitle, BorderLayout.CENTER);
        workoutFromChat.setPreferredSize(new Dimension(140, TOUCH_TARGET));
        workoutFromChat.addActionListener(event -> openScreen(WORKOUT_TAB));
        conversationHeading.add(workoutFromChat, BorderLayout.EAST);
        messages.add(conversationHeading, BorderLayout.NORTH);
        messages.add(chatBubbles, BorderLayout.CENTER);
        messages.add(compose, BorderLayout.SOUTH);

        sections.setName("sections");
        sections.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI()
        {
            @Override
            protected int calculateTabAreaHeight(int placement, int runs, int maxHeight)
            {
                return 0;
            }

            @Override
            protected void paintTabArea(Graphics graphics, int placement, int selected)
            {
                // The bottom navigation renders the screen controls.
            }

            @Override
            protected void paintContentBorder(Graphics graphics, int placement, int index)
            {
                // Each screen draws its own boundary.
            }
        });
        sections.setBackground(BACKGROUND);
        sections.setForeground(INK);
        sections.setFont(new Font(FONT, Font.BOLD, 13));
        JPanel sidebar = matchSidebar(matches);
        JPanel messagesWorkspace = matchWorkspace(messages);
        JPanel workoutWorkspace = matchWorkspace(workoutPanel());
        messagesWorkspace.add(sidebar, BorderLayout.WEST);
        messages.add(conversation, BorderLayout.WEST);
        conversation.setVisible(false);
        sections.addTab("Discovery", card);
        sections.addTab("Messages", messagesWorkspace);
        sections.addTab("Shared workout", workoutWorkspace);
        JPanel historyWorkspace = matchWorkspace(workoutHistoryPanel());
        sections.addTab("Workout history", historyWorkspace);
        JScrollPane matchScroll = new JScrollPane(matchGallery);
        matchScroll.setBorder(BorderFactory.createEmptyBorder());
        matchGallery.setBackground(SURFACE);
        matchGallery.add(screenTitle("No matches yet"));
        sections.addTab("Matches", matchWorkspace(matchScroll));
        JPanel profileWorkspace = new JPanel(new BorderLayout(0, SPACE));
        profileWorkspace.setOpaque(false);
        JPanel workoutLinks = new JPanel(new GridLayout(1, 2, SPACE, 0));
        workoutLinks.setOpaque(false);
        workoutShortcut = screenButton("Shared workout", WORKOUT_TAB);
        workoutLinks.add(workoutShortcut);
        workoutLinks.add(screenButton("Workout history", HISTORY_TAB));
        profileWorkspace.add(profilePage, BorderLayout.CENTER);
        profileWorkspace.add(workoutLinks, BorderLayout.SOUTH);
        sections.addTab("Profile", profileWorkspace);
        profilePage.showProfile(sessions.get(userId).getCurrentUser());
        sections.addChangeListener(event -> {
            if (sections.getSelectedComponent() == historyWorkspace)
            {
                refreshWorkoutHistory();
            }
            else if (sections.getSelectedIndex() == MESSAGES_TAB
                || sections.getSelectedIndex() == WORKOUT_TAB)
            {
                moveSidebar(sidebar, (JPanel)sections.getSelectedComponent());
            }
            markOpenActivityRead();
            refreshNavigation();
        });
        screens.setOpaque(false);
        screens.add(sections, "app");
        panel.add(screens, BorderLayout.CENTER);
        panel.addComponentListener(new java.awt.event.ComponentAdapter()
        {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event)
            {
                int tab = sections.getSelectedIndex();
                if (tab == MESSAGES_TAB || tab == WORKOUT_TAB)
                {
                    moveSidebar(sidebar, (JPanel)sections.getSelectedComponent());
                }
            }
        });
        status.setName("status");
        status.setFont(new Font(FONT, Font.PLAIN, 13));
        status.setBorder(new EmptyBorder(3, 3, 0, 0));
        JPanel footer = new JPanel(new BorderLayout(0, SPACE));
        footer.setOpaque(false);
        footer.add(status, BorderLayout.NORTH);
        JPanel nav = new Surface(new GridLayout(1, 4, 4, 0), SURFACE, CARD_RADIUS);
        nav.setBorder(new EmptyBorder(4, 4, 4, 4));
        navigation.put(0, screenButton("Discover", 0));
        navigation.put(MATCHES_TAB, screenButton("Matches", MATCHES_TAB));
        navigation.put(MESSAGES_TAB, screenButton("Chat", MESSAGES_TAB));
        navigation.put(PROFILE_TAB, screenButton("Profile", PROFILE_TAB));
        String[] icons = {"discover", "heart", "chat", "profile"};
        int iconIndex = 0;
        for (JButton control : navigation.values())
        {
            control.putClientProperty("spotter.navigation", true);
            control.setIcon(new LineIcon(icons[iconIndex++]));
            control.setVerticalTextPosition(SwingConstants.BOTTOM);
            control.setHorizontalTextPosition(SwingConstants.CENTER);
            control.setIconTextGap(2);
            control.setBorder(new EmptyBorder(3, 4, 3, 4));
            nav.add(control);
        }
        footer.add(nav, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        refreshNavigation();

        pass.addActionListener(event -> swipe(SwipeAction.LEFT));
        like.addActionListener(event -> swipe(SwipeAction.RIGHT));
        users.addActionListener(event -> {
            card.stopFeedback();
            matches.clearSelection();
            conversation.setText("");
            clearExerciseFields();
            message.setText("");
            String selectedUser = (String)users.getSelectedItem();
            controller.handleCommand("user " + selectedUser.substring(selectedUser.lastIndexOf(" / ") + 3));
            controller.displayMatches();
            profilePage.showProfile(sessions.get(controller.getCurrentUserId()).getCurrentUser());
            refreshWorkoutHistory();
            updateComposer();
            refreshBadges();
        });
        matches.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting())
            {
                clearExerciseFields();
                UserProfile selected = matches.getSelectedValue();
                if (selected != null)
                {
                    controller.displayConversation(selected.getUserId());
                    controller.displayWorkout(selected.getUserId());
                }
                else
                {
                    workout.setText("Select a mutual match to see your workout.");
                }
                updateComposer();
                markOpenActivityRead();
            }
        });
        send.addActionListener(event -> sendMessage());
        message.addActionListener(event -> sendMessage());
        addExercise.addActionListener(event -> addExercise());
        completeWorkout.addActionListener(event -> completeSelectedWorkout());
        controller.displayNextProfile();
        controller.displayMatches();
        updateComposer();
        status.setVisible(false);
        this.updates.addPropertyChangeListener(updateListener);
        chat.addMessageListener(messageListener);
    }

    private void styleMatches(JList<UserProfile> list)
    {
        list.setBackground(FIELD);
        list.setForeground(INK);
        list.setSelectionBackground(SELECTED);
        list.setSelectionForeground(ACCENT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent(JList<?> list,
                Object value, int index, boolean selected, boolean focus)
            {
                JLabel label = (JLabel)super.getListCellRendererComponent(
                    list, value, index, selected, focus);
                UserProfile profile = (UserProfile)value;
                label.putClientProperty("html.disable", true);
                int tab = sections.getSelectedIndex();
                int count = unread.getOrDefault(
                    new Activity(controller.getCurrentUserId(), profile.getUserId(), tab), 0);
                label.setText(profile.getName());
                label.setHorizontalTextPosition(SwingConstants.LEFT);
                label.setIcon(count > 0 ? new Badge(count)
                    : list.getLayoutOrientation() == JList.HORIZONTAL_WRAP
                        ? SpotterMatchPresentation.portrait(profile, 32, 32) : null);
                label.getAccessibleContext().setAccessibleName(count == 0 ? profile.getName()
                    : profile.getName() + ", " + count + " unread "
                        + (tab == MESSAGES_TAB ? "messages" : "workout updates"));
                label.setFont(new Font(FONT, Font.BOLD, 14));
                boolean compact = list.getLayoutOrientation() == JList.HORIZONTAL_WRAP;
                label.setBorder(compact ? new EmptyBorder(4, 8, 4, 8)
                    : new EmptyBorder(12, 12, 12, 12));
                return label;
            }
        });
    }

    private record LineIcon(String kind) implements Icon
    {
        @Override
        public int getIconWidth()
        {
            return 20;
        }

        @Override
        public int getIconHeight()
        {
            return 20;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y)
        {
            Graphics2D line = (Graphics2D)graphics.create();
            line.translate(x, y);
            line.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            line.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            line.setColor(component.isEnabled() ? component.getForeground() : MUTED);
            var path = new java.awt.geom.Path2D.Double();
            switch (kind)
            {
                case "cross" -> {
                    line.drawLine(5, 5, 15, 15);
                    line.drawLine(15, 5, 5, 15);
                }
                case "heart" -> {
                    path.moveTo(10, 17);
                    path.curveTo(0, 10, 1, 1, 7, 4);
                    path.quadTo(9, 5, 10, 7);
                    path.curveTo(15, -1, 25, 7, 10, 17);
                    line.draw(path);
                }
                case "chat" -> {
                    line.drawRoundRect(3, 3, 14, 11, 5, 5);
                    path.moveTo(7, 14);
                    path.lineTo(5, 18);
                    path.lineTo(11, 14);
                    line.draw(path);
                }
                case "profile" -> {
                    line.drawOval(7, 2, 6, 6);
                    line.drawArc(4, 11, 12, 12, 0, 180);
                }
                default -> {
                    line.drawOval(2, 2, 16, 16);
                    line.drawPolygon(new int[] {7, 9, 14, 12},
                        new int[] {14, 8, 6, 12}, 4);
                }
            }
            line.dispose();
        }
    }

    private record Badge(int count) implements Icon
    {
        @Override
        public int getIconWidth()
        {
            return Math.max(22, 10 + String.valueOf(count).length() * 9);
        }

        @Override
        public int getIconHeight()
        {
            return 22;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y)
        {
            Graphics2D badge = (Graphics2D)graphics.create();
            try
            {
                badge.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                badge.setColor(ACCENT);
                badge.fillRoundRect(x, y, getIconWidth(), getIconHeight(), 22, 22);
                badge.setColor(BACKGROUND);
                badge.setFont(component.getFont().deriveFont(Font.BOLD, 12f));
                FontMetrics metrics = badge.getFontMetrics();
                String text = String.valueOf(count);
                badge.drawString(text, x + (getIconWidth() - metrics.stringWidth(text)) / 2,
                    y + (getIconHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            }
            finally
            {
                badge.dispose();
            }
        }
    }

    private static JPanel matchSidebar(JList<UserProfile> list)
    {
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(180, 0));
        JLabel title = new JLabel("Your matches");
        title.setFont(new Font(FONT, Font.BOLD, 17));
        title.setForeground(INK);
        title.setLabelFor(list);
        sidebar.add(title, BorderLayout.NORTH);
        JScrollPane matches = new JScrollPane(list);
        matches.setBorder(BorderFactory.createLineBorder(LINE));
        sidebar.add(matches, BorderLayout.CENTER);
        return sidebar;
    }

    private static JPanel labeledSwipe(JButton button, String title)
    {
        JPanel action = new JPanel(new BorderLayout(0, 4));
        action.setOpaque(false);
        JLabel caption = new JLabel(title, SwingConstants.CENTER);
        caption.setForeground(MUTED);
        caption.setFont(new Font(FONT, Font.PLAIN, 12));
        action.add(button, BorderLayout.CENTER);
        action.add(caption, BorderLayout.SOUTH);
        return action;
    }

    private static JPanel matchWorkspace(JComponent content)
    {
        JPanel workspace = new Surface(new BorderLayout(16, 8), SURFACE, CARD_RADIUS);
        workspace.setBorder(new EmptyBorder(12, 12, 12, 12));
        workspace.add(content, BorderLayout.CENTER);
        return workspace;
    }

    private JButton screenButton(String label, int tab)
    {
        JButton control = button(label, "openTab" + tab);
        control.setPreferredSize(new Dimension(76, TOUCH_TARGET));
        control.addActionListener(event -> openScreen(tab));
        return control;
    }

    private void openScreen(int tab)
    {
        screenLayout.show(screens, "app");
        int current = sections.getSelectedIndex();
        if (current == tab)
        {
            refreshNavigation();
            return;
        }
        if (tab == WORKOUT_TAB)
        {
            workoutReturnTab = current;
        }
        else if (tab == HISTORY_TAB)
        {
            historyReturnTab = current;
        }
        sections.setSelectedIndex(tab);
    }

    private void refreshNavigation()
    {
        if (tabMotion != null)
        {
            tabMotion.stop();
        }
        int selected = sections.getSelectedIndex();
        boolean profileScreen = (profileForm != null && profileForm.isVisible())
            || selected == WORKOUT_TAB || selected == HISTORY_TAB;
        int activeTab = profileScreen ? PROFILE_TAB : selected;
        navigation.forEach((tab, control) -> {
            boolean active = tab == activeTab;
            control.setForeground(active ? ACCENT : MUTED);
            control.setBackground(active ? SELECTED : SURFACE);
            control.setFont(control.getFont().deriveFont(13f));
        });
        JButton active = navigation.get(activeTab);
        if (active == null)
        {
            return;
        }
        if (Boolean.getBoolean("spotter.reduceMotion") || !active.isShowing())
        {
            active.setFont(active.getFont().deriveFont(15f));
            return;
        }
        long started = System.nanoTime();
        tabMotion = new Timer(16, event -> {
            double progress = Math.min(1, (System.nanoTime() - started) / 180_000_000.0);
            active.setFont(active.getFont().deriveFont((float)(13 + progress * 2)));
            if (progress == 1)
            {
                ((Timer)event.getSource()).stop();
            }
        });
        tabMotion.start();
    }

    private void moveSidebar(JPanel sidebar, JPanel workspace)
    {
        boolean compact = panel.getWidth() > 0 && panel.getWidth() < 640;
        matches.setLayoutOrientation(compact ? JList.HORIZONTAL_WRAP : JList.VERTICAL);
        matches.setVisibleRowCount(compact ? 1 : -1);
        matches.setFixedCellWidth(compact ? 112 : -1);
        matches.setFixedCellHeight(compact ? TOUCH_TARGET : -1);
        JScrollPane scroll = (JScrollPane)SwingUtilities.getAncestorOfClass(
            JScrollPane.class, matches);
        scroll.setVerticalScrollBarPolicy(compact ? ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER
            : ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        sidebar.setPreferredSize(compact ? new Dimension(0, 82) : new Dimension(176, 0));
        workspace.add(sidebar, compact ? BorderLayout.NORTH : BorderLayout.WEST);
        workspace.revalidate();
        workspace.repaint();
    }

    private static JLabel screenTitle(String text)
    {
        JLabel title = new JLabel(text);
        title.setForeground(INK);
        title.setFont(new Font(FONT, Font.BOLD, 23));
        return title;
    }

    private static JScrollPane textSurface(JTextArea content)
    {
        JScrollPane surface = new JScrollPane(content);
        surface.setBorder(BorderFactory.createLineBorder(LINE));
        return surface;
    }

    private static class Surface extends JPanel
    {
        private final Color color;
        private final int radius;

        Surface(LayoutManager layout, Color color, int radius)
        {
            super(layout);
            this.color = color;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics)
        {
            super.paintComponent(graphics);
            Graphics2D fill = (Graphics2D)graphics.create();
            fill.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            fill.setColor(color);
            fill.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            fill.dispose();
        }
    }

    private JPanel workoutHistoryPanel()
    {
        JPanel historyPanel = new JPanel(new BorderLayout(0, 12));
        historyPanel.setOpaque(false);
        historyPanel.add(workoutHeading(screenTitle("Workout history"),
            "workoutHistoryBack", () -> sections.setSelectedIndex(historyReturnTab)),
            BorderLayout.NORTH);
        historyPanel.add(workoutHistory, BorderLayout.CENTER);
        return historyPanel;
    }

    private static JPanel workoutHeading(JLabel title, String backName, Runnable goBack)
    {
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        JButton back = button("← Back", backName);
        back.setPreferredSize(new Dimension(84, TOUCH_TARGET));
        back.addActionListener(event -> goBack.run());
        heading.add(back, BorderLayout.WEST);
        heading.add(title, BorderLayout.CENTER);
        return heading;
    }

    private JPanel workoutPanel()
    {
        workout.setName("workout");
        workout.setBackground(FIELD);
        workout.setForeground(INK);
        workout.setEditable(false);
        workout.setLineWrap(true);
        workout.setWrapStyleWord(true);
        workout.setFont(new Font(FONT, Font.PLAIN, 17));
        workout.setMargin(new Insets(16, 16, 16, 16));
        workout.setText("Select a mutual match to see your workout.");

        JPanel counts = new JPanel(new GridLayout(1, 3, 8, 0));
        counts.setOpaque(false);
        counts.add(exerciseField("Sets", "exerciseSets", exerciseSets));
        counts.add(exerciseField("Reps", "exerciseReps", exerciseReps));
        counts.add(exerciseField("Weight (lb)", "exerciseWeight", exerciseWeight));
        addExercise.setPreferredSize(new Dimension(128, 44));
        JPanel action = new JPanel(new GridLayout(1, 2, 8, 0));
        action.setOpaque(false);
        action.add(addExercise);
        completeWorkout.setPreferredSize(new Dimension(190, 44));
        action.add(completeWorkout);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 8));
        fields.setOpaque(false);
        fields.add(exerciseField("Exercise", "exerciseName", exerciseName));
        fields.add(counts);
        fields.add(action);
        JPanel routine = new JPanel(new BorderLayout(0, 16));
        routine.setOpaque(false);
        routine.add(workoutHeading(routineTitle, "workoutBack",
            () -> sections.setSelectedIndex(workoutReturnTab)), BorderLayout.NORTH);
        routine.add(textSurface(workout), BorderLayout.CENTER);
        routine.add(fields, BorderLayout.SOUTH);
        return routine;
    }

    private static JPanel exerciseField(String text, String name, JTextField field)
    {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setLabelFor(field);
        field.setName(name);
        field.setBackground(FIELD);
        field.setForeground(INK);
        field.setCaretColor(ACCENT);
        field.setDisabledTextColor(MUTED);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LINE),
            new EmptyBorder(8, 10, 8, 10)));
        JPanel group = new JPanel(new BorderLayout(0, 4));
        group.setOpaque(false);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private void addExercise()
    {
        UserProfile selected = matches.getSelectedValue();
        if (selected != null && controller.addWorkoutExercise(selected.getUserId(),
            exerciseName.getText(), exerciseSets.getText(), exerciseReps.getText(),
            exerciseWeight.getText()))
        {
            clearExerciseFields();
            updates.firePropertyChange("workout", controller.getCurrentUserId(),
                selected.getUserId());
            showSaveFeedback("Exercise saved to shared workout");
        }
    }

    /**
     * Records the selected mutual-match routine as a completed session.
     */
    private void completeSelectedWorkout()
    {
        UserProfile selected = matches.getSelectedValue();
        if (selected != null && controller.completeWorkout(selected.getUserId()))
        {
            updates.firePropertyChange("history", controller.getCurrentUserId(),
                selected.getUserId());
            showSaveFeedback("Workout saved to history");
        }
    }

    private void refreshWorkoutHistory()
    {
        workoutHistory.showSessions(controller.workoutHistory(), partnerId -> {
            MainLogic partner = sessions.get(partnerId);
            return partner == null ? "Partner " + partnerId : partner.getCurrentUser().getName();
        });
    }

    private void clearExerciseFields()
    {
        for (JTextField field : List.of(exerciseName, exerciseSets, exerciseReps, exerciseWeight))
        {
            field.setText("");
        }
    }

    private void showCreateProfile()
    {
        if (profileForm == null)
        {
            profileForm = new SpotterProfileForm(nearby, this::nextProfileId, user -> {
                if (!createDemoProfile(user))
                {
                    return false;
                }
                closeProfileForm();
                sections.setSelectedIndex(PROFILE_TAB);
                return true;
            }, this::closeProfileForm);
            screens.add(profileForm, "createProfile");
        }
        screenLayout.show(screens, "createProfile");
        refreshNavigation();
        profileForm.focusName();
    }

    private void closeProfileForm()
    {
        screens.remove(profileForm);
        profileForm = null;
        screenLayout.show(screens, "app");
        refreshNavigation();
    }

    private int nextProfileId()
    {
        int id = 1;
        while (sessions.containsKey(id))
        {
            id++;
        }
        return id;
    }

    public boolean createDemoProfile(UserProfile user)
    {
        if (!controller.addDemoUser(user))
        {
            showError("Profile ID already exists or profile is missing.");
            return false;
        }
        updates.firePropertyChange("profile", null, user);
        users.setSelectedItem(accountLabel(user));
        showInfo("Demo profile created. Data is kept until this app closes.");
        return true;
    }

    private static JButton button(String text, String componentName)
    {
        JButton result = new JButton(text);
        result.setName(componentName);
        result.setUI(new javax.swing.plaf.basic.BasicButtonUI()
        {
            @Override
            public void paint(Graphics graphics, JComponent component)
            {
                Graphics2D fill = (Graphics2D)graphics.create();
                fill.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                int width = component.getWidth();
                int height = component.getHeight();
                fill.setColor(result.isEnabled() ? result.getBackground() : FIELD);
                fill.fillRoundRect(1, 1, width - 2, height - 2, height, height);
                if (result.getModel().isArmed())
                {
                    fill.setColor(new Color(0x33000000, true));
                    fill.fillRoundRect(1, 1, width - 2, height - 2, height, height);
                }
                if (result.isEnabled() && result.getBackground().equals(ACCENT))
                {
                    fill.setColor(new Color(0x44C6FF00, true));
                    fill.drawRoundRect(0, 0, width - 1, height - 1, height, height);
                }
                if (result.hasFocus() || !Boolean.TRUE.equals(
                    result.getClientProperty("spotter.navigation")))
                {
                    fill.setColor(result.hasFocus() ? ACCENT : LINE);
                    fill.drawRoundRect(1, 1, width - 3, height - 3, height, height);
                }
                fill.dispose();
                super.paint(graphics, component);
            }
        });
        result.setContentAreaFilled(false);
        result.setOpaque(false);
        boolean primary = componentName.equals("like") || componentName.equals("send")
            || componentName.equals("addExercise");
        result.setBackground(primary ? ACCENT : FIELD);
        result.setBorder(new EmptyBorder(8, 10, 8, 10));
        result.setFont(new Font(FONT, Font.BOLD, 14));
        result.setForeground(primary ? BACKGROUND : INK);
        result.setPreferredSize(new Dimension(100, 48));
        return result;
    }

    private void swipe(SwipeAction action)
    {
        UserProfile partner = candidate;
        card.play(action);
        boolean matched = controller.handleSwipe(action);
        if (matched && partner != null)
        {
            updates.firePropertyChange("match", controller.getCurrentUserId(), partner.getUserId());
            card.afterSwipe = () -> showMatchOverlay(partner);
        }
        else
        {
            updates.firePropertyChange("swipe", null, null);
        }
    }

    private void showMatchOverlay(UserProfile partner)
    {
        JRootPane root = SwingUtilities.getRootPane(panel);
        if (root == null || partner == null)
        {
            return;
        }
        Component previous = root.getGlassPane();
        Runnable dismiss = () -> {
            root.getGlassPane().setVisible(false);
            root.setGlassPane(previous);
        };
        UserProfile own = sessions.get(controller.getCurrentUserId()).getCurrentUser();
        root.setGlassPane(new SpotterMatchPresentation(own, partner, () -> {
            dismiss.run();
            openConversation(partner);
        }, dismiss));
        root.getGlassPane().setVisible(true);
    }

    private void openConversation(UserProfile partner)
    {
        sections.setSelectedIndex(MESSAGES_TAB);
        matches.setSelectedValue(partner, true);
    }

    private void updateComposer()
    {
        UserProfile partner = matches.getSelectedValue();
        boolean selected = partner != null;
        conversationTitle.setText(selected ? partner.getName() : "Messages");
        routineTitle.setText(selected ? "Routine with " + partner.getName() : "Shared workout");
        message.setEnabled(selected);
        send.setEnabled(selected);
        workoutFromChat.setVisible(selected);
        addExercise.setEnabled(selected);
        completeWorkout.setEnabled(selected);
        for (JTextField field : List.of(exerciseName, exerciseSets, exerciseReps, exerciseWeight))
        {
            field.setEnabled(selected);
        }
        message.setToolTipText(selected ? "Write a message" : "Select a mutual match first");
    }

    private void sendMessage()
    {
        UserProfile selected = matches.getSelectedValue();
        if (selected != null && controller.sendChatMessage(
            selected.getUserId(), message.getText()))
        {
            message.setText("");
        }
    }

    private void markOpenActivityRead()
    {
        UserProfile selected = matches.getSelectedValue();
        if (selected != null)
        {
            unread.remove(new Activity(controller.getCurrentUserId(),
                selected.getUserId(), sections.getSelectedIndex()));
        }
        refreshBadges();
    }

    private void recordActivity(int sender, int recipient, int tab)
    {
        UserProfile selected = matches.getSelectedValue();
        boolean open = recipient == controller.getCurrentUserId()
            && sections.getSelectedIndex() == tab
            && selected != null && selected.getUserId() == sender;
        if (!open)
        {
            unread.merge(new Activity(recipient, sender, tab), 1, Integer::sum);
            refreshBadges();
        }
    }

    private void refreshBadges()
    {
        updateTabCount(MESSAGES_TAB, "Messages");
        updateTabCount(WORKOUT_TAB, "Shared workout");
        matches.repaint();
    }

    private void updateTabCount(int tab, String title)
    {
        int userId = controller.getCurrentUserId();
        int total = unread.entrySet().stream()
            .filter(entry -> entry.getKey().recipient() == userId && entry.getKey().tab() == tab)
            .mapToInt(Map.Entry::getValue).sum();
        sections.setTitleAt(tab, total == 0 ? title : title + " (" + total + ")");
        JButton chatTab = navigation.get(tab);
        if (chatTab != null && tab == MESSAGES_TAB)
        {
            chatTab.setText(total == 0 ? "Chat" : "Chat " + total);
            chatTab.getAccessibleContext().setAccessibleName(sections.getTitleAt(tab));
        }
        if (tab == WORKOUT_TAB && workoutShortcut != null)
        {
            workoutShortcut.setText(sections.getTitleAt(tab));
        }
    }

    private void refreshConversation(PropertyChangeEvent event)
    {
        if (!SwingUtilities.isEventDispatchThread())
        {
            SwingUtilities.invokeLater(() -> refreshConversation(event));
            return;
        }
        if (closed)
        {
            return;
        }
        UserProfile selected = matches.getSelectedValue();
        int userId = controller.getCurrentUserId();
        int sender = (Integer)event.getOldValue();
        int recipient = (Integer)event.getNewValue();
        recordActivity(sender, recipient, MESSAGES_TAB);
        if (selected != null
            && ((userId == sender && selected.getUserId() == recipient)
                || (userId == recipient && selected.getUserId() == sender)))
        {
            controller.displayConversation(selected.getUserId());
        }
    }

    private void refreshPeer(PropertyChangeEvent event)
    {
        if (closed)
        {
            return;
        }
        if ("history".equals(event.getPropertyName()))
        {
            int userId = controller.getCurrentUserId();
            if (event.getOldValue().equals(userId) || event.getNewValue().equals(userId))
            {
                refreshWorkoutHistory();
            }
            return;
        }
        if ("workout".equals(event.getPropertyName()))
        {
            UserProfile selected = matches.getSelectedValue();
            int userId = controller.getCurrentUserId();
            int author = (Integer)event.getOldValue();
            int partner = (Integer)event.getNewValue();
            recordActivity(author, partner, WORKOUT_TAB);
            if (selected != null && ((userId == author && selected.getUserId() == partner)
                || (userId == partner && selected.getUserId() == author)))
            {
                controller.displayWorkout(selected.getUserId());
            }
            return;
        }
        if ("profile".equals(event.getPropertyName()))
        {
            addAccount((UserProfile)event.getNewValue());
        }
        controller.displayNextProfile();
        controller.displayMatches();
        if ("match".equals(event.getPropertyName())
            && controller.getCurrentUserId() == (Integer)event.getNewValue())
        {
            MainLogic partner = sessions.get((Integer)event.getOldValue());
            if (partner != null)
            {
                showMatchOverlay(partner.getCurrentUser());
            }
        }
    }

    private void addAccount(UserProfile user)
    {
        users.addItem(accountLabel(user));
    }

    private static String accountLabel(UserProfile user)
    {
        return user.getName() + " / " + user.getUserId();
    }

    @Override
    public void showProfile(UserProfile profile)
    {
        candidate = profile;
        boolean available = profile != null;
        candidateAvailable = available;
        updateSwipeButtons();
        ImageIcon photo = available ? SpotterProfilePhoto.icon(profile) : null;
        avatar.setIcon(photo == null || photo.getIconWidth() < 1 || photo.getIconHeight() < 1
            ? null : profilePortrait(photo));
        avatar.setText(avatar.getIcon() != null ? "" : available ? profile.getName().substring(0, 1).toUpperCase() : "-");
        trainingChips.removeAll();
        details.getAccessibleContext().setAccessibleDescription(null);
        name.setText(available ? profile.getName() + ", " + profile.getAge() : "ALL CAUGHT UP");
        name.setToolTipText(available ? "Profile: " + name.getText() : null);
        if (!available)
        {
            details.setText("You’ve seen every eligible training partner. Try another demo account.");
            return;
        }
        if (nearby)
        {
            double distance = SpotterApp.demoDistanceKm(
                sessions.get(controller.getCurrentUserId()).getCurrentUser(), profile);
            if (Double.isFinite(distance))
            {
                addTrainingChip(distanceLabel(distance));
            }
        }
        var interests = new java.util.StringJoiner(", ");
        profile.getWorkoutExperience().forEach((activity, level) -> {
            interests.add(activity + " (" + level + ")");
            addTrainingChip(activity);
        });
        trainingChips.revalidate();
        trainingChips.repaint();
        StringBuilder bio = new StringBuilder();
        appendProfileDetail(bio, "", profile.getBio());
        details.getAccessibleContext().setAccessibleDescription("Training: " + interests);
        appendProfileDetail(bio, "Goal", profile.getGoal());
        appendProfileDetail(bio, "Gym", profile.getGym());
        appendProfileDetail(bio, "Preferred time", profile.getPreferredTime());
        details.setText(bio.toString());
        details.setCaretPosition(0);
    }

    private void updateSwipeButtons()
    {
        boolean ready = !closed && candidateAvailable && card.action == null;
        pass.setEnabled(ready);
        like.setEnabled(ready);
    }

    private static String distanceLabel(double kilometers)
    {
        return String.format(java.util.Locale.ROOT, "%.2f mi", kilometers / 1.609344);
    }

    private void addTrainingChip(String text)
    {
        JPanel pill = new Surface(new BorderLayout(), FIELD, 24);
        pill.setBorder(new EmptyBorder(4, 12, 4, 12));
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", true);
        label.setForeground(INK);
        pill.add(label);
        card.installDrag(pill);
        trainingChips.add(pill);
    }

    private static void appendProfileDetail(StringBuilder bio, String label, String value)
    {
        if (!value.isBlank())
        {
            if (bio.length() > 0)
            {
                bio.append("\n");
            }
            if (!label.isEmpty())
            {
                bio.append(label).append(" · ");
            }
            bio.append(value);
        }
    }

    private static ImageIcon profilePortrait(ImageIcon source)
    {
        double scale = Math.max((double)PORTRAIT_WIDTH / source.getIconWidth(),
            (double)PORTRAIT_HEIGHT / source.getIconHeight());
        int width = (int)Math.ceil(source.getIconWidth() * scale);
        int height = (int)Math.ceil(source.getIconHeight() * scale);
        var portrait = new java.awt.image.BufferedImage(PORTRAIT_WIDTH, PORTRAIT_HEIGHT,
            java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = portrait.createGraphics();
        try
        {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, PORTRAIT_WIDTH,
                PORTRAIT_HEIGHT, 24, 24));
            graphics.setClip(new java.awt.geom.RoundRectangle2D.Double(
                0, 0, PORTRAIT_WIDTH, PORTRAIT_HEIGHT, 32, 32));
            graphics.drawImage(source.getImage(), (PORTRAIT_WIDTH - width) / 2,
                (int)((PORTRAIT_HEIGHT - height) * 0.30), width, height, null);
        }
        finally
        {
            graphics.dispose();
        }
        return new ImageIcon(portrait);
    }

    @Override
    public void showMatches(List<UserProfile> profiles)
    {
        UserProfile selected = matches.getSelectedValue();
        if (profiles.equals(java.util.Collections.list(matchItems.elements())))
        {
            if (selected == null)
            {
                showChatPrompt(profiles);
            }
            return;
        }
        matchItems.clear();
        matchGallery.removeAll();
        for (UserProfile profile : profiles)
        {
            matchItems.addElement(profile);
            JButton contact = button(profile.getName(), "openMatch");
            contact.setPreferredSize(new Dimension(122, 106));
            contact.setIcon(SpotterMatchPresentation.portrait(profile, 48, 48));
            contact.setVerticalTextPosition(SwingConstants.BOTTOM);
            contact.setHorizontalTextPosition(SwingConstants.CENTER);
            contact.addActionListener(event -> openConversation(profile));
            matchGallery.add(contact);
        }
        if (profiles.isEmpty())
        {
            JLabel empty = screenTitle("No matches yet");
            matchGallery.add(empty);
        }
        matchGallery.revalidate();
        matchGallery.repaint();
        if (selected != null && profiles.contains(selected))
        {
            matches.setSelectedValue(selected, true);
            return;
        }
        showChatPrompt(profiles);
    }

    private void showChatPrompt(List<UserProfile> profiles)
    {
        String prompt = profiles.isEmpty()
            ? "No matches yet. A match needs two likes." : "Select a match to chat.";
        conversation.setText(prompt);
        chatBubbles.setEmptyMessage(prompt);
        updateComposer();
    }

    @Override
    public void showChat(List<String> messages)
    {
        List<String> display = messages.stream().map(this::withSenderName).toList();
        conversation.setText(messages.isEmpty() ? "Say hello to your gym partner."
            : String.join("\n\n", display));
        if (messages.isEmpty())
        {
            chatBubbles.setEmptyMessage(conversation.getText());
        }
        else
        {
            int activeUser = controller.getCurrentUserId();
            List<SpotterChatPresentation.Row> rows = new java.util.ArrayList<>();
            for (int index = 0; index < messages.size(); index++)
            {
                String original = messages.get(index);
                int split = original.indexOf(": ");
                String rendered = display.get(index);
                int renderedSplit = rendered.indexOf(": ");
                rows.add(new SpotterChatPresentation.Row(
                    renderedSplit < 0 ? "" : rendered.substring(0, renderedSplit),
                    split < 0 ? rendered : original.substring(split + 2),
                    split >= 0 && original.substring(0, split).equals(String.valueOf(activeUser))));
            }
            chatBubbles.setRows(rows);
        }
    }

    private String withSenderName(String message)
    {
        int separator = message.indexOf(": ");
        if (separator <= 0)
        {
            return message;
        }
        try
        {
            int senderId = Integer.parseInt(message.substring(0, separator));
            MainLogic sender = sessions.get(senderId);
            String senderName = sender == null ? "Unknown sender" : sender.getCurrentUser().getName();
            return senderName + message.substring(separator);
        }
        catch (NumberFormatException alreadyLabeled)
        {
            return message;
        }
    }

    @Override
    public void showSharedWorkout(List<Workout.Exercise> exercises)
    {
        workout.setText(formatWorkout(exercises));
    }

    private void showSaveFeedback(String text)
    {
        showInfo("✓ " + text);
        status.setOpaque(true);
        status.setForeground(ACCENT);
        status.setBorder(new EmptyBorder(8, 12, 8, 12));
        boolean quietMotion = Boolean.getBoolean("spotter.reduceMotion");
        status.setBackground(quietMotion ? SELECTED : BACKGROUND);
        long started = System.nanoTime();
        saveFeedback = new Timer(quietMotion ? 2200 : 16, event -> {
            long elapsed = (System.nanoTime() - started) / 1_000_000;
            if (quietMotion || elapsed >= 2200)
            {
                showInfo("");
            }
            else
            {
                float intensity = Math.min(1f, Math.min(elapsed / 180f, (2200 - elapsed) / 240f));
                status.setBackground(new Color(
                    Math.round(BACKGROUND.getRed() + (SELECTED.getRed() - BACKGROUND.getRed()) * intensity),
                    Math.round(BACKGROUND.getGreen() + (SELECTED.getGreen() - BACKGROUND.getGreen()) * intensity),
                    Math.round(BACKGROUND.getBlue() + (SELECTED.getBlue() - BACKGROUND.getBlue()) * intensity)));
            }
        });
        saveFeedback.start();
    }

    private void clearSaveFeedback()
    {
        if (saveFeedback != null)
        {
            saveFeedback.stop();
            saveFeedback = null;
            status.setOpaque(false);
            status.setBorder(new EmptyBorder(3, 3, 0, 0));
        }
    }

    @Override
    public void showInfo(String text)
    {
        clearSaveFeedback();
        status.setForeground(INK);
        status.setText(text);
        status.setVisible(!text.isBlank());
    }

    @Override
    public void showError(String text)
    {
        clearSaveFeedback();
        status.setForeground(ACCENT);
        status.setText(text);
        status.setVisible(true);
    }

    public JPanel getPanel()
    {
        return panel;
    }

    SpotterSwingView openPeerView(int userId)
    {
        return new SpotterSwingView(sessions, userId, updates, nearby);
    }

    void close()
    {
        closed = true;
        card.stopFeedback();
        clearSaveFeedback();
        if (tabMotion != null)
        {
            tabMotion.stop();
        }
        updates.removePropertyChangeListener(updateListener);
        chat.removeMessageListener(messageListener);
    }

    private static final class DiscoveryPhoto extends JLabel
    {
        DiscoveryPhoto()
        {
            super("S", SwingConstants.CENTER);
        }

        @Override
        protected void paintComponent(Graphics graphics)
        {
            Graphics2D image = (Graphics2D)graphics.create();
            try
            {
                int width = getWidth();
                int height = getHeight();
                image.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                image.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                image.clip(new java.awt.geom.RoundRectangle2D.Double(
                    0, 0, width, height, 24, 24));
                image.setColor(SURFACE);
                image.fillRect(0, 0, width, height);
                if (getIcon() instanceof ImageIcon portrait)
                {
                    double scale = Math.max((double)width / portrait.getIconWidth(),
                        (double)height / portrait.getIconHeight());
                    int scaledWidth = (int)Math.ceil(portrait.getIconWidth() * scale);
                    int scaledHeight = (int)Math.ceil(portrait.getIconHeight() * scale);
                    image.drawImage(portrait.getImage(), (width - scaledWidth) / 2,
                        (int)((height - scaledHeight) * 0.25), scaledWidth, scaledHeight, null);
                }
                else
                {
                    image.setFont(getFont());
                    image.setColor(MUTED);
                    image.drawString(getText(),
                        (width - image.getFontMetrics().stringWidth(getText())) / 2, height / 3);
                }
                image.setPaint(new GradientPaint(0, height * 0.40f,
                    new Color(0x00121316, true), 0, height, BACKGROUND));
                image.fillRect(0, 0, width, height);
            }
            finally
            {
                image.dispose();
            }
        }
    }

    private final class SwipeCard extends Surface
    {
        private static final long SWIPE_NANOS = 600_000_000L;
        private static final long STATIC_FEEDBACK_NANOS = 300_000_000L;
        private final boolean reducedMotion = Boolean.getBoolean("spotter.reduceMotion");
        private final Timer feedback = new Timer(16, event -> advanceFeedback());
        private long started;
        private double progress;
        private SwipeAction action;
        private int dragStart;
        private int dragOffset;
        private int releaseOffset;
        private java.awt.image.BufferedImage outgoing;
        private Runnable afterSwipe;

        SwipeCard()
        {
            super(new BorderLayout(12, 12), SURFACE, 26);
            setName("discoveryCard");
        }

        void installDrag(JComponent hitArea)
        {
            MouseAdapter gesture = new MouseAdapter()
            {
                @Override
                public void mousePressed(MouseEvent event)
                {
                    if (action == null)
                    {
                        feedback.stop();
                        dragOffset = 0;
                        dragStart = swipeX(event);
                    }
                }

                @Override
                public void mouseDragged(MouseEvent event)
                {
                    if (like.isEnabled())
                    {
                        dragOffset = swipeX(event) - dragStart;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent event)
                {
                    if (!like.isEnabled())
                    {
                        return;
                    }
                    if (Math.abs(dragOffset) >= 72)
                    {
                        swipe(dragOffset > 0 ? SwipeAction.RIGHT : SwipeAction.LEFT);
                    }
                    else if (!reducedMotion && dragOffset != 0)
                    {
                        releaseOffset = dragOffset;
                        started = System.nanoTime();
                        feedback.restart();
                    }
                    else
                    {
                        dragOffset = 0;
                        repaint();
                    }
                }
            };
            attachGesture(hitArea, gesture);
        }

        private int swipeX(MouseEvent event)
        {
            return SwingUtilities.convertPoint(event.getComponent(), event.getPoint(), this).x;
        }

        private void attachGesture(Component component, MouseAdapter gesture)
        {
            component.addMouseListener(gesture);
            component.addMouseMotionListener(gesture);
            if (component instanceof Container container)
            {
                for (Component child : container.getComponents())
                {
                    attachGesture(child, gesture);
                }
            }
        }

        void play(SwipeAction swipe)
        {
            action = swipe;
            releaseOffset = dragOffset;
            dragOffset = 0;
            if (avatar.getWidth() > 0 && avatar.getHeight() > 0)
            {
                outgoing = new java.awt.image.BufferedImage(avatar.getWidth(), avatar.getHeight(),
                    java.awt.image.BufferedImage.TYPE_INT_ARGB);
                Graphics2D capture = outgoing.createGraphics();
                try
                {
                    avatar.printAll(capture);
                }
                finally
                {
                    capture.dispose();
                }
            }
            started = System.nanoTime();
            progress = 0;
            feedback.restart();
            updateSwipeButtons();
            repaint();
        }

        void stopFeedback()
        {
            feedback.stop();
            action = null;
            outgoing = null;
            dragOffset = 0;
            afterSwipe = null;
            updateSwipeButtons();
            repaint();
        }

        private void advanceFeedback()
        {
            double elapsed = System.nanoTime() - started;
            long duration = reducedMotion ? STATIC_FEEDBACK_NANOS : SWIPE_NANOS;
            if (action == null)
            {
                duration = 160_000_000L;
            }
            progress = Math.min(1, elapsed / duration);
            if (progress >= 1)
            {
                Runnable finished = afterSwipe;
                stopFeedback();
                if (finished != null)
                {
                    finished.run();
                }
                return;
            }
            if (action == null)
            {
                dragOffset = (int)Math.round(releaseOffset * Math.pow(1 - progress, 3));
            }
            repaint();
        }

        @Override
        protected void paintChildren(Graphics graphics)
        {
            super.paintChildren(graphics);
            if (action == null && dragOffset == 0)
            {
                return;
            }

            Rectangle photoArea = avatar.getBounds();
            Graphics2D motion = (Graphics2D)graphics.create();
            try
            {
                motion.clip(photoArea);
                motion.translate(photoArea.x, photoArea.y);
                int width = photoArea.width;
                int height = photoArea.height;
                if (action == null)
                {
                    motion.setColor(SURFACE);
                    motion.fillRect(0, 0, width, height);
                    movePortrait(motion, dragOffset * .35, width, height);
                    avatar.paint(motion);
                    if (Math.abs(dragOffset) >= 24)
                    {
                        paintStamp(motion, dragOffset > 0);
                    }
                    return;
                }

                int direction = action == SwipeAction.RIGHT ? 1 : -1;
                double eased = progress * progress * (3 - 2 * progress);
                if (reducedMotion)
                {
                    if (outgoing != null)
                    {
                        motion.drawImage(outgoing, 0, 0, width, height, null);
                    }
                }
                else
                {
                    Graphics2D incoming = (Graphics2D)motion.create();
                    try
                    {
                        float shade = (float)(.38 * (1 - eased));
                        incoming.setColor(new Color(0f, 0f, 0f, shade));
                        incoming.fillRect(0, 0, width, height);
                    }
                    finally
                    {
                        incoming.dispose();
                    }
                    double start = releaseOffset * .35;
                    movePortrait(motion, start + (direction * width * 1.12 - start) * eased,
                        width, height);
                    if (outgoing != null)
                    {
                        motion.drawImage(outgoing, 0, 0, width, height, null);
                    }
                }
                paintStamp(motion, direction > 0);
            }
            finally
            {
                motion.dispose();
            }
        }

        private void movePortrait(Graphics2D graphics, double shift, int width, int height)
        {
            if (!reducedMotion)
            {
                graphics.translate(shift, 0);
                double tilt = Math.max(-.19, Math.min(.19, shift / 650));
                graphics.rotate(tilt, width / 2.0, height * .8);
            }
        }

        private void paintStamp(Graphics2D graphics, boolean liked)
        {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setFont(new Font(FONT, Font.BOLD | Font.ITALIC, 30));
            String label = liked ? "LIKE" : "NOPE";
            int width = graphics.getFontMetrics().stringWidth(label) + 24;
            graphics.setColor(new Color(0xDF121316, true));
            graphics.fillRoundRect(20, 20, width, 46, 12, 12);
            graphics.setColor(liked ? ACCENT : INK);
            graphics.drawRoundRect(20, 20, width, 46, 12, 12);
            graphics.drawString(label, 32, 53);
        }
    }

    private void showWindow(int side, String title)
    {
        UserProfile user = sessions.get(controller.getCurrentUserId()).getCurrentUser();
        JFrame window = new JFrame(title + " · " + user.getName());
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent event)
            {
                close();
            }
        });
        window.setContentPane(panel);
        window.pack();
        window.setMinimumSize(new Dimension(390, 648));
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getMaximumWindowBounds();
        int width = Math.min(510, usable.width);
        int height = Math.min(870, usable.height);
        window.setSize(width, height);
        int center = usable.x + (usable.width - width) / 2;
        int offset = usable.width >= width * 2 + 24 ? (width + 24) / 2
            : Math.min(24, (usable.width - width) / 2);
        window.setLocation(center + side * offset, usable.y + (usable.height - height) / 2);
        window.setVisible(true);
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> {
            boolean presentation = args.length == 1 && args[0].equals("--demo-ready");
            boolean nearby = presentation || (args.length == 1 && args[0].equals("--nearby"));
            Map<Integer, MainLogic> sessions = presentation ? SpotterApp.createPresentationSessions()
                : SpotterApp.createDesktopSessions(nearby);
            SpotterSwingView view = new SpotterSwingView(sessions, 1,
                new PropertyChangeSupport(sessions), nearby);
            String title = nearby ? "Spotter - Gyms within "
                + distanceLabel(SpotterApp.NEARBY_RADIUS_KM)
                + " (demo distances)" : "Spotter - Gym partners";
            SpotterSwingView peer = view.openPeerView(2);
            if (presentation)
            {
                peer.openConversation(sessions.get(1).getCurrentUser());
            }
            view.showWindow(-1, title);
            peer.showWindow(1, title);
        });                          
    }
}
