package com.example.longphungapp.entity;

import com.example.longphungapp.dto.donAoDto;
import com.example.longphungapp.fileEnum.TrangThai;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "phieu_in")
public class PhieuIn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "nguoi_nhan_id")
    private NhanVien nguoiNhan;

    @ManyToOne
    @JoinColumn(name = "nguoi_gui_id")
    private NhanVien nguoiGui;

    @ManyToOne
    @JoinColumn(name = "nguoi_In_id")
    private NhanVien nguoiIn;

    @ManyToOne
    @JoinColumn(name = "images_id")
    private Images phieu;

    @Column(name = "ngay_gui")
    private LocalDateTime ngayGui;

    @Column(name = "da_in_phieu")
    private Boolean daInPhieu;

    @Column(name = "ngay_in_phieu")
    private LocalDateTime ngayInPhieu;

    @Column(name = "da_nhan")
    private Boolean daNhan;

    @Column(name = "ngay_nhan")
    private LocalDateTime ngayNhan;

    @Column(name = "ma_san_xuat", length = 100)
    private String maSanXuat;

    @Column(name = "cap_toc")
    private Boolean capToc;

    @ManyToOne
    @JoinColumn(name = "san_pham_id")
    private SanPham sanPham;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThai trangThai;

    @Column(name = "chieu_dai")
    private Double chieuDai;

    @Column(name = "chieu_rong")
    private Double chieuRong;

    @Column(name = "so_luong")
    private Integer soLuong;



    @ManyToOne
    @JoinColumn(name = "don_hang_ct_id")
    private DonHangCT donHangCT;

    @ManyToOne
    @JoinColumn(name = "quy_trinh_id")
    private QuyTrinh quyTrinh;

    @PrePersist
    public void prePersist() {
        ngayGui = ngayGui == null ? LocalDateTime.now() : ngayGui;
        daInPhieu = daInPhieu == null ? false : daInPhieu;
        daNhan = daNhan == null ? false : daNhan;
    }
}