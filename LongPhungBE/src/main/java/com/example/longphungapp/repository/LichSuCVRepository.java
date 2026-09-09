package com.example.longphungapp.repository;

import com.example.longphungapp.dto.TongHopKpiDto;
import com.example.longphungapp.entity.DonHang;
import com.example.longphungapp.entity.LichSuCV;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
@Repository
public interface LichSuCVRepository extends JpaRepository<LichSuCV, Long> {
    List<LichSuCV> findByNhanVien_Id(String id);

    List<LichSuCV> findByNhanVien_IdAndNgayHoanThanhBetween(String id, Date ngayHoanThanhStart, Date ngayHoanThanhEnd);

    List<LichSuCV> findByNhanVien_IdAndNgayHoanThanh(String id, Date ngayHoanThanh);

    @Query("SELECT l FROM LichSuCV l WHERE l.nhanVien.id = ?1 AND FUNCTION('MONTH', l.ngayHoanThanh) = ?1 AND FUNCTION('YEAR', l.ngayHoanThanh) = ?2")
    List<LichSuCV> findByMonthAndYear(String maNV, int month, int year);

    List<LichSuCV> findByCongViecCT_DonHangCT_DonHang(DonHang donHang);



    LichSuCV findByCongViecCT_Id(Long id);

    List<LichSuCV> findByCongViecCT_DonHangCT_Id(Long id);

    List<LichSuCV> findByNgayTaoBetween(LocalDateTime ngayTaoStart, LocalDateTime ngayTaoEnd);

    List<LichSuCV> findByNgayTaoGreaterThanEqualAndNgayTaoLessThan(LocalDateTime start, LocalDateTime end);

    @Query("""
    select l
    from LichSuCV l
    where l.ngayTao >= :start
      and l.ngayTao <= :end
      and l.id > :lastId
    order by l.id asc
""")
    List<LichSuCV> findBacklog(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("lastId") Long lastId,
            Pageable pageable
    );

    @Query("""
    SELECT
        l.nhanVien.id,
        cv.congDoan.id,
        COUNT(cv.id),
        COALESCE(SUM(l.kpi), 0)
    FROM LichSuCV l
    JOIN l.congViecCT cv
    WHERE l.nhanVien.id IN :employeeIds
      AND l.ngayHoanThanh = :ngay
    GROUP BY
        l.nhanVien.id,
        cv.congDoan.id
    """)
    List<Object[]> findKpiNhanVienCongDoan(
            @Param("employeeIds") List<String> employeeIds,
            @Param("ngay") Date ngay
    );

    @Query("""
    select
        l.nhanVien,
        count(l),
        coalesce(sum(l.kpi), 0)
    from LichSuCV l
    where l.nhanVien.id in :ids
      and l.ngayHoanThanh >= :fromDate
    group by l.nhanVien
""")
    List<Object[]> findKpiRaw(
            @Param("ids") List<String> ids,
            @Param("fromDate") Date fromDate
    );


}