package com.example.longphungapp.dto;

import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.TrangThai;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EmployeeDispatchCandidate {
    private NhanVien nhanVien;
    private Boolean isOnline;
    private Long todayJobs;
    private BigDecimal todayKpi;
    private LocalDateTime lastFinishTime;
    private LocalDateTime lastAssignedTime;
}
