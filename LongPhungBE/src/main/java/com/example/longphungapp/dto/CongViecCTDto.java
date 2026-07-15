package com.example.longphungapp.dto;

import com.example.longphungapp.fileEnum.TacVu;
import com.example.longphungapp.fileEnum.TrangThai;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * DTO for {@link com.example.longphungapp.entity.CongViecCT}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CongViecCTDto implements Serializable {
    Long id;
    CongDoanDto congDoan;
    BigDecimal kpi;
    LocalDateTime ngayNhan;
    LocalDateTime ngayGiao;
    DonHangCTDto donHangCT;
    NhanVienDto nhanVien;
    TacVu tacVu;
    private TrangThai trangThai;
    private Boolean capToc;
    String congDoanHT;
    String nhanVienHT;
    LocalDateTime ngayTao;
    private Integer soLuongConLai;

}