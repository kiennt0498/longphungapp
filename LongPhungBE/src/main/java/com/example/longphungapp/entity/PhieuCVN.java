package com.example.longphungapp.entity;

import com.example.longphungapp.fileEnum.TrangThai;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "phieu_cvn")
public class PhieuCVN {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "ma_phieu")
    private String maPhieu;

    @Column(name = "thang")
    private Integer thang;

    @Column(name = "nam")
    private Integer nam;

    @ManyToOne
    @JoinColumn(name = "nhan_vien_id")
    private NhanVien nguoiDung;

    @ManyToOne
    @JoinColumn(name = "cong_viec_ct_id")
    private CongViecCT congViecCT;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;

    @Column(name = "ngay_dung")
    private LocalDateTime ngayDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThai trangThai;

    @PrePersist
    public void prePersist() {
        ngayTao = LocalDateTime.now();
    }
}