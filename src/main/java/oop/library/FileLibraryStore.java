package oop.library;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Base64;

public final class FileLibraryStore {
    private final Path directory;

    public FileLibraryStore(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    public void save(ThuVien thuVien) throws IOException {
        Files.createDirectories(directory);
        writeDocuments(thuVien);
        writeReaders(thuVien);
        writeLoans(thuVien);
    }

    public ThuVien load() throws IOException {
        ThuVien thuVien = new ThuVien();
        readDocuments(thuVien);
        readReaders(thuVien);
        readLoans(thuVien);
        for (TaiLieu taiLieu : thuVien.getTaiLieus()) {
            if (taiLieu.isDangMuon() && thuVien.getPhieuMuonsDangHoatDong().stream()
                    .noneMatch(phieuMuon -> phieuMuon.getTaiLieu().equals(taiLieu))) {
                throw new IOException("Thiếu phiếu mượn đang hiệu lực cho tài liệu "
                        + taiLieu.getMaTaiLieu());
            }
        }
        return thuVien;
    }

    private void writeDocuments(ThuVien thuVien) throws IOException {
        writeLines("documents.txt", writer -> {
            for (TaiLieu taiLieu : thuVien.getTaiLieus()) {
                String type;
                if (taiLieu instanceof Sach) {
                    type = "BOOK";
                } else if (taiLieu instanceof TapChi) {
                    type = "MAGAZINE";
                } else {
                    throw new IOException("Loại tài liệu không được hỗ trợ: "
                            + taiLieu.getClass().getName());
                }
                writer.println(String.join("|", type, encode(taiLieu.getMaTaiLieu()),
                        encode(taiLieu.getTenTaiLieu()), Integer.toString(taiLieu.getNamXuatBan()),
                        encode(taiLieu.getThongTinRieng()), Boolean.toString(taiLieu.isDangMuon()),
                        taiLieu.getHanTra() == null ? "" : taiLieu.getHanTra().toString()));
            }
        });
    }

    private void writeReaders(ThuVien thuVien) throws IOException {
        writeLines("readers.txt", writer -> {
            for (DocGia docGia : thuVien.getDocGias()) {
                writer.println(encode(docGia.getMaDocGia()) + "|" + encode(docGia.getHoTen()));
            }
        });
    }

    private void writeLoans(ThuVien thuVien) throws IOException {
        writeLines("loans.txt", writer -> {
            for (PhieuMuon phieuMuon : thuVien.getPhieuMuonsDangHoatDong()) {
                writer.println(String.join("|",
                        encode(phieuMuon.getTaiLieu().getMaTaiLieu()),
                        encode(phieuMuon.getDocGia().getMaDocGia()),
                        phieuMuon.getHoaDon().getNgayMuon().toString(),
                        phieuMuon.getHoaDon().getHanTra().toString()));
            }
        });
    }

    private void readDocuments(ThuVien thuVien) throws IOException {
        readLines("documents.txt", (line, number) -> {
            String[] fields = fields(line, 7, "documents.txt", number);
            String id = decode(fields[1], number);
            String title = decode(fields[2], number);
            int year = parseInt(fields[3], "năm xuất bản", number);
            String extra = decode(fields[4], number);
            TaiLieu taiLieu;
            if (fields[0].equals("BOOK")) {
                taiLieu = new Sach(id, title, year, extra);
            } else if (fields[0].equals("MAGAZINE")) {
                taiLieu = new TapChi(id, title, year, parseInt(extra, "số phát hành", number));
            } else {
                throw invalid("documents.txt", number, "loại tài liệu không hợp lệ");
            }
            if (!fields[5].equals("true") && !fields[5].equals("false")) {
                throw invalid("documents.txt", number, "trạng thái mượn không hợp lệ");
            }
            LocalDate dueDate = fields[6].isEmpty() ? null : parseDate(fields[6], number);
            if (Boolean.parseBoolean(fields[5]) != (dueDate != null)) {
                throw invalid("documents.txt", number, "trạng thái và hạn trả không nhất quán");
            }
            taiLieu.khoiPhucTrangThai(dueDate);
            thuVien.themTaiLieu(taiLieu);
        });
    }

    private void readReaders(ThuVien thuVien) throws IOException {
        readLines("readers.txt", (line, number) -> {
            String[] fields = fields(line, 2, "readers.txt", number);
            thuVien.themDocGia(new DocGia(decode(fields[0], number), decode(fields[1], number)));
        });
    }

    private void readLoans(ThuVien thuVien) throws IOException {
        readLines("loans.txt", (line, number) -> {
            String[] fields = fields(line, 4, "loans.txt", number);
            thuVien.khoiPhucPhieuMuon(decode(fields[0], number), decode(fields[1], number),
                    parseDate(fields[2], number), parseDate(fields[3], number));
        });
    }

    private void writeLines(String fileName, WriterAction action) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(directory.resolve(fileName), StandardCharsets.UTF_8))) {
            action.write(writer);
            if (writer.checkError()) {
                throw new IOException("Không thể ghi file " + fileName);
            }
        }
    }

    private void readLines(String fileName, LineAction action) throws IOException {
        Path file = directory.resolve(fileName);
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                if (!line.isBlank()) {
                    try {
                        action.read(line, number);
                    } catch (IllegalArgumentException exception) {
                        throw new IOException("Dữ liệu không hợp lệ tại " + fileName + ":" + number
                                + " (" + exception.getMessage() + ")", exception);
                    }
                }
            }
        }
    }

    private static String[] fields(String line, int count, String file, int number) {
        String[] result = line.split("\\|", -1);
        if (result.length != count) {
            throw invalid(file, number, "số trường dữ liệu không hợp lệ");
        }
        return result;
    }

    private static int parseInt(String value, String label, int line) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw invalid("documents.txt", line, label + " không hợp lệ", exception);
        }
    }

    private static LocalDate parseDate(String value, int line) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw invalid("dữ liệu", line, "ngày không hợp lệ", exception);
        }
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value, int line) {
        try {
            return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw invalid("dữ liệu", line, "mã hóa văn bản không hợp lệ", exception);
        }
    }

    private static IllegalArgumentException invalid(String file, int line, String message) {
        return new IllegalArgumentException("Dữ liệu không hợp lệ tại " + file + ":" + line
                + " (" + message + ")");
    }

    private static IllegalArgumentException invalid(String file, int line, String message,
                                                     Throwable cause) {
        return new IllegalArgumentException("Dữ liệu không hợp lệ tại " + file + ":" + line
                + " (" + message + ")", cause);
    }

    @FunctionalInterface
    private interface WriterAction {
        void write(PrintWriter writer) throws IOException;
    }

    @FunctionalInterface
    private interface LineAction {
        void read(String line, int number) throws IOException;
    }
}
