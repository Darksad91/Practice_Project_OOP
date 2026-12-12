package oop.library;

public final class SharedBookInventory {
    private int soSachConLai;

    public SharedBookInventory(int soLuongBanDau) {
        if (soLuongBanDau < 0) {
            throw new IllegalArgumentException("Số lượng sách không được âm");
        }
        soSachConLai = soLuongBanDau;
    }

    public synchronized boolean muonSach() {
        if (soSachConLai == 0) {
            return false;
        }
        soSachConLai--;
        return true;
    }

    public synchronized int getSoSachConLai() {
        return soSachConLai;
    }
}
