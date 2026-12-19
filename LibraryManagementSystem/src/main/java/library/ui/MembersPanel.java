package library.ui;

import library.exception.LibraryException;
import library.model.Member;
import library.model.MemberType;
import library.service.LibraryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MembersPanel extends JPanel implements Refreshable {
    private final LibraryService service;
    private final StatusBar status;
    private final Runnable onChange;

    private final JTextField id = UiKit.field("e.g. M101"), name = UiKit.field("Full name"),
            email = UiKit.field("name@example.com");
    private final JComboBox<MemberType> type = new JComboBox<>(MemberType.values());
    private final JLabel count = UiKit.muted("");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Member ID", "Name", "Email", "Type", "Max books", "Books out"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public MembersPanel(LibraryService service, StatusBar status, Runnable onChange) {
        this.service = service;
        this.status = status;
        this.onChange = onChange;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiKit.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        type.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                MemberType t = (MemberType) v;
                if (t != null) setText(t.name().charAt(0) + t.name().substring(1).toLowerCase()
                        + "  (up to " + t.getMaxBooks() + " books, " + t.getLoanDays() + " days)");
                return this;
            }
        });

        JButton add = UiKit.button("Add Member", UiKit.Kind.PRIMARY), update = UiKit.button("Update", UiKit.Kind.SECONDARY),
                delete = UiKit.button("Delete", UiKit.Kind.DANGER), clear = UiKit.button("Clear", UiKit.Kind.SECONDARY);
        JPanel formBody = UiKit.clear(new BorderLayout(0, 18));
        formBody.add(UiKit.form(new String[]{"MEMBER ID", "NAME", "EMAIL", "MEMBER TYPE"},
                new JComponent[]{id, name, email, type}), BorderLayout.NORTH);
        formBody.add(UiKit.buttonGrid(add, update, delete, clear), BorderLayout.CENTER);
        JPanel wrap = UiKit.clear(new BorderLayout());
        wrap.add(formBody, BorderLayout.NORTH);
        JLabel tip = UiKit.muted("<html>Students borrow up to 3 books for 14 days. Faculty borrow up to 8 books for 30 days.</html>");
        tip.setFont(UiKit.BASE.deriveFont(12f));
        wrap.add(tip, BorderLayout.SOUTH);
        JPanel formCard = UiKit.card("Member details", wrap);
        formCard.setPreferredSize(new Dimension(290, 0));
        add(formCard, BorderLayout.WEST);

        JPanel toolbar = UiKit.clear(new BorderLayout());
        toolbar.add(count, BorderLayout.EAST);
        JPanel tableBody = UiKit.clear(new BorderLayout(0, 10));
        tableBody.add(toolbar, BorderLayout.NORTH);
        tableBody.add(UiKit.scroll(table), BorderLayout.CENTER);
        add(UiKit.card("Registered members", tableBody), BorderLayout.CENTER);

        UiKit.styleTable(table, null);
        table.getColumnModel().getColumn(3).setCellRenderer(new UiKit.BadgeRenderer(null));
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });
        add.addActionListener(e -> save(true));
        update.addActionListener(e -> save(false));
        delete.addActionListener(e -> deleteMember());
        clear.addActionListener(e -> clearForm());
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        List<Member> all = service.members().findAll();
        for (Member m : all) {
            long out = service.transactions().countActiveByMember(m.getId());
            model.addRow(new Object[]{m.getId(), m.getName(), m.getEmail(), m.getRole(),
                    m.getType().getMaxBooks(), out + " / " + m.getType().getMaxBooks()});
        }
        count.setText(all.size() + (all.size() == 1 ? " member" : " members"));
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        id.setText(model.getValueAt(r, 0).toString());
        name.setText(model.getValueAt(r, 1).toString());
        email.setText(model.getValueAt(r, 2).toString());
        type.setSelectedItem(MemberType.valueOf(model.getValueAt(r, 3).toString()));
        id.setEditable(false);
    }

    private void clearForm() {
        id.setText(""); name.setText(""); email.setText("");
        id.setEditable(true);
        table.clearSelection();
    }

    private void save(boolean isNew) {
        if (id.getText().isBlank() || name.getText().isBlank()) { warn("Member ID and name are required."); return; }
        if (!email.getText().isBlank() && !email.getText().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            warn("Please enter a valid email address."); return;
        }
        Member m = new Member(id.getText().trim(), name.getText().trim(), email.getText().trim(), (MemberType) type.getSelectedItem());
        try {
            if (isNew) service.members().add(m); else service.members().update(m);
            status.success((isNew ? "Added member " : "Updated member ") + m.getName() + ".");
            clearForm(); refresh(); onChange.run();
        } catch (LibraryException ex) { warn(ex.getMessage()); }
    }

    private void deleteMember() {
        if (id.getText().isBlank()) { warn("Select a member first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete member " + name.getText() + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            service.deleteMember(id.getText().trim());
            status.success("Deleted member " + name.getText() + ".");
            clearForm(); refresh(); onChange.run();
        } catch (LibraryException ex) { warn(ex.getMessage()); }
    }

    private void warn(String msg) {
        status.error(msg);
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
