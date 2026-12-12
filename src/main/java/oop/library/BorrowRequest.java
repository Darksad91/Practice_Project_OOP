package oop.library;

import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

public final class BorrowRequest implements Runnable {
    private final String tenDocGia;
    private final SharedBookInventory khoSach;
    private final CountDownLatch tinHieuBatDau;
    private final Consumer<ConcurrentBorrowSimulator.RequestResult> ketQua;

    public BorrowRequest(String tenDocGia, SharedBookInventory khoSach,
                         CountDownLatch tinHieuBatDau,
                         Consumer<ConcurrentBorrowSimulator.RequestResult> ketQua) {
        this.tenDocGia = tenDocGia;
        this.khoSach = khoSach;
        this.tinHieuBatDau = tinHieuBatDau;
        this.ketQua = ketQua;
    }

    @Override
    public void run() {
        try {
            tinHieuBatDau.await();
            boolean thanhCong = khoSach.muonSach();
            ketQua.accept(new ConcurrentBorrowSimulator.RequestResult(tenDocGia, thanhCong));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            ketQua.accept(new ConcurrentBorrowSimulator.RequestResult(tenDocGia, false));
        }
    }
}
