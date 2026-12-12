package oop.library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ThuVien {
    private final List<TaiLieu> taiLieus = new ArrayList<>();
    private final List<DocGia> docGias = new ArrayList<>();
    private final List<PhieuMuon> phieuMuons = new ArrayList<>();

    public void themTaiLieu(TaiLieu taiLieu) {
        Objects.requireNonNull(taiLieu);
        if (timTaiLieu(taiLieu.getMaTaiLieu()) != null) {
            throw new IllegalArgumentException("Mã tài liệu đã tồn tại");
        }
        taiLieus.add(taiLieu);
    }

    public void themDocGia(DocGia docGia) {
        Objects.requireNonNull(docGia);
        if (timDocGia(docGia.getMaDocGia()) != null) {
            throw new IllegalArgumentException("Mã độc giả đã tồn tại");
        }
        docGia.ganThuVien(this);
        docGias.add(docGia);
    }

    public TaiLieu timTaiLieu(String maTaiLieu) {
        return taiLieus.stream()
                .filter(taiLieu -> taiLieu.getMaTaiLieu().equals(maTaiLieu))
                .findFirst()
                .orElse(null);
    }

    public DocGia timDocGia(String maDocGia) {
        return docGias.stream()
                .filter(docGia -> docGia.getMaDocGia().equals(maDocGia))
                .findFirst()
                .orElse(null);
    }

    public PhieuMuon muonTaiLieu(String maTaiLieu, String maDocGia, LocalDate ngayMuon) {
        TaiLieu taiLieu = timTaiLieu(maTaiLieu);
        DocGia docGia = timDocGia(maDocGia);
        if (taiLieu == null) {
            throw new IllegalArgumentException("Không tìm thấy tài liệu");
        }
        if (docGia == null) {
            throw new IllegalArgumentException("Không tìm thấy độc giả");
        }
        taiLieu.muon(ngayMuon);
        PhieuMuon phieuMuon = new PhieuMuon(taiLieu, docGia, ngayMuon, taiLieu.getHanTra());
        phieuMuons.add(phieuMuon);
        return phieuMuon;
    }

    public void traTaiLieu(String maTaiLieu) {
        PhieuMuon phieuMuon = timPhieuMuonDangHoatDong(maTaiLieu);
        if (phieuMuon == null) {
            throw new IllegalStateException("Không có phiếu mượn đang hoạt động cho tài liệu này");
        }
        phieuMuon.getTaiLieu().tra();
        phieuMuon.danhDauDaTra();
    }

    public void giaHanTaiLieu(String maTaiLieu, int soNgay) {
        PhieuMuon phieuMuon = timPhieuMuonDangHoatDong(maTaiLieu);
        if (phieuMuon == null) {
            throw new IllegalStateException("Không có phiếu mượn đang hoạt động cho tài liệu này");
        }
        phieuMuon.getTaiLieu().giaHan(soNgay);
        phieuMuon.getHoaDon().capNhatHanTra(phieuMuon.getTaiLieu().getHanTra());
    }

    PhieuMuon khoiPhucPhieuMuon(String maTaiLieu, String maDocGia,
                                LocalDate ngayMuon, LocalDate hanTra) {
        TaiLieu taiLieu = timTaiLieu(maTaiLieu);
        DocGia docGia = timDocGia(maDocGia);
        if (taiLieu == null || docGia == null || !taiLieu.isDangMuon()
                || timPhieuMuonDangHoatDong(maTaiLieu) != null
                || !Objects.equals(taiLieu.getHanTra(), hanTra)) {
            throw new IllegalArgumentException("Phiếu mượn tham chiếu dữ liệu không hợp lệ");
        }
        PhieuMuon phieuMuon = new PhieuMuon(taiLieu, docGia, ngayMuon, hanTra);
        phieuMuons.add(phieuMuon);
        return phieuMuon;
    }

    private PhieuMuon timPhieuMuonDangHoatDong(String maTaiLieu) {
        return phieuMuons.stream()
                .filter(phieu -> phieu.isDangHoatDong()
                        && phieu.getTaiLieu().getMaTaiLieu().equals(maTaiLieu))
                .findFirst()
                .orElse(null);
    }

    public List<TaiLieu> getTaiLieus() {
        return Collections.unmodifiableList(new ArrayList<>(taiLieus));
    }

    public List<DocGia> getDocGias() {
        return Collections.unmodifiableList(new ArrayList<>(docGias));
    }

    public List<PhieuMuon> getPhieuMuonsDangHoatDong() {
        return phieuMuons.stream().filter(PhieuMuon::isDangHoatDong).toList();
    }
}
