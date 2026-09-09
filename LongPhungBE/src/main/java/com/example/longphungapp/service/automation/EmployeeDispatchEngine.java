package com.example.longphungapp.service.automation;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.component.OnlineEmployeeManager;
import com.example.longphungapp.dto.EmployeeDispatchCandidate;
import com.example.longphungapp.dto.TongHopKpiDto;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.LichSuCVRepository;
import com.example.longphungapp.repository.NhanVienCongDoanRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeDispatchEngine {
    private final NhanVienRepository nhanVienRepository;
    private final OnlineEmployeeManager onlineEmployeeManager;
    private final LichSuCVRepository lichSuCVRepository;
    private final NhanVienCongDoanRepository nhanVienCongDoanRepository;


    public NhanVien getNhanVienByDispatch(Integer congDoanId) {

        var nhanVienList = nhanVienRepository
                .findByNhanVienCongDoans_CongDoan_IdAndTrangThai(
                        congDoanId,
                        TrangThai.CHO_NHAN_DON
                );


        if (nhanVienList.isEmpty()) {
            log.info("Không có nhân viên ranh roi");
            return null;
        }

        var onlineNhanVien = nhanVienList.stream()
                .filter(nv -> onlineEmployeeManager.isOnline(nv.getId()))
                .toList();

        if (onlineNhanVien.isEmpty()) {
            log.info("Không có nhân viên ranh roi");
            return null;
        }

        var listId = onlineNhanVien.stream()
                .map(NhanVien::getId)
                .toList();

        List<TongHopKpiDto> listKpi = lichSuCVRepository.findKpiRaw(listId, Date.valueOf("2026-07-01"))
                .stream()
                .map(r -> new TongHopKpiDto(
                        (NhanVien) r[0],
                        ((Long) r[1]),
                        ( (BigDecimal) r[2])
                ))
                .toList();

        Map<String, TongHopKpiDto> kpiMap = listKpi.stream()
                .collect(Collectors.toMap(
                        i -> i.getNhanVien().getId(),
                        Function.identity()
                ));

        return onlineNhanVien.stream().map(nv -> toCandidate(nv,kpiMap))
                .min(DISPATCH_COMPARATOR)
                .orElseThrow(() -> new BadReqException("khong co nhan vien phu hop")).getNhanVien();
    }

    private static final Comparator<EmployeeDispatchCandidate> DISPATCH_COMPARATOR =
            Comparator
                    .comparing(EmployeeDispatchCandidate::getTodayKpi,
                            Comparator.nullsFirst(BigDecimal::compareTo))
                    .thenComparing(EmployeeDispatchCandidate::getTodayJobs,
                            Comparator.nullsFirst(Long::compareTo))
                    .thenComparing(EmployeeDispatchCandidate::getLastAssignedTime,
                            Comparator.nullsFirst(LocalDateTime::compareTo))
                    .thenComparing(EmployeeDispatchCandidate::getLastFinishTime,
                            Comparator.nullsFirst(LocalDateTime::compareTo))
                    .thenComparing(c -> c.getNhanVien().getId());

    private EmployeeDispatchCandidate toCandidate(
            NhanVien nv,
            Map<String, TongHopKpiDto> kpiMap) {

        TongHopKpiDto tongHop = kpiMap.get(nv.getId());

        EmployeeDispatchCandidate candidate = new EmployeeDispatchCandidate();
        candidate.setNhanVien(nv);
        candidate.setTodayJobs(tongHop == null ? 0 : tongHop.getJobs());
        candidate.setTodayKpi(tongHop == null ? BigDecimal.ZERO : tongHop.getTodayKpi());
        candidate.setLastAssignedTime(nv.getLastAssignedTime());
        candidate.setLastFinishTime(nv.getLastFinishTime());

        return candidate;
    }
}
