package com.example.longphungapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonHangSheetDto {
    private String nvTD;
    private String maDonHang;
    private Double chieuDai;
    private Double chieuRong;
    private Integer soLuong;
    private String sanPham;
}
