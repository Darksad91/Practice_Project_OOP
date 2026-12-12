package oop.library;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public final class ConcurrentBorrowSimulator {
    public Result simulate(int soSachBanDau, int soDocGia, Path fileLichSu) throws IOException {
        if (soDocGia <= 0) {
            throw new IllegalArgumentException("Số độc giả phải lớn hơn 0");
        }
        if (soSachBanDau < 0) {
            throw new IllegalArgumentException("Số lượng sách không được âm");
        }

        SharedBookInventory khoSach = new SharedBookInventory(soSachBanDau);
        CountDownLatch tinHieuBatDau = new CountDownLatch(1);
        List<RequestResult> ketQua = Collections.synchronizedList(new ArrayList<>());
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= soDocGia; i++) {
            Thread thread = new Thread(
                    new BorrowRequest("Độc giả " + i, khoSach, tinHieuBatDau, ketQua::add),
                    "borrow-request-" + i);
            threads.add(thread);
            thread.start();
        }

        tinHieuBatDau.countDown();
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Mô phỏng mượn sách bị gián đoạn", exception);
            }
        }

        List<RequestResult> orderedResults;
        synchronized (ketQua) {
            orderedResults = new ArrayList<>(ketQua);
        }
        writeHistory(fileLichSu, orderedResults);
        long successCount = orderedResults.stream().filter(RequestResult::isThanhCong).count();
        return new Result((int) successCount, orderedResults.size() - (int) successCount,
                khoSach.getSoSachConLai(), orderedResults);
    }

    public List<String> readHistory(Path fileLichSu) throws IOException {
        if (!Files.exists(fileLichSu)) {
            return List.of();
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(fileLichSu, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return List.copyOf(lines);
    }

    private void writeHistory(Path fileLichSu, List<RequestResult> ketQua) throws IOException {
        Path absolutePath = fileLichSu.toAbsolutePath().normalize();
        Path parent = absolutePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(absolutePath, StandardCharsets.UTF_8))) {
            for (RequestResult result : ketQua) {
                writer.println(result.getTenDocGia() + " | "
                        + (result.isThanhCong() ? "Mượn thành công" : "Thất bại - hết sách"));
            }
            if (writer.checkError()) {
                throw new IOException("Không thể ghi file lịch sử mượn sách");
            }
        }
    }

    public static final class RequestResult {
        private final String tenDocGia;
        private final boolean thanhCong;

        RequestResult(String tenDocGia, boolean thanhCong) {
            this.tenDocGia = tenDocGia;
            this.thanhCong = thanhCong;
        }

        public String getTenDocGia() {
            return tenDocGia;
        }

        public boolean isThanhCong() {
            return thanhCong;
        }
    }

    public static final class Result {
        private final int successCount;
        private final int failureCount;
        private final int remainingBooks;
        private final List<RequestResult> requestResults;

        Result(int successCount, int failureCount, int remainingBooks,
               List<RequestResult> requestResults) {
            this.successCount = successCount;
            this.failureCount = failureCount;
            this.remainingBooks = remainingBooks;
            this.requestResults = List.copyOf(requestResults);
        }

        public int getSuccessCount() {
            return successCount;
        }

        public int getFailureCount() {
            return failureCount;
        }

        public int getRemainingBooks() {
            return remainingBooks;
        }

        public List<RequestResult> getRequestResults() {
            return requestResults;
        }
    }
}
