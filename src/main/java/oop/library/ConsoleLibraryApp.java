package oop.library;

import java.io.PrintStream;
import java.util.Scanner;

public final class ConsoleLibraryApp {
    public void run(Scanner input, PrintStream output, ThuVien thuVien) {
        while (input.hasNextLine()) {
            output.println("\n=== QUẢN LÝ THƯ VIỆN ===");
            output.println("1. Thêm tài liệu");
            output.println("2. Thêm độc giả");
            output.println("3. Hiển thị danh sách");
            output.println("0. Thoát");
            output.print("Chọn chức năng: ");
            String choice = input.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> themTaiLieu(input, output, thuVien);
                    case "2" -> themDocGia(input, output, thuVien);
                    case "3" -> hienThiDanhSach(output, thuVien);
                    case "0" -> {
                        output.println("Đã thoát.");
                        return;
                    }
                    default -> output.println("Lựa chọn không hợp lệ.");
                }
            } catch (NumberFormatException exception) {
                output.println("Lỗi: năm xuất bản và số phát hành phải là số nguyên.");
            } catch (IllegalArgumentException | IllegalStateException exception) {
                output.println("Lỗi: " + exception.getMessage());
            }
        }
    }

    private void themTaiLieu(Scanner input, PrintStream output, ThuVien thuVien) {
        output.print("Loại tài liệu (1-Sách, 2-Tạp chí): ");
        String type = input.nextLine().trim();
        output.print("Mã tài liệu: ");
        String id = input.nextLine();
        output.print("Tên tài liệu: ");
        String title = input.nextLine();
        output.print("Năm xuất bản: ");
        int year = Integer.parseInt(input.nextLine().trim());

        TaiLieu taiLieu;
        if ("1".equals(type)) {
            output.print("Tác giả: ");
            taiLieu = new Sach(id, title, year, input.nextLine());
        } else if ("2".equals(type)) {
            output.print("Số phát hành: ");
            taiLieu = new TapChi(id, title, year, Integer.parseInt(input.nextLine().trim()));
        } else {
            throw new IllegalArgumentException("Loại tài liệu không hợp lệ");
        }
        thuVien.themTaiLieu(taiLieu);
        output.println("Đã thêm: " + taiLieu);
    }

    private void themDocGia(Scanner input, PrintStream output, ThuVien thuVien) {
        output.print("Mã độc giả: ");
        String id = input.nextLine();
        output.print("Họ tên: ");
        String name = input.nextLine();
        thuVien.themDocGia(new DocGia(id, name));
        output.println("Đã thêm độc giả.");
    }

    private void hienThiDanhSach(PrintStream output, ThuVien thuVien) {
        output.println("\n--- TÀI LIỆU ---");
        if (thuVien.getTaiLieus().isEmpty()) {
            output.println("Chưa có tài liệu.");
        }
        for (TaiLieu taiLieu : thuVien.getTaiLieus()) {
            output.println(taiLieu + " | "
                    + (taiLieu.isDangMuon() ? "Đang mượn, hạn " + taiLieu.getHanTra() : "Sẵn sàng"));
        }

        output.println("--- ĐỘC GIẢ ---");
        if (thuVien.getDocGias().isEmpty()) {
            output.println("Chưa có độc giả.");
        }
        for (DocGia docGia : thuVien.getDocGias()) {
            output.println(docGia);
        }
    }
}
