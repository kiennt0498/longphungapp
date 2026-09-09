package com.example.longphungapp.repository;

import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.DispatchBlackList;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispatchBlackListRepository extends JpaRepository<DispatchBlackList, Long> {

    boolean existsByCongViecCT_IdAndNhanVien_Id(Long id, String id1);

    long deleteByCongViecCT(CongViecCT congViecCT);

    List<DispatchBlackList> findByCongViecCT_Id(Long id);

    List<DispatchBlackList> findByNhanVien_Id(String id);


}