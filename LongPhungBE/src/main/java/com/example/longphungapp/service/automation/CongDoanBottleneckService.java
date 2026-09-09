package com.example.longphungapp.service.automation;

import com.example.longphungapp.component.OnlineEmployeeManager;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.entity.NhanVienCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CongDoanBottleneckService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal ONE_HUNDRED =
            BigDecimal.valueOf(100);

    /**
     * Một người xử lý 10 job chờ
     * sẽ đạt LoadScore = 100.
     *
     * Có thể tune sau khi test thực tế.
     */
    private static final BigDecimal MAX_LOAD_PER_EMPLOYEE =
            BigDecimal.TEN;

    /**
     * Trọng số:
     *
     * Scarcity = 40%
     * Load     = 60%
     */
    private static final BigDecimal SCARCITY_WEIGHT =
            BigDecimal.valueOf(0.40);

    private static final BigDecimal LOAD_WEIGHT =
            BigDecimal.valueOf(0.60);

    /**
     * Người duy nhất có thể xử lý công đoạn.
     */
    private static final BigDecimal EXCLUSIVE_BONUS =
            BigDecimal.valueOf(20);


    private final NhanVienRepository nhanVienRepository;
    private final CongViecCTRepository congViecCTRepository;
    private final OnlineEmployeeManager onlineEmployeeManager;


    /**
     * Tính bottleneck cho danh sách công đoạn.
     *
     * Tất cả dữ liệu được lấy một lần,
     * sau đó tính toán trong RAM.
     */
    @Transactional(readOnly = true)
    public Map<Integer, BottleneckContext> calculate(
            List<Integer> congDoanIds
    ) {

        if (congDoanIds == null ||
                congDoanIds.isEmpty()) {

            return Map.of();
        }

        /*
         * ==========================================
         * 1. Lấy TOÀN BỘ nhân viên đang online
         *    và đang rảnh.
         * ==========================================
         */
        List<NhanVien> onlineEmployees =
                nhanVienRepository
                        .findByTrangThai(
                                TrangThai.CHO_NHAN_DON
                        )
                        .stream()
                        .filter(nv ->
                                onlineEmployeeManager.isOnline(
                                        nv.getId()
                                )
                        )
                        .toList();

        int totalOnline =
                onlineEmployees.size();


        /*
         * ==========================================
         * 2. Lấy nhân viên đủ khả năng
         *    cho các công đoạn cần xét.
         *
         *    1 query.
         * ==========================================
         */
        List<NhanVien> qualifiedEmployees =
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
                        .toList();


        /*
         * ==========================================
         * 3. Đếm qualified online theo công đoạn.
         * ==========================================
         */
        Map<Integer, Set<String>> employeeIdsByCongDoan =
                new HashMap<>();

        for (NhanVien nv : qualifiedEmployees) {

            nv.getNhanVienCongDoans()
                    .stream()
                    .filter(NhanVienCongDoan::getActive)
                    .map(nvc ->
                            nvc.getCongDoan().getId()
                    )
                    .filter(congDoanIds::contains)
                    .forEach(congDoanId ->
                            employeeIdsByCongDoan
                                    .computeIfAbsent(
                                            congDoanId,
                                            key -> new HashSet<>()
                                    )
                                    .add(nv.getId())
                    );
        }


        /*
         * ==========================================
         * 4. Đếm Job đang CHO_NHAN_DON
         *    theo công đoạn.
         *
         *    1 query.
         * ==========================================
         */
        Map<Integer, Long> waitingJobsByCongDoan =
                congViecCTRepository
                        .countWaitingJobsByCongDoan(
                                congDoanIds,
                                TrangThai.CHO_NHAN_DON
                        )
                        .stream()
                        .collect(
                                Collectors.toMap(
                                        row ->
                                                ((Number) row[0])
                                                        .intValue(),

                                        row ->
                                                ((Number) row[1])
                                                        .longValue()
                                )
                        );


        /*
         * ==========================================
         * 5. Tạo BottleneckContext
         * ==========================================
         */
        Map<Integer, BottleneckContext> result =
                new HashMap<>();

        for (Integer congDoanId : congDoanIds) {

            Set<String> qualifiedIds =
                    employeeIdsByCongDoan.getOrDefault(
                            congDoanId,
                            Set.of()
                    );

            int qualifiedOnline =
                    qualifiedIds.size();

            long waitingJobs =
                    waitingJobsByCongDoan.getOrDefault(
                            congDoanId,
                            0L
                    );

            /*
             * ======================================
             * Scarcity
             * ======================================
             *
             * Ví dụ:
             *
             * 5 online
             * 3 người làm được
             *
             * = 100 × (1 - 3/5)
             * = 40
             */
            BigDecimal scarcityScore =
                    calculateScarcityScore(
                            qualifiedOnline,
                            totalOnline
                    );


            /*
             * ======================================
             * Load
             * ======================================
             *
             * waitingJobs / qualifiedOnline
             */
            BigDecimal loadPerEmployee =
                    qualifiedOnline == 0
                            ? BigDecimal.ZERO
                            : BigDecimal.valueOf(
                            waitingJobs
                    ).divide(
                            BigDecimal.valueOf(
                                    qualifiedOnline
                            ),
                            4,
                            RoundingMode.HALF_UP
                    );

            BigDecimal loadScore =
                    calculateLoadScore(
                            loadPerEmployee
                    );


            /*
             * ======================================
             * Exclusive
             * ======================================
             *
             * Chỉ 1 người làm được.
             */
            BigDecimal exclusiveBonus =
                    qualifiedOnline == 1 &&
                            waitingJobs > 0
                            ? EXCLUSIVE_BONUS
                            : ZERO;


            /*
             * ======================================
             * Bottleneck Score
             * ======================================
             */
            BigDecimal bottleneckScore =
                    scarcityScore
                            .multiply(SCARCITY_WEIGHT)
                            .add(
                                    loadScore
                                            .multiply(
                                                    LOAD_WEIGHT
                                            )
                            )
                            .add(exclusiveBonus);

            bottleneckScore =
                    clamp(
                            bottleneckScore
                    );

            BottleneckContext context =
                    new BottleneckContext(
                            congDoanId,
                            qualifiedOnline,
                            totalOnline,
                            waitingJobs,
                            loadPerEmployee,
                            scarcityScore,
                            loadScore,
                            exclusiveBonus,
                            bottleneckScore
                    );

            result.put(
                    congDoanId,
                    context
            );


            log.info(
                    """
                    Bottleneck | congDoan={} |
                    qualified={} |
                    totalOnline={} |
                    waitingJobs={} |
                    loadPerEmployee={} |
                    scarcity={} |
                    loadScore={} |
                    exclusiveBonus={} |
                    bottleneck={}
                    """,
                    congDoanId,
                    qualifiedOnline,
                    totalOnline,
                    waitingJobs,
                    loadPerEmployee,
                    scarcityScore,
                    loadScore,
                    exclusiveBonus,
                    bottleneckScore
            );
        }

        return result;
    }


    /**
     * Skill Scarcity.
     *
     * 5 online / 1 qualified -> 80
     * 5 online / 2 qualified -> 60
     * 5 online / 3 qualified -> 40
     * 5 online / 4 qualified -> 20
     * 5 online / 5 qualified -> 0
     */
    private BigDecimal calculateScarcityScore(
            int qualifiedOnline,
            int totalOnline
    ) {

        if (totalOnline <= 0) {
            return ZERO;
        }

        if (qualifiedOnline <= 0) {
            return ONE_HUNDRED;
        }

        BigDecimal ratio =
                BigDecimal.valueOf(
                        qualifiedOnline
                ).divide(
                        BigDecimal.valueOf(
                                totalOnline
                        ),
                        6,
                        RoundingMode.HALF_UP
                );

        return ONE_HUNDRED
                .multiply(
                        BigDecimal.ONE.subtract(ratio)
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }


    /**
     * LoadScore.
     *
     * 0 job/người  -> 0
     * 5 job/người  -> 50
     * 10 job/người -> 100
     * >=10         -> 100
     */
    private BigDecimal calculateLoadScore(
            BigDecimal loadPerEmployee
    ) {

        if (loadPerEmployee == null ||
                loadPerEmployee.compareTo(ZERO) <= 0) {

            return ZERO;
        }

        BigDecimal score =
                loadPerEmployee
                        .multiply(ONE_HUNDRED)
                        .divide(
                                MAX_LOAD_PER_EMPLOYEE,
                                4,
                                RoundingMode.HALF_UP
                        );

        return clamp(score);
    }


    /**
     * Giới hạn 0 -> 100.
     */
    private BigDecimal clamp(
            BigDecimal value
    ) {

        if (value == null) {
            return ZERO;
        }

        return value
                .max(ZERO)
                .min(ONE_HUNDRED)
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }


    public record BottleneckContext(

            Integer congDoanId,

            int qualifiedOnline,

            int totalOnline,

            long waitingJobs,

            BigDecimal loadPerEmployee,

            BigDecimal scarcityScore,

            BigDecimal loadScore,

            BigDecimal exclusiveBonus,

            BigDecimal bottleneckScore

    ) {
    }
}