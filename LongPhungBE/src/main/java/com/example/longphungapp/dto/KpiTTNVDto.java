package com.example.longphungapp.dto;

import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO for {@link com.example.longphungapp.entity.KpiTTNV}
 */
@Data
public class KpiTTNVDto implements Serializable {
    BigDecimal kpiTT;
    String nhanVien;
    Integer thang;
    Integer nam;
}