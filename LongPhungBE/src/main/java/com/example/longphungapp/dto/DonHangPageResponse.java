package com.example.longphungapp.dto;

import com.example.longphungapp.entity.DonHang;
import com.example.longphungapp.entity.DonHangCT;

import java.util.List;

public record DonHangPageResponse(List<DonHangCT> content,
                                  long totalElements,
                                  int totalPages) {
}
