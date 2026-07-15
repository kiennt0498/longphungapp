package com.example.longphungapp.dto;

import com.example.longphungapp.entity.DonHangCT;

import java.util.List;

public record DHCTPageResponse(List<DonHangCTDto> content,
                               long totalElements,
                               int totalPages) {
}
