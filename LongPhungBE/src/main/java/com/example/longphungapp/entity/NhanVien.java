package com.example.longphungapp.entity;

import com.example.longphungapp.fileEnum.TrangThai;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "nhan_vien")
public class NhanVien {
    @Id
    @Column(name = "id", nullable = false, length = 7)
    private String id;

    @Column(name = "ho_ten", length = 75)
    private String hoTen;

    @Column(name = "dia_chi")
    private String diaChi;

    @Column(name = "ma_cham_cong")
    private String maCC;

    @ManyToOne
    @JoinColumn(name = "chuc_vu_id")
    private ChucVu chucVu;

    @ManyToOne
    @JoinColumn(name = "bo_phan_id")
    private BoPhan boPhan;

    @ManyToOne
    @JoinColumn(name = "khu_id")
    private Khu khu;

    @ManyToOne
    @JoinColumn(name = "xuong_id")
    private Xuong xuong;

    @OneToOne(orphanRemoval = true)
    @JoinColumn(name = "tai_khoan_sdt")
    private TaiKhoan taiKhoan;

    @JsonIgnore
    @OneToMany(mappedBy = "nhanVien", orphanRemoval = true)
    private List<NhanVienCongDoan> nhanVienCongDoans = new ArrayList<>();

    @JsonIgnore
    @Column(name = "last_finish_time")
    private LocalDateTime lastFinishTime;

    @JsonIgnore
    @Column(name = "last_assigned_time")
    private LocalDateTime lastAssignedTime;

    @JsonIgnore
    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThai trangThai;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    public void prePersist() {
        if (version == null) {
            version = 0L;
        }
    }

    @PostLoad
    public void postLoad() {
        if (version == null) {
            version = 0L;
        }
    }
}