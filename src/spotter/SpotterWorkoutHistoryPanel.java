package spotter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

import static spotter.SpotterSwingTheme.*;

final class SpotterWorkoutHistoryPanel extends JPanel
{
    private static final DateTimeFormatter DATE_TIME =
        DateTimeFormatter.ofPattern("MMM d, uuuu · h:mm a", Locale.ENGLISH);

    private final JPanel cards = new CardColumn();
    private final JScrollPane scroll = new JScrollPane(cards,
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    SpotterWorkoutHistoryPanel()
    {
        super(new BorderLayout());
        setName("workoutHistory");
        setOpaque(false);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        cards.setBackground(SURFACE);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
        showSessions(List.of(), id -> "");
    }

    void showSessions(List<WorkoutSession> history, IntFunction<String> partnerName)
    {
        cards.removeAll();
        if (history.isEmpty())
        {
            JPanel empty = card();
            empty.add(label("historyEmpty", "No completed workouts yet.", INK, 16, true));
            empty.add(Box.createVerticalStrut(4));
            empty.add(label(null, "Complete a shared workout to see it here.", MUTED, 13, false));
            cards.add(empty);
        }
        else
        {
            history.stream()
                .sorted(Comparator.comparing(WorkoutSession::getCompletedAt).reversed())
                .forEach(session -> {
                    cards.add(sessionCard(session, partnerName.apply(session.getPartnerId())));
                    cards.add(Box.createVerticalStrut(12));
                });
        }
        cards.add(Box.createVerticalGlue());
        scroll.getViewport().setViewPosition(new Point());
        cards.revalidate();
        cards.repaint();
    }

    private static JPanel sessionCard(WorkoutSession session, String partner)
    {
        JPanel card = card();
        card.setName("historySession");
        card.add(label("historyDate", DATE_TIME.format(session.getCompletedAt()), MUTED, 13, false));
        card.add(Box.createVerticalStrut(4));
        card.add(label("historyPartner", "With " + partner, INK, 17, true));
        int count = session.getExercises().size();
        card.add(label("historyExerciseCount", count + (count == 1 ? " exercise" : " exercises"),
            ACCENT, 13, true));
        for (Workout.Exercise exercise : session.getExercises())
        {
            card.add(Box.createVerticalStrut(12));
            card.add(label("historyExerciseName", exercise.name(), INK, 15, true));
            String weight = BigDecimal.valueOf(exercise.weight()).stripTrailingZeros().toPlainString();
            String details = exercise.sets() + " sets  ·  " + exercise.reps()
                + " reps  ·  " + weight + " lb";
            card.add(label("historyExerciseDetails", details, MUTED, 13, false));
        }
        return card;
    }

    private static JPanel card()
    {
        JPanel card = new JPanel()
        {
            @Override
            public Dimension getMaximumSize()
            {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBackground(FIELD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return card;
    }

    private static JLabel label(String name, String text, Color color, int size, boolean bold)
    {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", true);
        label.setName(name);
        label.setFont(new Font(FONT, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setMinimumSize(new Dimension(0, label.getPreferredSize().height));
        return label;
    }

    private static final class CardColumn extends JPanel implements Scrollable
    {
        @Override
        public Dimension getPreferredScrollableViewportSize()
        {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction)
        {
            return SPACE * 2;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction)
        {
            return Math.max(SPACE * 2, visible.height - SPACE * 2);
        }

        @Override
        public boolean getScrollableTracksViewportWidth()
        {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight()
        {
            return false;
        }
    }
}
