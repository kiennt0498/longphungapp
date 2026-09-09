package com.example.longphungapp.repository;

import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.DonHangCT;
import com.example.longphungapp.fileEnum.TrangThai;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonHangCTRepository extends JpaRepository<DonHangCT, Long> {

    List<DonHangCT> findByDonHang_Id(Long id);

    List<DonHangCT> findByDonHang_MaDonHang(String maDonHang);

    DonHangCT findByImages_TenTep(String tenTep);

    List<DonHangCT> findByDonHang_NhanVien_IdAndTrangThai(String id, TrangThai trangThai);



    @Query("select dh.sanPham.tenSP, sum(dh.soLuong), sum(dh.donGia * dh.soLuong)," +
            "sum(dh.giaGoc * dh.soLuong), sum((dh.donGia - dh.giaGoc) * dh.soLuong) " +
            "from DonHangCT dh group by dh.sanPham")
    List<Object[]> getBaoCaoSP();

    @Modifying
    @Query("UPDATE DonHangCT d SET d.images.id = :imageId WHERE d.id = :id")
    void updateImageId(@Param("id") Long id, @Param("imageId") Long imageId);

    @Query("""
    SELECT dct
    FROM DonHangCT dct
    JOIN PhanPhoiDonHang pp ON dct.donHang = pp.donHang
    WHERE dct.trangThai = 'CHO_XAC_NHAN_CHIA'
      AND pp.khu.id = :khuId
      AND pp.xuong.id = :xuongId
    """)
    List<DonHangCT> findDonHangCTCanChiaByKhuXuong(Integer khuId, Integer xuongId);

    @Query("""
    select distinct dhct from DonHangCT dhct
    join fetch dhct.donHang dh
    join fetch dhct.quyTrinh qt
    join fetch qt.quyTrinhCongDoans qcd
    join fetch qcd.congDoan cd
    where dh.maDonHang = :maDon
""")
    Optional<DonHangCT> findFullByMaDon(@Param("maDon") String maDon);

    @Query("""
    select ct
    from DonHangCT ct
    join ct.donHang dh
    where lower(dh.maDonHang)
          like lower(concat(:maDonHang, '%'))
""")
    List<DonHangCT> findByMaDonHang(@Param("maDonHang") String maDonHang);

    List<DonHangCT> findByDonHang_MaDonHangLike(String maDonHang);

    Page<DonHangCT> findByDonHang_NhanVien_IdAndDonHang_NgayChotDonBetween(String id, LocalDateTime ngayChotDonStart, LocalDateTime ngayChotDonEnd, Pageable pageable);

    Page<DonHangCT> findByDonHang_NgayChotDonBetween(LocalDateTime ngayChotDonStart, LocalDateTime ngayChotDonEnd, Pageable pageable);



    @Query("""
select distinct dhct
from DonHangCT dhct
join CongViecCT cv on cv.donHangCT.id = dhct.id
where dhct.trangThai in :trangThais
and (
    :congDoanId is null
    or (
        cv.congDoan.id = :congDoanId
        and cv.trangThai <> 'DA_GIAO'
    )
)
  and (
        :maNhanVien is null
        or (
            cv.nhanVien.id = :maNhanVien
            and cv.trangThai <> "DA_GIAO"
        )
      )
order by dhct.ngayUpdate asc
""")
    Page<DonHangCT> searchAllJobs(
            @Param("trangThais") Collection<TrangThai> trangThais,
            @Param("congDoanId") Integer congDoanId,
            @Param("maNhanVien") String maNhanVien,
            Pageable pageable
    );

    Page<DonHangCT> findByDonHang_NhanVien_IdAndDonHang_NgayChotDonBetweenOrderByDonHang_NgayChotDonDesc(String id, LocalDateTime ngayChotDonStart, LocalDateTime ngayChotDonEnd, Pageable pageable);

    List<DonHangCT> findByDonHang_NhanVien_IdAndDonHang_TrangThaiOrderByDonHang_NgayChotDonDesc(String id, TrangThai trangThai);

    Page<DonHangCT> findByDonHang_NgayChotDonBetweenOrderByDonHang_NgayChotDonDesc(LocalDateTime ngayChotDonStart, LocalDateTime ngayChotDonEnd, Pageable pageable);
}