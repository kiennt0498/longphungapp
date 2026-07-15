package com.example.longphungapp.dto;

import com.example.longphungapp.fileEnum.TrangThai;
import lombok.Data;

@Data
public class JobFilter {
    private Integer congDoanId;

    private String maNhanVien;

    private String maDonHang;

    private Integer trangThai;
}
