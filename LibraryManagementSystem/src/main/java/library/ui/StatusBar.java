package library.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/** One-line message strip at the bottom of the window. */
public class StatusBar extends JPanel {
    private final JLabel text = new JLabel("Ready.");

    public StatusBar() {
        super(new BorderLayout());
        setBackground(UiKit.CARD);
        setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, UiKit.BORDER), new EmptyBorder(7, 16, 7, 16)));
        text.setForeground(UiKit.MUTED);
        add(text, BorderLayout.WEST);
        JLabel db = UiKit.muted("Connected to MongoDB  \u2022  localhost:27017 / library_db");
        db.setFont(UiKit.BASE.deriveFont(12f));
        add(db, BorderLayout.EAST);
    }

    public void success(String msg) { show(msg, UiKit.SUCCESS); }
    public void info(String msg)    { show(msg, UiKit.MUTED); }
    public void error(String msg)   { show(msg, UiKit.DANGER); }

    private void show(String msg, Color c) {
        text.setText(msg);
        text.setForeground(c);
    }
}
