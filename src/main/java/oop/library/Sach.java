package oop.library;

public final class Sach extends TaiLieu implements MuonDuoc {
    private final String tacGia;

    public Sach(String maTaiLieu, String tenSach, int namXuatBan, String tacGia) {
        super(maTaiLieu, tenSach, namXuatBan);
        this.tacGia = requireText(tacGia, "Tác giả");
    }

    @Override
    public int soNgayMuonMacDinh() {
        return 14;
    }

    @Override
    public String getLoaiTaiLieu() {
        return "Sách";
    }

    @Override
    public String getThongTinRieng() {
        return tacGia;
    }

    public String getTacGia() {
        return tacGia;
    }

    @Override
    public String toString() {
        return "Sách: " + thongTinChung() + " - Tác giả: " + tacGia;
    }
}
