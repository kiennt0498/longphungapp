package com.example.longphungapp.service.automation;

import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TinhDiemUuTienService {
    private final CongViecCTRepository congViecCTRepository;


    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Ho_Chi_Minh")
    @Transactional(rollbackFor = Exception.class)
    public void tinhDiemUuTien() {
        int soLuong = congViecCTRepository.tangDiemUuTien(TrangThai.CHO_NHAN_DON);
        log.info("Đã cộng điểm ưu tiên cho {} công việc", soLuong);
    }

}
