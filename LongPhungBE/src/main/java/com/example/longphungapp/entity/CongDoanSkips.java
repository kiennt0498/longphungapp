package com.example.longphungapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cong_doan_skips")
public class CongDoanSkips {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "don_hang_ct_id")
    private DonHangCT donHangCT;

    @ManyToOne
    @JoinColumn(name = "cong_doan_id")
    private CongDoan congDoan;

}