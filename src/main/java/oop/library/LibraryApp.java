package oop.library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;

public final class LibraryApp {
    private final FileLibraryStore store = new FileLibraryStore(Path.of("data"));
    private final ThuVien thuVien;
    private final JFrame frame = new JFrame("Quản lý thư viện");
    private final DefaultTableModel taiLieuModel = tableModel(
            "Mã tài liệu", "Loại", "Tên", "Năm", "Thông tin", "Trạng thái", "Hạn trả");
    private final DefaultTableModel docGiaModel = tableModel("Mã độc giả", "Họ tên");
    private final JComboBox<String> boLoc = new JComboBox<>(
            new String[]{"Tất cả", "Sách", "Tạp chí"});
    private final JComboBox<String> loaiTaiLieu = new JComboBox<>(new String[]{"Sách", "Tạp chí"});
    private final JLabel nhanChiTiet = new JLabel("Tác giả:");
    private final JTextField maTaiLieu = new JTextField(10);
    private final JTextField tenTaiLieu = new JTextField(16);
    private final JTextField namXuatBan = new JTextField(6);
    private final JTextField chiTietTaiLieu = new JTextField(12);
    private final JTextField maDocGia = new JTextField(10);
    private final JTextField tenDocGia = new JTextField(16);
    private final JComboBox<TaiLieu> chonTaiLieu = new JComboBox<>();
    private final JComboBox<DocGia> chonDocGia = new JComboBox<>();
    private final JTextField soNgayGiaHan = new JTextField("7", 5);
    private final JTextField soSachMoPhong = new JTextField("7", 5);
    private final JTextField soDocGiaMoPhong = new JTextField("10", 5);
    private final JTextArea ketQuaMoPhong = new JTextArea(14, 70);

