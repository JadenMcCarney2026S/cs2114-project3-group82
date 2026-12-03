package spotter;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

final class SpotterChatPresentation extends JScrollPane
{
    private static final Font MESSAGE_FONT = new Font(SpotterSwingTheme.FONT, Font.PLAIN, 14);
    private static final Font SENDER_FONT = MESSAGE_FONT.deriveFont(Font.BOLD, 11f);

    record Row(String sender, String body, boolean own) { }

    private final JPanel stack = new JPanel();
    private List<Row> rows = List.of();
    private String emptyMessage = "Choose a match to start chatting.";
    private int layoutWidth;

    SpotterChatPresentation()
    {
        setBorder(BorderFactory.createEmptyBorder());
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_AS_NEEDED);
        getVerticalScrollBar().setUnitIncrement(16);
        getViewport().setBackground(SpotterSwingTheme.BACKGROUND);
        stack.setOpaque(false);
        stack.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        JPanel surface = new JPanel(new BorderLayout());
        surface.setBackground(SpotterSwingTheme.BACKGROUND);
        surface.add(stack, BorderLayout.NORTH);
        setViewportView(surface);
        getViewport().addComponentListener(new ComponentAdapter()
        {
            @Override
            public void componentResized(ComponentEvent event)
            {
                int width = getViewport().getWidth();
                if (width > 0 && width != layoutWidth)
                {
                    rebuild();
                }
            }
        });
        rebuild();
    }

    void setEmptyMessage(String text)
    {
        emptyMessage = text;
        setRows(List.of());
    }

    void setRows(List<Row> messages)
    {
        rows = List.copyOf(messages);
        rebuild();
        SwingUtilities.invokeLater(() -> getVerticalScrollBar().setValue(
            getVerticalScrollBar().getMaximum()));
    }

    private void rebuild()
    {
        layoutWidth = getViewport().getWidth();
        int availableWidth = layoutWidth > 0 ? layoutWidth : 288;
        int bubbleWidth = Math.min(360, Math.max(48, (availableWidth - 24) * 3 / 4));
        stack.removeAll();
        if (rows.isEmpty())
        {
            JLabel empty = new JLabel(emptyMessage);
            empty.setForeground(SpotterSwingTheme.MUTED);
            empty.setFont(MESSAGE_FONT);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            stack.add(Box.createVerticalStrut(24));
            stack.add(empty);
        }
        for (Row row : rows)
        {
            JPanel line = new JPanel(new FlowLayout(
                row.own() ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
            line.setOpaque(false);
            line.add(bubble(row, bubbleWidth));
            stack.add(line);
            stack.add(Box.createVerticalStrut(8));
        }
        stack.revalidate();
        stack.repaint();
    }

    private static JPanel bubble(Row row, int maxWidth)
    {
        Color fill = row.own() ? SpotterSwingTheme.ACCENT : SpotterSwingTheme.FIELD;
        Color ink = row.own() ? SpotterSwingTheme.BACKGROUND : SpotterSwingTheme.INK;
        JPanel bubble = new JPanel(new BorderLayout(0, 4))
        {
            @Override
            protected void paintComponent(Graphics graphics)
            {
                Graphics2D rounded = (Graphics2D)graphics.create();
                rounded.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                rounded.setColor(fill);
                rounded.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                rounded.dispose();
            }
        };
        bubble.setOpaque(false);
        bubble.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JTextArea body = new JTextArea(row.body());
        body.setOpaque(false);
        body.setForeground(ink);
        body.setCaretColor(ink);
        body.setFont(MESSAGE_FONT);
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.getAccessibleContext().setAccessibleName(row.own() ? "Your message" : row.sender());
        int contentWidth = Math.min(maxWidth - 24, Math.max(32, body.getPreferredSize().width));
        body.setSize(contentWidth, Short.MAX_VALUE);
        body.setPreferredSize(new Dimension(contentWidth, body.getPreferredSize().height));
        bubble.add(body, BorderLayout.CENTER);
        if (!row.own() && !row.sender().isEmpty())
        {
            JLabel author = new JLabel(row.sender());
            author.putClientProperty("html.disable", true);
            author.setForeground(SpotterSwingTheme.MUTED);
            author.setFont(SENDER_FONT);
            author.setPreferredSize(new Dimension(contentWidth, author.getPreferredSize().height));
            bubble.add(author, BorderLayout.NORTH);
        }
        return bubble;
    }
}
