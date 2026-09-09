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
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    Page<CongViecCT> findByTrangThaiAndTacVuOrderByNgayTaoAsc(TrangThai trangThai, TacVu tacVu, Pageable pageable);
    Page<CongViecCT> findByTrangThaiAndCongDoan_IdAndTacVuOrderByNgayTaoAsc(TrangThai trangThai, Integer id, TacVu tacVu, Pageable pageable);


    CongViecCT findFirstByDonHangCT_IdOrderByIdDesc(Long donHangCtId);

    @Modifying
    @Query("""
    update CongViecCT c
    set c.diemUuTien = c.diemUuTien + 100
    where c.trangThai = :trangThai
""")
    int tangDiemUuTien(@Param("trangThai") TrangThai trangThai);


    List<CongViecCT> findTop20ByCongDoan_IdInAndTrangThaiOrderByDiemUuTienDescNgayTaoAsc(
            List<Integer> congDoans,
            TrangThai trangThai);

    List<CongViecCT> findByCongDoan_IdInAndTrangThaiOrderByDiemUuTienDescNgayTaoAsc(
            List<Integer> congDoans,
            TrangThai trangThai);

    List<CongViecCT> findByTrangThaiOrderByDiemUuTienDescNgayTaoAsc(TrangThai trangThai);



    boolean existsByTrangThaiAndNhanVien_Id(TrangThai trangThai, String id);

    List<CongViecCT> findByCongDoan_IdInAndTrangThaiOrderByNgayTaoDesc(Collection<Integer> ids, TrangThai trangThai);

    @Query("""
    SELECT
        cv.congDoan.id,
        COUNT(cv.id)
    FROM CongViecCT cv
    WHERE cv.congDoan.id IN :congDoanIds
      AND cv.trangThai = :trangThai
    GROUP BY cv.congDoan.id
    """)
    List<Object[]> countWaitingJobsByCongDoan(
            @Param("congDoanIds") List<Integer> congDoanIds,
            @Param("trangThai") TrangThai trangThai
    );

}