package library.ui;

import library.exception.LibraryException;
import library.model.Book;
import library.service.LibraryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BooksPanel extends JPanel implements Refreshable {
    private final LibraryService service;
    private final StatusBar status;
    private final Runnable onChange;

    private final JTextField isbn = UiKit.field("e.g. 9780134685991"), title = UiKit.field("Book title"),
            author = UiKit.field("Author name"), category = UiKit.field("General"), copies = UiKit.field("1"),
            searchBox = UiKit.field("Search by title or author...");
    private final JLabel count = UiKit.muted("");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ISBN", "Title", "Author", "Category", "Total", "Available"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public BooksPanel(LibraryService service, StatusBar status, Runnable onChange) {
        this.service = service;
        this.status = status;
        this.onChange = onChange;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiKit.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // left: form card
        JButton add = UiKit.button("Add Book", UiKit.Kind.PRIMARY), update = UiKit.button("Update", UiKit.Kind.SECONDARY),
                delete = UiKit.button("Delete", UiKit.Kind.DANGER), clear = UiKit.button("Clear", UiKit.Kind.SECONDARY);
        JPanel formBody = UiKit.clear(new BorderLayout(0, 18));
        formBody.add(UiKit.form(new String[]{"ISBN", "TITLE", "AUTHOR", "CATEGORY", "COPIES"},
                new JComponent[]{isbn, title, author, category, copies}), BorderLayout.NORTH);
        formBody.add(UiKit.buttonGrid(add, update, delete, clear), BorderLayout.CENTER);
        JPanel wrap = UiKit.clear(new BorderLayout());
        wrap.add(formBody, BorderLayout.NORTH);
        JPanel formCard = UiKit.card("Book details", wrap);
        formCard.setPreferredSize(new Dimension(290, 0));
        add(formCard, BorderLayout.WEST);

        // right: table card with live search
        JPanel toolbar = UiKit.clear(new BorderLayout(10, 0));
        searchBox.setPreferredSize(new Dimension(320, searchBox.getPreferredSize().height));
        toolbar.add(searchBox, BorderLayout.WEST);
        toolbar.add(count, BorderLayout.EAST);
        JPanel tableBody = UiKit.clear(new BorderLayout(0, 10));
        tableBody.add(toolbar, BorderLayout.NORTH);
        tableBody.add(UiKit.scroll(table), BorderLayout.CENTER);
        add(UiKit.card("Library catalogue", tableBody), BorderLayout.CENTER);

        UiKit.styleTable(table, null);
        table.setToolTipText("Click a row to edit or delete that book");
        table.getColumnModel().getColumn(5).setCellRenderer(new AvailableRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });

        add.addActionListener(e -> addBook());
        update.addActionListener(e -> updateBook());
        delete.addActionListener(e -> deleteBook());
        clear.addActionListener(e -> clearForm());
        searchBox.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        refresh();
    }

    /** Reloads the table, applying the search text if there is any. */
    @Override
    public void refresh() {
        String k = searchBox.getText().trim();
        List<Book> list = k.isEmpty() ? service.books().findAll() : service.books().search(k);
        model.setRowCount(0);
        for (Book b : list) {
            model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    b.getTotalCopies(), b.getAvailableCopies()});
        }
        count.setText(list.size() + (list.size() == 1 ? " book" : " books") + (k.isEmpty() ? "" : " found"));
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        isbn.setText(model.getValueAt(r, 0).toString());
        title.setText(model.getValueAt(r, 1).toString());
        author.setText(model.getValueAt(r, 2).toString());
        category.setText(model.getValueAt(r, 3).toString());
        copies.setText(model.getValueAt(r, 4).toString());
        isbn.setEditable(false);
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{isbn, title, author, category, copies}) f.setText("");
        isbn.setEditable(true);
        table.clearSelection();
    }

    /** Returns the copy count, or -1 (after showing a message) if the form is invalid. */
    private int validateForm() {
        if (isbn.getText().isBlank() || title.getText().isBlank() || author.getText().isBlank()) {
            warn("ISBN, title and author are required.");
            return -1;
        }
        try {
            int n = Integer.parseInt(copies.getText().trim());
            if (n < 1) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException ex) {
            warn("Copies must be a whole number of at least 1.");
            return -1;
        }
    }

    private void addBook() {
        int n = validateForm();
        if (n < 0) return;
        String cat = category.getText().isBlank() ? "General" : category.getText().trim();
        try {
            service.books().add(new Book(isbn.getText().trim(), title.getText().trim(), author.getText().trim(), cat, n));
            status.success("Added \"" + title.getText().trim() + "\".");
            clearForm(); refresh(); onChange.run();
        } catch (LibraryException ex) { warn(ex.getMessage()); }
    }

    private void updateBook() {
        int n = validateForm();
        if (n < 0) return;
        try {
            Book old = service.books().findById(isbn.getText().trim())
                    .orElseThrow(() -> new LibraryException("Select an existing book to update."));
            int issued = old.getTotalCopies() - old.getAvailableCopies();
            if (n < issued) throw new LibraryException(issued + " copies are out, so total cannot be below " + issued + ".");
            old.setTitle(title.getText().trim());
            old.setAuthor(author.getText().trim());
            old.setCategory(category.getText().isBlank() ? "General" : category.getText().trim());
            old.setTotalCopies(n);
            old.setAvailableCopies(n - issued);
            service.books().update(old);
            status.success("Updated \"" + old.getTitle() + "\".");
            clearForm(); refresh(); onChange.run();
        } catch (LibraryException ex) { warn(ex.getMessage()); }
    }

    private void deleteBook() {
        if (isbn.getText().isBlank()) { warn("Select a book first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete \"" + title.getText() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            service.deleteBook(isbn.getText().trim());
            status.success("Deleted \"" + title.getText() + "\".");
            clearForm(); refresh(); onChange.run();
        } catch (LibraryException ex) { warn(ex.getMessage()); }
    }

    private void warn(String msg) {
        status.error(msg);
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    /** Green when copies are on the shelf, red when none are left. */
    private static class AvailableRenderer extends DefaultTableCellRenderer {
        private final UiKit.CellRenderer base = new UiKit.CellRenderer(null);
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            JLabel l = (JLabel) base.getTableCellRendererComponent(t, v, sel, foc, row, col);
            int n = (Integer) v;
            l.setText(n == 0 ? "0  (none left)" : String.valueOf(n));
            l.setForeground(n == 0 ? UiKit.DANGER : UiKit.SUCCESS);
            l.setFont(UiKit.BOLD);
            return l;
        }
    }
}
