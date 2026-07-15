package com.example.longphungapp.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class ResLichSuDto {
    private String maNV;
    private Date start;
    private Date end;
}
