package com.example.longphungapp.repository;

import com.example.longphungapp.entity.CongDoanSkips;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CongDoanSkipsRepository extends JpaRepository<CongDoanSkips, Long> {

    List<CongDoanSkips> findByDonHangCT_Id(Long id);
}