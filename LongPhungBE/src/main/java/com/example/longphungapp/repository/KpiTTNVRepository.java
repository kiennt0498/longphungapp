package com.example.longphungapp.repository;

import com.example.longphungapp.entity.KpiTTNV;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KpiTTNVRepository extends JpaRepository<KpiTTNV, Long> {


    List<KpiTTNV> findByThang(Integer thang);

    List<KpiTTNV> findByThangAndNam(Integer thang, Integer nam);

    KpiTTNV findByNhanVien_IdAndThangAndNam(String id, Integer thang, Integer nam);
}