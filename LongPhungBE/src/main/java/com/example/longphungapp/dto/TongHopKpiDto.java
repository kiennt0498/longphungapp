package com.example.longphungapp.dto;

import com.example.longphungapp.entity.NhanVien;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TongHopKpiDto {
    private NhanVien nhanVien;
    private Long jobs;
    private BigDecimal todayKpi;
}
