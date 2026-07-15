package com.example.longphungapp.entity;

import com.example.longphungapp.fileEnum.TrangThai;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "don_huy")
public class DonHuy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;



    @Column(name = "lydo")
    private String lydo;

    @ManyToOne
    @JoinColumn(name = "cong_doan_id")
    private CongDoan congDoan;

    @Temporal(TemporalType.DATE)
    @Column(name = "ngay_huy")
    private Date ngayHuy;

    @ManyToOne
    @JoinColumn(name = "don_hang_id")
    private DonHang donHang;



    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThai trangThai;

    @Column(name = "tien_bu", precision = 19, scale = 2)
    private BigDecimal tienBu;

    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

    @ManyToOne
    @JoinColumn(name = "nhan_vien_duyet_id")
    private NhanVien nhanVienDuyet;

    @PrePersist
    public void prePersist() {
        ngayHuy = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        ngayUpdate= LocalDateTime.now();
    }
}