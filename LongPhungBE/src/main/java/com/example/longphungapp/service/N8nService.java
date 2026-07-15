package com.example.longphungapp.service;

import com.example.longphungapp.dto.DataChamCong;
import com.example.longphungapp.dto.DonHangSheetDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class N8nService {


    private final RestTemplate restTemplate;

    @Async
    public void guiN8n(List<DataChamCong> list){

        try {
            restTemplate.postForObject(
                    "https://n8n.longlanquyphung.info.vn/webhook/update-cc",
                    list,
                    String.class
            );
        } catch (Exception e) {
            // ❗ không throw để tránh ảnh hưởng flow chính
            log.error("Gửi n8n thất bại", e);
        }

    }

    @Async
    public void thongBaoDuyetDon(DonHangSheetDto dto){

        try {
            restTemplate.postForObject(
                    "https://n8n.longlanquyphung.info.vn/webhook/thong-bao-duyet-bill",
                    dto,
                    String.class
            );
        } catch (Exception e) {
            // ❗ không throw để tránh ảnh hưởng flow chính
            log.error("Gửi n8n thất bại", e);
        }

    }

    @Async
    public void chamCongDuyetDon(DonHangSheetDto dto){

        try {
            restTemplate.postForObject(
                    "https://n8n.longlanquyphung.info.vn/webhook/cham-cong-duyet",
                    dto,
                    String.class
            );
        } catch (Exception e) {
            // ❗ không throw để tránh ảnh hưởng flow chính
            log.error("Gửi n8n thất bại", e);
        }

    }
}
