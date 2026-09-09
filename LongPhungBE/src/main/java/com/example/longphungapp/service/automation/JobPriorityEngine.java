package com.example.longphungapp.service.automation;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.entity.NhanVienCongDoan;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
@Slf4j
@Service
@RequiredArgsConstructor
public class JobPriorityEngine {
    private final CongViecCTRepository congViecCTRepository;
    private final NhanVienRepository nhanVienRepository;
    private final DispatchBlacklistService blacklistService;
    private final KpiBalanceService kpiBalanceService;

    public List<CongViecCT> getCongViecByDiemUuTien() {
        return congViecCTRepository.findByTrangThaiOrderByDiemUuTienDescNgayTaoAsc(TrangThai.CHO_NHAN_DON);
    }
    @Transactional(readOnly = true)
    public CongViecCT getCongViecByNhanVien(String id) {

        var nhanVien = nhanVienRepository.findById(id)
                .orElseThrow(() -> new BadReqException("NhanVien not found"));

        var congDoans = nhanVien.getNhanVienCongDoans().stream()
                .filter(NhanVienCongDoan::getActive)
                .map(i -> i.getCongDoan().getId())
                .toList();

        if (congDoans.isEmpty()) {
            return null;
        }

        Set<Long> blacklist = blacklistService.getListCVBlackList(id);

        return congViecCTRepository
                .findTop20ByCongDoan_IdInAndTrangThaiOrderByDiemUuTienDescNgayTaoAsc(
                        congDoans,
                        TrangThai.CHO_NHAN_DON
                )
                .stream()
                .filter(job -> !blacklist.contains(job.getId()))
                .findFirst()
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<CongViecCT> getCongViecChiDinhByNhanVien(String id) {

        var nhanVien = nhanVienRepository.findById(id)
                .orElseThrow(() -> new BadReqException("NhanVien not found"));

        var congDoans = nhanVien.getNhanVienCongDoans().stream()
                .filter(NhanVienCongDoan::getActive)
                .filter(i -> i.getCongDoan().getLoaiCongDoan() == LoaiCongDoan.CHI_DINH)
                .map(i -> i.getCongDoan().getId())
                .toList();

        if (congDoans.isEmpty()) {
            return List.of();
        }

        var listCV = congViecCTRepository.findByCongDoan_IdInAndTrangThaiOrderByNgayTaoDesc(congDoans, TrangThai.CHO_NHAN_DON);

        return listCV;
    }

    @Transactional(readOnly = true)
    public CongViecCT getNextCongViecByNhanVien(
            String id,
            KpiBalanceService.KpiBalanceResult kpiBalance
    ) {

        var nhanVien = nhanVienRepository.findById(id)
                .orElseThrow(() ->
                        new BadReqException("NhanVien not found")
                );

        var congDoans = nhanVien.getNhanVienCongDoans()
                .stream()
                .filter(NhanVienCongDoan::getActive)
                .map(i -> i.getCongDoan().getId())
                .toList();

        if (congDoans.isEmpty()) {
            return null;
        }

        Set<Long> blacklist =
                blacklistService.getListCVBlackList(id);

        /*
         * Lấy candidate rộng hơn trước khi chấm điểm.
         *
         * Khuyến nghị Top100 thay vì Top20.
         */
        List<CongViecCT> jobs =
                congViecCTRepository
                        .findByCongDoan_IdInAndTrangThaiOrderByDiemUuTienDescNgayTaoAsc(
                                congDoans,
                                TrangThai.CHO_NHAN_DON
                        )
                        .stream()
                        .filter(job ->
                                !blacklist.contains(job.getId())
                        )
                        .toList();

        if (jobs.isEmpty()) {
            return null;
        }

        return selectBestJob(
                jobs,
                kpiBalance
        );
    }



    private BigDecimal calculateFinalScore(
            CongViecCT job,
            KpiBalanceService.KpiBalanceResult kpiBalance
    ) {

        /*
         * ==========================
         * 1. Priority Score
         * ==========================
         *
         * diemUuTien là Long.
         *
         * Chuẩn hóa về 0 -> 100.
         */
        BigDecimal priorityScore;

        if (job.getDiemUuTien() == null) {
            priorityScore = BigDecimal.ZERO;
        } else {
            priorityScore = BigDecimal.valueOf(
                    Math.max(0L, job.getDiemUuTien())
            ).min(BigDecimal.valueOf(100));
        }


        /*
         * ==========================
         * 2. Age Score
         * ==========================
         */
        BigDecimal ageScore =
                calculateAgeScore(job);


        /*
         * ==========================
         * 3. KPI Balance Score
         * ==========================
         */
        BigDecimal kpiBalanceScore = BigDecimal.ZERO;


        if (kpiBalance != null) {

            Integer congDoanId =
                    job.getCongDoan().getId();

            var context =
                    kpiBalance.get(congDoanId);

            kpiBalanceScore =
                    kpiBalanceService.calculateJobBalanceScore(
                            context.employeeKpi(),
                            context.averageKpi(),
                            job.getKpi()
                    );

            /*
             * KPI Balance có thể vượt quá
             * [-100, 100] nếu độ lệch lớn.
             *
             * Giới hạn để KPI không phá
             * Priority và Age.
             */
            kpiBalanceScore =
                    kpiBalanceScore
                            .max(BigDecimal.valueOf(-100))
                            .min(BigDecimal.valueOf(100));
        }


        /*
         * ==========================
         * 4. Final Score
         * ==========================
         *
         * Priority = 50%
         * Age      = 25%
         * KPI      = 25%
         */
        return priorityScore
                .multiply(BigDecimal.valueOf(0.50))
                .add(
                        ageScore.multiply(
                                BigDecimal.valueOf(0.25)
                        )
                )
                .add(
                        kpiBalanceScore.multiply(
                                BigDecimal.valueOf(0.25)
                        )
                );
    }

    private BigDecimal calculateAgeScore(
            CongViecCT job
    ) {

        if (job.getNgayTao() == null) {
            return BigDecimal.ZERO;
        }

        long ageDays;

        try {

            ageDays = java.time.Duration.between(
                    job.getNgayTao(),
                    java.time.LocalDateTime.now()
            ).toDays();

        } catch (Exception e) {

            log.warn(
                    "Không thể tính AgeScore | job={}",
                    job.getId(),
                    e
            );

            return BigDecimal.ZERO;
        }


        if (ageDays <= 0) {
            return BigDecimal.ZERO;
        }


        /*
         * ==========================
         * 0 -> 3 ngày
         * ==========================
         *
         * Tăng chậm.
         */
        if (ageDays <= 3) {

            return BigDecimal.valueOf(ageDays)
                    .multiply(
                            BigDecimal.valueOf(5)
                    );
        }


        /*
         * ==========================
         * 3 -> 7 ngày
         * ==========================
         *
         * Tăng nhanh hơn.
         */
        if (ageDays <= 7) {

            return BigDecimal.valueOf(15)
                    .add(
                            BigDecimal.valueOf(
                                    ageDays - 3
                            ).multiply(
                                    BigDecimal.valueOf(7.5)
                            )
                    );
        }


        /*
         * ==========================
         * 7 -> 10 ngày
         * ==========================
         *
         * Công việc bắt đầu đáng chú ý.
         */
        if (ageDays <= 10) {

            return BigDecimal.valueOf(45)
                    .add(
                            BigDecimal.valueOf(
                                    ageDays - 7
                            ).multiply(
                                    BigDecimal.TEN
                            )
                    );
        }


        /*
         * ==========================
         * 10 -> 30 ngày
         * ==========================
         *
         * Job đã vượt thời gian tồn tại
         * bình thường.
         */
        if (ageDays <= 30) {

            return BigDecimal.valueOf(75)
                    .add(
                            BigDecimal.valueOf(
                                    ageDays - 10
                            ).multiply(
                                    BigDecimal.valueOf(1.25)
                            )
                    );
        }


        /*
         * > 30 ngày:
         * đạt mức tối đa.
         */
        return BigDecimal.valueOf(100);
    }

    private CongViecCT selectBestJob(
            List<CongViecCT> jobs,
            KpiBalanceService.KpiBalanceResult kpiBalance
    ) {

        Comparator<CongViecCT> comparator =
                Comparator
                        /*
                         * 1. FinalScore cao nhất
                         */
                        .comparing(
                                (CongViecCT job) ->
                                        calculateFinalScore(
                                                job,
                                                kpiBalance
                                        )
                        )

                        /*
                         * 2. Nếu bằng điểm:
                         * Job cũ hơn được ưu tiên.
                         *
                         * Vì dùng max(),
                         * phải reverse ngày tạo.
                         */
                        .thenComparing(
                                CongViecCT::getNgayTao,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )
                        )

                        /*
                         * 3. Nếu vẫn bằng:
                         * ID nhỏ hơn trước.
                         */
                        .thenComparing(
                                CongViecCT::getId,
                                Comparator.reverseOrder()
                        );

        return jobs.stream()
                .max(comparator)
                .orElse(null);
    }

}
