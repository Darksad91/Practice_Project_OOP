package oop.library;

import java.time.LocalDate;
import java.util.Objects;

public final class HoaDon {
    private final LocalDate ngayMuon;
    private LocalDate hanTra;

    public HoaDon(LocalDate ngayMuon, LocalDate hanTra) {
        this.ngayMuon = Objects.requireNonNull(ngayMuon);
        this.hanTra = Objects.requireNonNull(hanTra);
        if (hanTra.isBefore(ngayMuon)) {
            throw new IllegalArgumentException("Hạn trả không thể trước ngày mượn");
        }
    }

    public LocalDate getNgayMuon() {
        return ngayMuon;
    }

    public LocalDate getHanTra() {
        return hanTra;
    }

    void capNhatHanTra(LocalDate hanTra) {
        if (hanTra.isBefore(this.hanTra)) {
            throw new IllegalArgumentException("Hạn trả mới không được sớm hơn hạn hiện tại");
        }
        this.hanTra = hanTra;
    }
}
