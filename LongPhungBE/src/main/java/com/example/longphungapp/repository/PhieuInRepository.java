package com.example.longphungapp.repository;

import com.example.longphungapp.entity.PhieuIn;
import com.example.longphungapp.fileEnum.TrangThai;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhieuInRepository extends JpaRepository<PhieuIn, Long> {

    List<PhieuIn> findByNguoiNhan_Id(String id);

    List<PhieuIn> findByNguoiNhan_IdAndDaInPhieuAndDaNhan(String id, Boolean daInPhieu, Boolean daNhan);



    @Override
    Optional<PhieuIn> findById(Long aLong);



    List<PhieuIn> findByNguoiIn_IdAndTrangThai(String id, TrangThai trangThai);

    List<PhieuIn> findByNguoiIn_IdAndDaInPhieuTrue(String id);

    PhieuIn findByDonHangCT_DonHang_MaDonHang(String maDonHang);
}