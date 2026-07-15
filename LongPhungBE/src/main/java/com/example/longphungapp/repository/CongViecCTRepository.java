package com.example.longphungapp.repository;

import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.fileEnum.TacVu;
import com.example.longphungapp.fileEnum.TrangThai;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
@Repository
public interface CongViecCTRepository extends JpaRepository<CongViecCT, Long>, JpaSpecificationExecutor<CongViecCT> {
    List<CongViecCT> findByTrangThai(TrangThai trangThai);

    List<CongViecCT> findByNhanVien_IdLikeAndTrangThai(String id, TrangThai trangThai);

    List<CongViecCT> findByDonHangCT_DonHang_Id(Long id);

    List<CongViecCT> findByDonHangCT_DonHang_IdAndTrangThaiIn(Long donHangCTDonHangId, Collection<TrangThai> trangThais);

    List<CongViecCT> findByDonHangCT_Id(Long id);

    List<CongViecCT> findByDonHangCT_IdAndIdLessThanOrderByIdDesc(Long idDHCT, Long id);

    List<CongViecCT> findByDonHangCT_DonHang_MaDonHang(String maDonHang);

    @Query("""
    SELECT cv
    FROM CongViecCT cv
    JOIN  DonHangCT dhct on cv.donHangCT.id = dhct.id
    JOIN DonHang dh on dhct.donHang.id = dh.id
    WHERE dh.maDonHang LIKE :maDonHang%
""")
    List<CongViecCT> findByMaDonHangQR(@Param("maDonHang") String maDonHang);

    Page<CongViecCT> findByTrangThaiOrderByIdDesc(TrangThai trangThai, Pageable pageable);

    Page<CongViecCT> findByTrangThaiOrderByNgayTaoAsc(TrangThai trangThai, Pageable pageable);

    Page<CongViecCT> findByTrangThaiAndCongDoan_IdOrderByNgayTaoAsc(TrangThai trangThai, Integer id, Pageable pageable);


    CongViecCT findFirstByDonHangCT_IdOrderByIdDesc(Long donHangCtId);


}