package com.example.longphungapp.service;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.MapperInterface;
import com.example.longphungapp.dto.NhanVienDto;
import com.example.longphungapp.dto.TraCuuRPDto;
import com.example.longphungapp.entity.*;
import com.example.longphungapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraCuuService {
    private final DonHangCTRepository donHangCTRepository;
    private final DonHangRepository donHangRepository;
    private final CongDoanRepository congDoanRepository;
    private final CongViecCTRepository congViecCTRepository;
    private final LichSuCVRepository lichSuCVRepository;
    private final QuyTrinhRepository quyTrinhRepository;
    private final QuyTrinhCongDoanRepository quyTrinhCongDoanRepository;

    @Transactional(readOnly = true)
    public List<DonHang> getDonHangTC(String maDonHang) {
        var list = donHangRepository.findByMaDonHangStartsWith(maDonHang);
        System.out.println("list side: " + list.size());
        return list;
    }

    @Transactional(readOnly = true)
    public List<TraCuuRPDto> getTraCuuDto(String maDon) {

        var dhct = donHangCTRepository.findFullByMaDon(maDon)
                .orElseThrow(() -> new BadReqException("Không tìm thấy đơn hàng"));

        var dhDto = MapperInterface.MAPPER.toDto(dhct.getDonHang());

        var cvList = congViecCTRepository.findByDonHangCT_Id(dhct.getId());
        var lsList = lichSuCVRepository.findByCongViecCT_DonHangCT_Id(dhct.getId());

        // 🔥 map nhanh hơn (không nested map phức tạp)
        Map<Integer, Set<NhanVienDto>> nhanVienByCD = new HashMap<>();

        // 👉 gom từ CV
        for (var cv : cvList) {
            var cdId = cv.getCongDoan().getId();
            addNV(nhanVienByCD, cdId, cv.getNhanVien());
        }

        // 👉 gom từ lịch sử
        for (var ls : lsList) {
            var cdId = ls.getCongViecCT().getCongDoan().getId();
            addNV(nhanVienByCD, cdId, ls.getNhanVien());
        }

        // 👉 lấy CV mới nhất theo công đoạn
        Map<Integer, CongViecCT> lastCVByCD = cvList.stream()
                .collect(Collectors.toMap(
                        cv -> cv.getCongDoan().getId(),
                        cv -> cv,
                        (a, b) -> a.getNgayTao().isAfter(b.getNgayTao()) ? a : b
                ));

        // 👉 build response
        return dhct.getQuyTrinh().getQuyTrinhCongDoans()
                .stream()
                .sorted(Comparator.comparing(QuyTrinhCongDoan::getThuTu))
                .map(qcd -> {

                    var dto = new TraCuuRPDto();
                    var cd = qcd.getCongDoan();
                    Integer cdId = cd.getId();

                    dto.setTenCongDoan(cd.getTenCongDoan());
                    dto.setThuTu(qcd.getThuTu());
                    dto.setDonHang(dhDto);

                    // nhân viên
                    dto.setNhanViens(
                            new ArrayList<>(nhanVienByCD.getOrDefault(cdId, Set.of()))
                    );

                    // trạng thái + time
                    var last = lastCVByCD.get(cdId);
                    if (last != null) {
                        dto.setTrangThai(last.getTrangThai());
                        dto.setBatDau(String.valueOf(last.getNgayTao()));
                        dto.setKetThuc(String.valueOf(last.getNgayGiao()));
                    }

                    return dto;
                })
                .toList();
    }

    private String formatTime(LocalDateTime time) {
        if (time == null) return null;
        return time.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private void addNV(Map<Integer, Set<NhanVienDto>> map, Integer cdId, NhanVien nv) {

        if (nv == null || nv.getTaiKhoan() == null) {
            return;
        }

        map.computeIfAbsent(cdId, k -> new HashSet<>());

        var dto = new NhanVienDto();
        dto.setHoTen(nv.getHoTen());
        dto.setSdt(nv.getTaiKhoan().getSdt());

        map.get(cdId).add(dto);
    }



}
