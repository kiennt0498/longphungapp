package com.example.longphungapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HoanDonDto {
    private Long id;
    private String maNV;
    private Integer soLuongHoan;
}
