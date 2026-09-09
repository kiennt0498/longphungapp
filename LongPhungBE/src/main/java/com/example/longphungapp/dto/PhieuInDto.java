package com.example.longphungapp.dto;

import com.example.longphungapp.entity.PhieuIn;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link PhieuIn}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhieuInDto implements Serializable {
    private Long id;
    private String maSanXuat;
    private NhanVienDto nguoiGui;
    private SanPhamDto sanPham;
    private Double chieuDai;
    private Double chieuRong;
    private Integer soLuong;
    private ImagesDto phieu;
    private LocalDateTime ngayGui;
    private Boolean daGui;
    private Boolean capToc;
    private Long quyTrinh;
    private Long dhctID;
    private Boolean onDefaule;
    private List<Integer> congDoanSkip;


}