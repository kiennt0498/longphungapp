package com.example.longphungapp.dto;

import com.example.longphungapp.entity.CongViecCT;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


public record JobPageResponse(
        List<CongViecCTDto> content,
        long totalElements,
        int totalPages
) {}
