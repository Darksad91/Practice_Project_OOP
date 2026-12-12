package oop.library;

import java.time.LocalDate;
import java.util.Objects;

public abstract class TaiLieu {
    private final String maTaiLieu;
    private final String tenTaiLieu;
    private final int namXuatBan;
    private boolean dangMuon;
    private LocalDate hanTra;

    protected TaiLieu(String maTaiLieu, String tenTaiLieu, int namXuatBan) {
        this.maTaiLieu = requireText(maTaiLieu, "Mã tài liệu");
        this.tenTaiLieu = requireText(tenTaiLieu, "Tên tài liệu");
        if (namXuatBan < 0 || namXuatBan > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("Năm xuất bản không hợp lệ");
        }
        this.namXuatBan = namXuatBan;
    }

    public abstract int soNgayMuonMacDinh();

    public abstract String getLoaiTaiLieu();

    public abstract String getThongTinRieng();

    @Override
    public abstract String toString();

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TaiLieu taiLieu)) {
            return false;
        }
        return maTaiLieu.equals(taiLieu.maTaiLieu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maTaiLieu);
    }

    public String getMaTaiLieu() {
        return maTaiLieu;
    }

    public String getTenTaiLieu() {
        return tenTaiLieu;
    }

    public int getNamXuatBan() {
        return namXuatBan;
    }

    public boolean isDangMuon() {
        return dangMuon;
    }

    public LocalDate getHanTra() {
        return hanTra;
    }

    public final void muon(LocalDate ngayMuon) {
        Objects.requireNonNull(ngayMuon, "Ngày mượn không được để trống");
        if (dangMuon) {
            throw new IllegalStateException("Tài liệu đang được mượn");
        }
        dangMuon = true;
        hanTra = ngayMuon.plusDays(soNgayMuonMacDinh());
    }

    public final void tra() {
        if (!dangMuon) {
            throw new IllegalStateException("Tài liệu hiện không được mượn");
        }
        dangMuon = false;
        hanTra = null;
    }

    public final void giaHan(int soNgay) {
        if (!dangMuon) {
            throw new IllegalStateException("Chỉ có thể gia hạn tài liệu đang được mượn");
        }
        if (soNgay <= 0) {
            throw new IllegalArgumentException("Số ngày gia hạn phải lớn hơn 0");
        }
        hanTra = hanTra.plusDays(soNgay);
    }

    final void khoiPhucTrangThai(LocalDate hanTra) {
        this.dangMuon = hanTra != null;
        this.hanTra = hanTra;
    }

    protected static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống");
        }
        return value.trim();
    }

    protected final String thongTinChung() {
        return maTaiLieu + " - " + tenTaiLieu + " (" + namXuatBan + ")";
    }
}
