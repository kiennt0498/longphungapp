package com.example.longphungapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "kpi_xuat_kho_dong_goi")
public class KpiXuatKhoDongGoi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "san_pham_id")
    private SanPham sanPham;

    @Column(name = "kpi_dong_goi")
    private Double kpiDongGoi;

    @Column(name = "kpi_xuat_kho")
    private Double kpiXuatKho;

    @Column(name = "kpi_nhap_kho")
    private Double kpiNhapKho;

}