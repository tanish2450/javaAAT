package library;

import library.db.MongoConnection;
import library.exception.LibraryException;
import library.service.LibraryService;
import library.ui.MainFrame;
import library.ui.UiKit;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UiKit.install();
        try {
            MongoConnection.getInstance().checkConnection();
        } catch (LibraryException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new MainFrame(new LibraryService()).setVisible(true));
    }
}
