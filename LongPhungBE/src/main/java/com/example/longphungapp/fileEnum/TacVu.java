package com.example.longphungapp.fileEnum;

public enum TacVu {
    SALE("Sale"),
    MAKETING("Maketing"),
    TRO_LY("Trợ lý"),
    KE_TOAN("kế toán"),
    THIET_KE("Thiết kế"),
    SAN_XUAT("Sản xuất"),
    THU_MUA("Thu mua"),
    IN("in"),
    BILL("bill"),
    VAN_CHUYEN("Vận chuyển");


    private final String description;

    TacVu(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
