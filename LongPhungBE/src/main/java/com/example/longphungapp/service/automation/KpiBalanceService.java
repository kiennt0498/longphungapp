package com.example.longphungapp.service.automation;

import com.example.longphungapp.component.OnlineEmployeeManager;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.entity.NhanVienCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.LichSuCVRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KpiBalanceService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal ONE_HUNDRED =
            BigDecimal.valueOf(100);

    private final NhanVienRepository nhanVienRepository;
    private final OnlineEmployeeManager onlineEmployeeManager;
    private final LichSuCVRepository lichSuCVRepository;


    /**
     * Tính KPI Balance cho nhân viên đang nextJob.
     *
     * KPI được tính riêng theo từng công đoạn.
     *
     * Ví dụ:
     *
     * NV01:
     *   Dán logo -> KPI 120
     *   Laser    -> KPI 80
     *
     * Và average cũng được tính riêng:
     *
     *   Dán logo -> AVG 100
     *   Laser    -> AVG 60
     */
    @Transactional(readOnly = true)
    public KpiBalanceResult calculate(String maNV) {

        NhanVien nhanVien =
                nhanVienRepository.findById(maNV)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "NhanVien not found: " + maNV
                                )
                        );

        /*
         * Các công đoạn nhân viên có thể làm.
         */
        List<Integer> congDoanIds =
                nhanVien.getNhanVienCongDoans()
                        .stream()
                        .filter(NhanVienCongDoan::getActive)
                        .map(item ->
                                item.getCongDoan().getId()
                        )
                        .distinct()
                        .toList();

        if (congDoanIds.isEmpty()) {

            return KpiBalanceResult.empty(
                    maNV
            );
        }

        /*
         * Lấy toàn bộ nhân viên online
         * thuộc những công đoạn mà NV hiện tại có thể làm.
         *
         * Không query từng công đoạn.
         */
        List<NhanVien> relatedEmployees =
                nhanVienRepository
                        .findByNhanVienCongDoans_CongDoan_IdInAndTrangThai(
                                congDoanIds,
                                TrangThai.CHO_NHAN_DON
                        )
                        .stream()
                        .filter(nv ->
                                onlineEmployeeManager.isOnline(
                                        nv.getId()
                                )
                        )
                        .distinct()
                        .toList();

        if (relatedEmployees.isEmpty()) {

            return KpiBalanceResult.empty(
                    maNV
            );
        }

        /*
         * Lấy toàn bộ employee ID một lần.
         */
        List<String> employeeIds =
                relatedEmployees.stream()
                        .map(NhanVien::getId)
                        .distinct()
                        .toList();

        /*
         * Query KPI một lần.
         *
         * Kết quả:
         *
         * maNV
         * congDoanId
         * jobs
         * kpi
         */
        List<Object[]> rows =
                lichSuCVRepository.findKpiNhanVienCongDoan(
                        employeeIds,
                        Date.valueOf(
                                LocalDate.now()
                        )
                );

        /*
         * Group:
         *
         * congDoanId
         *      ↓
         * List employee KPI
         */
        Map<Integer, List<EmployeeCongDoanKpi>> kpiByCongDoan =
                rows.stream()
                        .map(row ->
                                new EmployeeCongDoanKpi(
                                        (String) row[0],
                                        (Integer) row[1],
                                        ((Number) row[2]).longValue(),
                                        row[3] == null
                                                ? ZERO
                                                : (BigDecimal) row[3]
                                )
                        )
                        .collect(
                                Collectors.groupingBy(
                                        EmployeeCongDoanKpi::congDoanId
                                )
                        );

        /*
         * Tạo context cho từng công đoạn.
         */
        Map<Integer, CongDoanKpiContext> contextMap =
                new HashMap<>();

        for (Integer congDoanId : congDoanIds) {

            List<NhanVien> employees =
                    relatedEmployees.stream()
                            .filter(nv ->
                                    nv.getNhanVienCongDoans()
                                            .stream()
                                            .anyMatch(
                                                    nvc ->
                                                            nvc.getActive()
                                                                    && nvc.getCongDoan()
                                                                    .getId()
                                                                    .equals(congDoanId)
                                            )
                            )
                            .toList();

            if (employees.isEmpty()) {
                continue;
            }

            List<EmployeeCongDoanKpi> kpis =
                    kpiByCongDoan.getOrDefault(
                            congDoanId,
                            List.of()
                    );

            /*
             * Tổng KPI của tất cả NV online
             * thuộc công đoạn.
             *
             * NV không có record KPI
             * => KPI = 0.
             */
            BigDecimal totalKpi =
                    employees.stream()
                            .map(nv ->
                                    kpis.stream()
                                            .filter(k ->
                                                    k.maNV()
                                                            .equals(nv.getId())
                                            )
                                            .map(
                                                    EmployeeCongDoanKpi::kpi
                                            )
                                            .findFirst()
                                            .orElse(ZERO)
                            )
                            .reduce(
                                    ZERO,
                                    BigDecimal::add
                            );

            /*
             * KPI trung bình công đoạn.
             */
            BigDecimal averageKpi =
                    totalKpi.divide(
                            BigDecimal.valueOf(
                                    employees.size()
                            ),
                            4,
                            RoundingMode.HALF_UP
                    );

            /*
             * KPI của chính NV đang nextJob.
             */
            BigDecimal employeeKpi =
                    kpis.stream()
                            .filter(k ->
                                    k.maNV().equals(maNV)
                            )
                            .map(
                                    EmployeeCongDoanKpi::kpi
                            )
                            .findFirst()
                            .orElse(ZERO);

            BigDecimal deviation =
                    employeeKpi.subtract(
                            averageKpi
                    );

            contextMap.put(
                    congDoanId,
                    new CongDoanKpiContext(
                            employeeKpi,
                            averageKpi,
                            deviation,
                            employees.size()
                    )
            );
        }

        log.info(
                "KPI Balance calculated | NV={} | congDoans={}",
                maNV,
                contextMap
        );

        return new KpiBalanceResult(
                maNV,
                contextMap
        );
    }


    /**
     * KPI Balance của Job.
     *
     * Công thức:
     *
     * employeeDeviation =
     *      employeeKpi - averageKpi
     *
     * jobDeviation =
     *      jobKpi - averageKpi
     *
     * balance =
     *      employeeDeviation × jobDeviation
     *
     * balance < 0:
     *      Job giúp cân bằng KPI
     *
     * balance > 0:
     *      Job làm lệch KPI thêm
     */
    public BigDecimal calculateJobBalanceScore(
            BigDecimal employeeKpi,
            BigDecimal averageKpi,
            BigDecimal jobKpi
    ) {

        if (employeeKpi == null) {
            employeeKpi = ZERO;
        }

        if (averageKpi == null ||
                averageKpi.compareTo(ZERO) == 0) {
            return ZERO;
        }

        if (jobKpi == null) {
            jobKpi = ZERO;
        }

        BigDecimal employeeDeviation =
                employeeKpi.subtract(
                        averageKpi
                );

        BigDecimal jobDeviation =
                jobKpi.subtract(
                        averageKpi
                );

        BigDecimal balance =
                employeeDeviation.multiply(
                        jobDeviation
                );

        /*
         * Đảo dấu:
         *
         * âm -> tốt
         * dương -> xấu
         */
        return balance
                .negate()
                .divide(
                        averageKpi.multiply(
                                averageKpi
                        ),
                        6,
                        RoundingMode.HALF_UP
                )
                .multiply(
                        ONE_HUNDRED
                );
    }


    public record EmployeeCongDoanKpi(
            String maNV,
            Integer congDoanId,
            Long jobs,
            BigDecimal kpi
    ) {
    }


    public record CongDoanKpiContext(
            BigDecimal employeeKpi,
            BigDecimal averageKpi,
            BigDecimal employeeDeviation,
            int onlineEmployees
    ) {
    }


    public record KpiBalanceResult(
            String maNV,
            Map<Integer, CongDoanKpiContext> byCongDoan
    ) {

        public CongDoanKpiContext get(
                Integer congDoanId
        ) {

            return byCongDoan.getOrDefault(
                    congDoanId,
                    new CongDoanKpiContext(
                            ZERO,
                            ZERO,
                            ZERO,
                            0
                    )
            );
        }

        public static KpiBalanceResult empty(
                String maNV
        ) {

            return new KpiBalanceResult(
                    maNV,
                    Map.of()
            );
        }
    }
}