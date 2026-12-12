package oop.library;

import java.util.Objects;

public final class DocGia {
    private final String maDocGia;
    private final String hoTen;
    private ThuVien thuVien;

    public DocGia(String maDocGia, String hoTen) {
        this.maDocGia = TaiLieu.requireText(maDocGia, "Mã độc giả");
        this.hoTen = TaiLieu.requireText(hoTen, "Họ tên");
    }

    public String getMaDocGia() {
        return maDocGia;
    }

    public String getHoTen() {
        return hoTen;
    }

    public ThuVien getThuVien() {
        return thuVien;
    }

    void ganThuVien(ThuVien thuVien) {
        if (this.thuVien != null && this.thuVien != thuVien) {
            throw new IllegalStateException("Độc giả đã thuộc về một thư viện khác");
        }
        this.thuVien = thuVien;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DocGia docGia)) {
            return false;
        }
        return maDocGia.equals(docGia.maDocGia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maDocGia);
    }

    @Override
    public String toString() {
        return maDocGia + " - " + hoTen;
    }
}
