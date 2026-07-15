package com.example.longphungapp.dto;

import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.TrangThai;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraCuuRPDto {
    private DonHangDto donHang;
    private String tenCongDoan;
    private List<NhanVienDto> nhanViens;
    private String batDau;
    private String ketThuc;
    private Integer thuTu;
    private TrangThai trangThai;
}
