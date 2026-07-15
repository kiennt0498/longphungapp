package com.example.longphungapp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QrScanResponse {
    private String status;

    private String message;

    private String MaDonHang;

    private CongViecCTDto data;
}
