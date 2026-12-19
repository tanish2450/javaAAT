package library.ui;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Member;
import library.model.Transaction;
import library.service.LibraryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IssueReturnPanel extends JPanel implements Refreshable {
    private final LibraryService service;
    private final StatusBar status;
    private final Runnable onChange;

    private final JComboBox<Book> bookBox = new JComboBox<>();
    private final JComboBox<Member> memberBox = new JComboBox<>();
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All transactions", "Issued", "Overdue", "Returned"});
    private final JLabel count = UiKit.muted("");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Txn ID", "ISBN", "Member", "Issued", "Due", "Returned", "Fine (Rs)", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final List<Transaction> shown = new ArrayList<>();   // rows currently in the table

    public IssueReturnPanel(LibraryService service, StatusBar status, Runnable onChange) {
        this.service = service;
        this.status = status;
        this.onChange = onChange;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiKit.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        bookBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Book b) {
                    setText(b.getTitle() + "  -  " + b.getAvailableCopies() + " of " + b.getTotalCopies() + " available");
                    if (b.getAvailableCopies() == 0 && !s) setForeground(UiKit.DANGER);
                } else setText("Select a book");
                return this;
            }
        });
        memberBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                setText(v instanceof Member m ? m.getId() + "  -  " + m.getName() + "  (" + m.getRole() + ")" : "Select a member");
                return this;
            }
        });

        // top: issue card
        JButton issue = UiKit.button("Issue Book", UiKit.Kind.PRIMARY);
        JPanel row = UiKit.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(0, 0, 4, 12);
        c.gridx = 0; row.add(UiKit.label("BOOK"), c);
        c.gridx = 1; row.add(UiKit.label("MEMBER"), c);
        c.gridy = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(0, 0, 0, 12);
        c.gridx = 0; c.weightx = 0.6; row.add(bookBox, c);
        c.gridx = 1; c.weightx = 0.4; row.add(memberBox, c);
        c.gridx = 2; c.weightx = 0; c.fill = GridBagConstraints.NONE; c.insets = new Insets(0, 0, 0, 0); row.add(issue, c);
        bookBox.setPreferredSize(new Dimension(360, 32));
        memberBox.setPreferredSize(new Dimension(260, 32));
        add(UiKit.card("Issue a book", row), BorderLayout.NORTH);

        // centre: transactions card
        JButton ret = UiKit.button("Return Selected", UiKit.Kind.PRIMARY), export = UiKit.button("Export CSV", UiKit.Kind.SECONDARY);
        JPanel left = UiKit.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filter.setPreferredSize(new Dimension(170, 32));
        left.add(filter);
        left.add(Box.createHorizontalStrut(12));
        left.add(count);
        JPanel right = UiKit.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(export);
        right.add(ret);
        JPanel toolbar = UiKit.clear(new BorderLayout());
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        JLabel legend = UiKit.muted("Rows in red are overdue. Fine is Rs " + (int) LibraryService.FINE_PER_DAY + " per day late.");
        legend.setFont(UiKit.BASE.deriveFont(12f));
        JPanel body = UiKit.clear(new BorderLayout(0, 10));
        body.add(toolbar, BorderLayout.NORTH);
        body.add(UiKit.scroll(table), BorderLayout.CENTER);
        body.add(legend, BorderLayout.SOUTH);
        add(UiKit.card("Transactions", body), BorderLayout.CENTER);

        UiKit.styleTable(table, r -> r < shown.size() && shown.get(r).isOverdue());
        table.getColumnModel().getColumn(7).setCellRenderer(new UiKit.BadgeRenderer(r -> r < shown.size() && shown.get(r).isOverdue()));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        issue.addActionListener(e -> issueBook());
        ret.addActionListener(e -> returnBook());
        export.addActionListener(e -> exportCsv());
        filter.addActionListener(e -> loadTable());
        refresh();
    }

    @Override
    public void refresh() {
        Object b = bookBox.getSelectedItem(), m = memberBox.getSelectedItem();
        bookBox.removeAllItems();
        for (Book book : service.books().findAll()) bookBox.addItem(book);
        memberBox.removeAllItems();
        for (Member member : service.members().findAll()) memberBox.addItem(member);
        reselect(bookBox, b);
        reselect(memberBox, m);
        loadTable();
    }

    /** Keeps the same book/member selected after reloading the lists (matched by ID). */
    private static <T> void reselect(JComboBox<T> box, Object old) {
        box.setSelectedIndex(-1);
        if (old == null) return;
        String id = old instanceof Book b ? b.getId() : ((Member) old).getId();
        for (int i = 0; i < box.getItemCount(); i++) {
            Object o = box.getItemAt(i);
            String oid = o instanceof Book b ? b.getId() : ((Member) o).getId();
            if (oid.equals(id)) { box.setSelectedIndex(i); return; }
        }
    }

    private void loadTable() {
        String f = (String) filter.getSelectedItem();
        model.setRowCount(0);
        shown.clear();
        for (Transaction t : service.transactions().findAll()) {
            boolean keep = switch (f) {
                case "Issued" -> t.getStatus() == Transaction.Status.ISSUED;
                case "Overdue" -> t.isOverdue();
                case "Returned" -> t.getStatus() == Transaction.Status.RETURNED;
                default -> true;
            };
            if (!keep) continue;
            shown.add(t);
            model.addRow(new Object[]{t.getId(), t.getIsbn(), t.getMemberId(), t.getIssueDate(), t.getDueDate(),
                    t.getReturnDate() == null ? "-" : t.getReturnDate(),
                    t.getFine() == 0 ? "-" : String.format("%.2f", t.getFine()),
                    t.isOverdue() ? "OVERDUE" : t.getStatus().name()});
        }
        count.setText(shown.size() + (shown.size() == 1 ? " record" : " records"));
    }

    private void issueBook() {
        Book b = (Book) bookBox.getSelectedItem();
        Member m = (Member) memberBox.getSelectedItem();
        if (b == null || m == null) {
            status.error("Choose both a book and a member.");
            return;
        }
        try {
            Transaction t = service.issueBook(b.getId(), m.getId());
            status.success("Issued \"" + b.getTitle() + "\" to " + m.getName() + ". Due on " + t.getDueDate() + ".");
            refresh(); onChange.run();
        } catch (LibraryException ex) {
            status.error(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot issue", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void returnBook() {
        int r = table.getSelectedRow();
        if (r < 0) { status.error("Select a transaction in the table to return it."); return; }
        try {
            double fine = service.returnBook(model.getValueAt(table.convertRowIndexToModel(r), 0).toString());
            if (fine > 0) status.error("Returned late. Fine to collect: Rs " + fine);
            else status.success("Returned on time. No fine.");
            refresh(); onChange.run();
        } catch (LibraryException ex) {
            status.error(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot return", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Runs the file export on a background thread so the window never freezes. */
    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("transactions.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path file = fc.getSelectedFile().toPath();
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() throws Exception { return service.exportTransactions(file); }
            @Override protected void done() {
                try { status.success("Exported " + get() + " records to " + file); }
                catch (Exception ex) { status.error("Export failed: " + ex.getCause().getMessage()); }
            }
        }.execute();
    }
}
