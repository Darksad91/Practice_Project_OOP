package oop.library;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new LibraryApp().show();
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null,
                        "Không thể tải dữ liệu thư viện: " + exception.getMessage(),
                        "Lỗi khởi động", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
