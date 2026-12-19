package library.ui;

import library.db.MongoConnection;
import library.service.LibraryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {
    private final LibraryService service;
    private final JLabel titles = new JLabel(), available = new JLabel(), members = new JLabel(),
            issued = new JLabel(), overdue = new JLabel();

    public MainFrame(LibraryService service) {
        super("Library Management System");
        this.service = service;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiKit.BG);

        StatusBar status = new StatusBar();
        BooksPanel books = new BooksPanel(service, status, this::updateStats);
        MembersPanel membersPanel = new MembersPanel(service, status, this::updateStats);
        IssueReturnPanel issuePanel = new IssueReturnPanel(service, status, this::updateStats);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiKit.BOLD);
        tabs.setFocusable(false);
        tabs.addTab("   Books   ", books);
        tabs.addTab("   Members   ", membersPanel);
        tabs.addTab("   Issue / Return   ", issuePanel);
        // reload a screen whenever it is opened, so it always shows the latest data
        tabs.addChangeListener(e -> {
            ((Refreshable) tabs.getSelectedComponent()).refresh();
            updateStats();
        });

        JPanel centre = new JPanel(new BorderLayout());
        centre.setBackground(UiKit.BG);
        centre.setBorder(new EmptyBorder(10, 10, 0, 10));
        centre.add(tabs);

        add(header(), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        updateStats();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                MongoConnection.getInstance().close();
                dispose();
                System.exit(0);
            }
        });
    }

    private JPanel header() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UiKit.ACCENT);
        h.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel name = new JLabel("Library Management System");
        name.setFont(UiKit.BASE.deriveFont(Font.BOLD, 21f));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("BMS College of Engineering  \u2022  Department of CSE");
        sub.setForeground(new Color(0xC9DAF0));
        JPanel left = UiKit.clear(new GridLayout(2, 1));
        left.add(name);
        left.add(sub);
        h.add(left, BorderLayout.WEST);

        JPanel stats = UiKit.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        stats.add(chip(titles, "Book titles"));
        stats.add(chip(available, "Copies on shelf"));
        stats.add(chip(members, "Members"));
        stats.add(chip(issued, "Books out"));
        stats.add(chip(overdue, "Overdue"));
        h.add(stats, BorderLayout.EAST);
        return h;
    }

    /** A small rounded box with a big number and a caption. */
    private JPanel chip(JLabel number, String caption) {
        JPanel p = new JPanel(new GridLayout(2, 1)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiKit.ACCENT_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(6, 14, 6, 14));
        number.setFont(UiKit.BASE.deriveFont(Font.BOLD, 19f));
        number.setForeground(Color.WHITE);
        number.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel cap = new JLabel(caption, SwingConstants.CENTER);
        cap.setFont(UiKit.BASE.deriveFont(11.5f));
        cap.setForeground(new Color(0xC9DAF0));
        p.add(number);
        p.add(cap);
        return p;
    }

    /** Re-reads the header numbers from the database. */
    public void updateStats() {
        LibraryService.Stats s = service.stats();
        titles.setText(String.valueOf(s.titles()));
        available.setText(String.valueOf(s.availableCopies()));
        members.setText(String.valueOf(s.members()));
        issued.setText(String.valueOf(s.issued()));
        overdue.setText(String.valueOf(s.overdue()));
        overdue.setForeground(s.overdue() > 0 ? new Color(0xFFB4B4) : Color.WHITE);
    }
}
