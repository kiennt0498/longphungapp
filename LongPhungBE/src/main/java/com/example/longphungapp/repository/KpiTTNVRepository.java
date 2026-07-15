package com.example.longphungapp.repository;

import com.example.longphungapp.entity.KpiTTNV;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KpiTTNVRepository extends JpaRepository<KpiTTNV, Long> {
    KpiTTNV findByNhanVien_IdAndThang(String id, Integer thang);

    List<KpiTTNV> findByThang(Integer thang);
}