package com.example.longphungapp.repository;

import com.example.longphungapp.entity.PhieuCVN;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;

public interface PhieuCVNRepository extends JpaRepository<PhieuCVN, Long>, PagingAndSortingRepository<PhieuCVN, Long> {


    PhieuCVN findByMaPhieuAndThangAndNam(String maPhieu, Integer thang, Integer nam);
}