    public LibraryApp() throws IOException {
        thuVien = store.load();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 680);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(taoGiaoDien());
        loaiTaiLieu.addActionListener(event -> capNhatNhanChiTiet());
        capNhatGiaoDien();
    }

    public void show() {
        frame.setVisible(true);
    }

    private JPanel taoGiaoDien() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tài liệu", taoTabTaiLieu());
        tabs.addTab("Độc giả", taoTabDocGia());
        tabs.addTab("Mượn / Trả / Gia hạn", taoTabMuonTra());
        tabs.addTab("Đa luồng", taoTabDaLuong());
        JPanel root = new JPanel(new BorderLayout());
        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel taoTabTaiLieu() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Thêm tài liệu"));
        form.add(new JLabel("Loại:"));
        form.add(loaiTaiLieu);
        form.add(new JLabel("Mã:"));
        form.add(maTaiLieu);
        form.add(new JLabel("Tên:"));
        form.add(tenTaiLieu);
        form.add(new JLabel("Năm:"));
        form.add(namXuatBan);
        form.add(nhanChiTiet);
        form.add(chiTietTaiLieu);
        JButton them = new JButton("Thêm tài liệu");
        them.addActionListener(event -> themTaiLieu());
        form.add(them);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Lọc loại:"));
        filter.add(boLoc);
        boLoc.addActionListener(event -> capNhatBangTaiLieu());

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(filter, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(taiLieuModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel taoTabDocGia() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Thêm độc giả"));
        form.add(new JLabel("Mã độc giả:"));
        form.add(maDocGia);
        form.add(new JLabel("Họ tên:"));
        form.add(tenDocGia);
        JButton them = new JButton("Thêm độc giả");
        them.addActionListener(event -> themDocGia());
        form.add(them);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(docGiaModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel taoTabMuonTra() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        form.add(new JLabel("Tài liệu:"));
        form.add(chonTaiLieu);
        form.add(new JLabel("Độc giả:"));
        form.add(chonDocGia);
        form.add(new JLabel("Số ngày gia hạn:"));
        form.add(soNgayGiaHan);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton muon = new JButton("Mượn");
        muon.addActionListener(event -> xuLyMuon());
        JButton tra = new JButton("Trả");
        tra.addActionListener(event -> xuLyTra());
        JButton giaHan = new JButton("Gia hạn");
        giaHan.addActionListener(event -> xuLyGiaHan());
        buttons.add(muon);
        buttons.add(tra);
        buttons.add(giaHan);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        return panel;
    }

    private JPanel taoTabDaLuong() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Số sách:"));
        controls.add(soSachMoPhong);
        controls.add(new JLabel("Số độc giả:"));
        controls.add(soDocGiaMoPhong);
        JButton chay = new JButton("Mô phỏng yêu cầu đồng thời");
        chay.addActionListener(event -> chayMoPhong());
        controls.add(chay);
        JButton taiLichSu = new JButton("Đọc lịch sử");
        taiLichSu.addActionListener(event -> taiLichSuMoPhong());
        controls.add(taiLichSu);

        ketQuaMoPhong.setEditable(false);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(ketQuaMoPhong), BorderLayout.CENTER);
        return panel;
    }

    private void themTaiLieu() {
        try {
            String id = maTaiLieu.getText();
            String title = tenTaiLieu.getText();
            int year = Integer.parseInt(namXuatBan.getText().trim());
            TaiLieu taiLieu;
            if ("Sách".equals(loaiTaiLieu.getSelectedItem())) {
                taiLieu = new Sach(id, title, year, chiTietTaiLieu.getText());
            } else {
                taiLieu = new TapChi(id, title, year,
                        Integer.parseInt(chiTietTaiLieu.getText().trim()));
            }
            thuVien.themTaiLieu(taiLieu);
            luuDuLieu();
            maTaiLieu.setText("");
            tenTaiLieu.setText("");
            namXuatBan.setText("");
            chiTietTaiLieu.setText("");
            capNhatGiaoDien();
        } catch (NumberFormatException exception) {
            thongBaoLoi("Năm xuất bản và số phát hành phải là số nguyên.");
        } catch (IllegalArgumentException exception) {
            thongBaoLoi(exception.getMessage());
        } catch (IOException exception) {
            thongBaoLoi("Không thể lưu dữ liệu: " + exception.getMessage());
        }
    }

    private void themDocGia() {
        try {
            thuVien.themDocGia(new DocGia(maDocGia.getText(), tenDocGia.getText()));
            luuDuLieu();
            maDocGia.setText("");
            tenDocGia.setText("");
            capNhatGiaoDien();
        } catch (IllegalArgumentException exception) {
            thongBaoLoi(exception.getMessage());
        } catch (IOException exception) {
            thongBaoLoi("Không thể lưu dữ liệu: " + exception.getMessage());
        }
    }

    private void xuLyMuon() {
        try {
            TaiLieu taiLieu = (TaiLieu) chonTaiLieu.getSelectedItem();
            DocGia docGia = (DocGia) chonDocGia.getSelectedItem();
            if (taiLieu == null || docGia == null) {
                throw new IllegalArgumentException("Cần có tài liệu và độc giả trước khi mượn.");
            }
            PhieuMuon phieuMuon = thuVien.muonTaiLieu(taiLieu.getMaTaiLieu(),
                    docGia.getMaDocGia(), LocalDate.now());
            luuDuLieu();
            capNhatGiaoDien();
            thongBao("Mượn thành công. Hạn trả: " + phieuMuon.getHoaDon().getHanTra());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            thongBaoLoi(exception.getMessage());
        } catch (IOException exception) {
            thongBaoLoi("Không thể lưu dữ liệu: " + exception.getMessage());
        }
    }

    private void xuLyTra() {
        xuLyThayDoiMuon(() -> thuVien.traTaiLieu(taiLieuDuocChon().getMaTaiLieu()),
                "Đã trả tài liệu.");
    }

    private void xuLyGiaHan() {
        xuLyThayDoiMuon(() -> thuVien.giaHanTaiLieu(taiLieuDuocChon().getMaTaiLieu(),
                Integer.parseInt(soNgayGiaHan.getText().trim())), "Đã gia hạn tài liệu.");
    }

    private void xuLyThayDoiMuon(Runnable thaoTac, String thongBaoThanhCong) {
        try {
            thaoTac.run();
            luuDuLieu();
            capNhatGiaoDien();
            thongBao(thongBaoThanhCong);
        } catch (NumberFormatException exception) {
            thongBaoLoi("Số ngày gia hạn phải là số nguyên.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            thongBaoLoi(exception.getMessage());
        } catch (IOException exception) {
            thongBaoLoi("Không thể lưu dữ liệu: " + exception.getMessage());
        }
    }

    private TaiLieu taiLieuDuocChon() {
        TaiLieu taiLieu = (TaiLieu) chonTaiLieu.getSelectedItem();
        if (taiLieu == null) {
            throw new IllegalArgumentException("Chưa có tài liệu để thao tác.");
        }
        return taiLieu;
    }

    private void chayMoPhong() {
        try {
            int stock = Integer.parseInt(soSachMoPhong.getText().trim());
            int readers = Integer.parseInt(soDocGiaMoPhong.getText().trim());
            ketQuaMoPhong.setText("Đang chạy các luồng yêu cầu...");
            new SwingWorker<ConcurrentBorrowSimulator.Result, Void>() {
                @Override
                protected ConcurrentBorrowSimulator.Result doInBackground() throws Exception {
                    return new ConcurrentBorrowSimulator().simulate(stock, readers,
                            Path.of("data", "borrow-history.txt"));
                }

                @Override
                protected void done() {
                    try {
                        ConcurrentBorrowSimulator.Result result = get();
                        ketQuaMoPhong.setText("Thành công: " + result.getSuccessCount()
                                + " | Thất bại: " + result.getFailureCount()
                                + " | Còn lại: " + result.getRemainingBooks() + "\n");
                        hienThiLichSu();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        thongBaoLoi("Đã gián đoạn khi chờ kết quả mô phỏng.");
                    } catch (ExecutionException exception) {
                        thongBaoLoi("Không thể chạy mô phỏng: " + exception.getCause().getMessage());
                    } catch (IOException exception) {
                        thongBaoLoi("Không thể đọc lịch sử: " + exception.getMessage());
                    }
                }
            }.execute();
        } catch (NumberFormatException exception) {
            thongBaoLoi("Số sách và số độc giả phải là số nguyên.");
        } catch (IllegalArgumentException exception) {
            thongBaoLoi(exception.getMessage());
        }
    }

    private void taiLichSuMoPhong() {
        try {
            hienThiLichSu();
        } catch (IOException exception) {
            thongBaoLoi("Không thể đọc lịch sử: " + exception.getMessage());
        }
    }

    private void hienThiLichSu() throws IOException {
        List<String> history = new ConcurrentBorrowSimulator()
                .readHistory(Path.of("data", "borrow-history.txt"));
        ketQuaMoPhong.setText(String.join("\n", history));
    }

    private void capNhatNhanChiTiet() {
        nhanChiTiet.setText("Sách".equals(loaiTaiLieu.getSelectedItem())
                ? "Tác giả:" : "Số phát hành:");
    }

    private void capNhatGiaoDien() {
        capNhatBangTaiLieu();
        capNhatBangDocGia();
        chonTaiLieu.removeAllItems();
        for (TaiLieu taiLieu : thuVien.getTaiLieus()) {
            chonTaiLieu.addItem(taiLieu);
        }
        chonDocGia.removeAllItems();
        for (DocGia docGia : thuVien.getDocGias()) {
            chonDocGia.addItem(docGia);
        }
    }

    private void capNhatBangTaiLieu() {
        taiLieuModel.setRowCount(0);
        String filter = (String) boLoc.getSelectedItem();
        for (TaiLieu taiLieu : thuVien.getTaiLieus()) {
            if (!"Tất cả".equals(filter) && !taiLieu.getLoaiTaiLieu().equals(filter)) {
                continue;
            }
            taiLieuModel.addRow(new Object[]{
                    taiLieu.getMaTaiLieu(), taiLieu.getLoaiTaiLieu(), taiLieu.getTenTaiLieu(),
                    taiLieu.getNamXuatBan(), taiLieu.getThongTinRieng(),
                    taiLieu.isDangMuon() ? "Đang mượn" : "Sẵn sàng",
                    taiLieu.getHanTra() == null ? "" : taiLieu.getHanTra()
            });
        }
    }

    private void capNhatBangDocGia() {
        docGiaModel.setRowCount(0);
        for (DocGia docGia : thuVien.getDocGias()) {
            docGiaModel.addRow(new Object[]{docGia.getMaDocGia(), docGia.getHoTen()});
        }
    }

    private void luuDuLieu() throws IOException {
        store.save(thuVien);
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(frame, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void thongBaoLoi(String message) {
        JOptionPane.showMessageDialog(frame, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
