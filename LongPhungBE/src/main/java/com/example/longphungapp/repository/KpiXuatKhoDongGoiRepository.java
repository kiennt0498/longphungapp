package com.example.longphungapp.repository;

import com.example.longphungapp.entity.KpiXuatKhoDongGoi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KpiXuatKhoDongGoiRepository extends JpaRepository<KpiXuatKhoDongGoi, Long> {
    KpiXuatKhoDongGoi findBySanPham_Id(Long id);
}