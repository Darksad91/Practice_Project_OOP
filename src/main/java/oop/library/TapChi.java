package oop.library;

public final class TapChi extends TaiLieu implements MuonDuoc {
    private final int soPhatHanh;

    public TapChi(String maTaiLieu, String tenTapChi, int namXuatBan, int soPhatHanh) {
        super(maTaiLieu, tenTapChi, namXuatBan);
        if (soPhatHanh <= 0) {
            throw new IllegalArgumentException("Số phát hành phải lớn hơn 0");
        }
        this.soPhatHanh = soPhatHanh;
    }

    @Override
    public int soNgayMuonMacDinh() {
        return 7;
    }

    @Override
    public String getLoaiTaiLieu() {
        return "Tạp chí";
    }

    @Override
    public String getThongTinRieng() {
        return Integer.toString(soPhatHanh);
    }

    public int getSoPhatHanh() {
        return soPhatHanh;
    }

    @Override
    public String toString() {
        return "Tạp chí: " + thongTinChung() + " - Số phát hành: " + soPhatHanh;
    }
}
