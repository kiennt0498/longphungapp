package com.example.longphungapp.fileEnum;

public enum LoaiCongDoan {
    AUTO("Tự động"),
    CHI_DINH("Chỉ định"),
    CO_DINH("Cố định");

    private final String description;

    LoaiCongDoan(String description) {
        this.description = description;
    }
}
