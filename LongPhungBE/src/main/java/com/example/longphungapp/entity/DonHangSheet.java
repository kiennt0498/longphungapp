package com.example.longphungapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "don_hang_sheet")
public class DonHangSheet {
    @Id
    @Column(name = "ma_don_hang", nullable = false)
    private String ma_don_hang;

}