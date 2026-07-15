package com.example.longphungapp.repository;

import com.example.longphungapp.entity.QuyTrinhCongDoan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuyTrinhCongDoanRepository extends JpaRepository<QuyTrinhCongDoan, Long> {

    List<QuyTrinhCongDoan> findByQuyTrinh_Id(Long id);
}