package oop.library;

import java.time.LocalDate;
import java.util.Objects;

public final class PhieuMuon {
    private final TaiLieu taiLieu;
    private final DocGia docGia;
    private final HoaDon hoaDon;
    private boolean dangHoatDong = true;

    PhieuMuon(TaiLieu taiLieu, DocGia docGia, LocalDate ngayMuon, LocalDate hanTra) {
        this.taiLieu = Objects.requireNonNull(taiLieu);
        this.docGia = Objects.requireNonNull(docGia);
        this.hoaDon = new HoaDon(ngayMuon, hanTra);
    }

    public TaiLieu getTaiLieu() {
        return taiLieu;
    }

    public DocGia getDocGia() {
        return docGia;
    }

    public HoaDon getHoaDon() {
        return hoaDon;
    }

    public boolean isDangHoatDong() {
        return dangHoatDong;
    }

    void danhDauDaTra() {
        dangHoatDong = false;
    }
}
