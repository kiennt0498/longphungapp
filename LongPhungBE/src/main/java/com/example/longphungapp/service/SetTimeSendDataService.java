package com.example.longphungapp.service;

import com.example.longphungapp.dto.ChamCongItemDto;
import com.example.longphungapp.dto.DataChamCong;
import com.example.longphungapp.entity.LichSuCV;
import com.example.longphungapp.repository.LichSuCVRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SetTimeSendDataService {

    private final LichSuCVRepository lichSuCVRepository;
    private final N8nService n8nService;

    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Ho_Chi_Minh")
    public void sendHourlyChamCong() {

        LocalDateTime end = LocalDateTime.now()
                .withSecond(0)
                .withNano(0);

        LocalDateTime start = end.minusMinutes(5);

        sendChamCong(start, end);
    }



    public void sendChamCong(
            LocalDateTime start,
            LocalDateTime end
    ) {

        List<LichSuCV> listCV =
                lichSuCVRepository.findByNgayTaoGreaterThanEqualAndNgayTaoLessThan(start, end);

        if (listCV.isEmpty()) {
            return;
        }

        Map<String, Set<ChamCongItemDto>> grouped =
                listCV.stream()
                        .filter(i ->
                                i.getCongViecCT() != null
                                        && i.getCongViecCT().getCongDoan() != null
                                        && i.getCongViecCT().getDonHangCT() != null
                                        && i.getCongViecCT().getDonHangCT().getDonHang() != null
                        )
                        .collect(Collectors.groupingBy(

                                i -> i.getCongViecCT()
                                        .getDonHangCT()
                                        .getDonHang()
                                        .getMaDonHang(),

                                Collectors.mapping(

                                        i -> new ChamCongItemDto(
                                                i.getCongViecCT()
                                                        .getCongDoan()
                                                        .getMaSheet(),

                                                i.getCongViecCT()
                                                        .getCongDoan()
                                                        .getTenCongDoan(),

                                                i.getNhanVien() != null
                                                        ? i.getNhanVien().getMaCC()
                                                        : null
                                        ),

                                        Collectors.toSet()
                                )
                        ));

        List<DataChamCong> listSendData =
                grouped.entrySet()
                        .stream()
                        .map(entry -> new DataChamCong(
                                entry.getKey(),
                                new ArrayList<>(entry.getValue())
                        ))
                        .toList();

                log.info("gui cham cong: " + listSendData.size());


//      try {
//
//          // mapping data
//          n8nService.guiN8n(listSendData);
//
//            log.info("Send cham cong success");
//
//        } catch (Exception e) {
//
//            log.error(
//                    "Send cham cong failed from {} to {}",
//                    start,
//                    end,
//                    e
//            );
//        }
    }


//    private static final int BATCH_SIZE = 150;
//
//    private static final LocalDateTime BACKLOG_START =
//            LocalDateTime.of(2026, 6, 30, 23, 0);
//
//    private static final LocalDateTime BACKLOG_END =
//            LocalDateTime.of(2026, 7, 2, 0, 0);
//
//    // Nếu biết ID bắt đầu thì set luôn để tối ưu
//    private Long lastId = 30848L;
//
//    private volatile boolean running = false;
//
//    private boolean backlogFinished = false;
//
//    @Scheduled(
//            cron = "0 */10 * * * *",
//            zone = "Asia/Ho_Chi_Minh"
//    )
//    public void sendBacklogChamCong() {
//
//        if (backlogFinished) {
//            return;
//        }
//
//        if (running) {
//            log.warn("Backlog job đang chạy, bỏ qua lần này");
//            return;
//        }
//
//        running = true;
//
//        Pageable pageable = PageRequest.of(0, 150);
//
//        try {
//
//            List<LichSuCV> listCV =
//                    lichSuCVRepository.findBacklog(
//                            BACKLOG_START,
//                            BACKLOG_END,
//                            lastId,
//                            pageable
//                    );
//
//            if (listCV.isEmpty()) {
//
//                backlogFinished = true;
//
//                log.info("Đã gửi hết backlog");
//
//                return;
//            }
//
//            List<DataChamCong> listSendData =
//                    buildDataChamCong(listCV);
//
//            n8nService.guiN8n(listSendData);
//
//            lastId =
//                    listCV.get(listCV.size() - 1)
//                            .getId();
//
//            log.info(
//                    "Đã gửi {} records, lastId={}",
//                    listCV.size(),
//                    lastId
//            );
//
//        } catch (Exception e) {
//
//            log.error(
//                    "Lỗi gửi backlog chấm công",
//                    e
//            );
//
//        } finally {
//
//            running = false;
//        }
//    }
//
//    private List<DataChamCong> buildDataChamCong(
//            List<LichSuCV> listCV
//    ) {
//
//        Map<String, Set<ChamCongItemDto>> grouped =
//                listCV.stream()
//                        .filter(i ->
//                                i.getCongViecCT() != null
//                                        && i.getCongViecCT().getCongDoan() != null
//                                        && i.getCongViecCT().getDonHangCT() != null
//                                        && i.getCongViecCT().getDonHangCT().getDonHang() != null
//                        )
//                        .collect(Collectors.groupingBy(
//
//                                i -> i.getCongViecCT()
//                                        .getDonHangCT()
//                                        .getDonHang()
//                                        .getMaDonHang(),
//
//                                Collectors.mapping(
//
//                                        i -> new ChamCongItemDto(
//                                                i.getCongViecCT()
//                                                        .getCongDoan()
//                                                        .getMaSheet(),
//
//                                                i.getCongViecCT()
//                                                        .getCongDoan()
//                                                        .getTenCongDoan(),
//
//                                                i.getNhanVien() != null
//                                                        ? i.getNhanVien().getMaCC()
//                                                        : null
//                                        ),
//
//                                        Collectors.toSet()
//                                )
//                        ));
//
//        return grouped.entrySet()
//                .stream()
//                .map(entry -> new DataChamCong(
//                        entry.getKey(),
//                        new ArrayList<>(entry.getValue())
//                ))
//                .toList();
//    }

}
