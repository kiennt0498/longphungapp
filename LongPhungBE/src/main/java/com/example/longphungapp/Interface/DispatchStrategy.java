package com.example.longphungapp.Interface;

import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.LoaiCongDoan;

import java.util.Optional;

public interface DispatchStrategy {
    LoaiCongDoan getType();
    void dispatch(CongViecCT job);
    default void dispatchForEmployee(String maNV) {}
    default void dispatchNextJob(String maNV) {}
}
