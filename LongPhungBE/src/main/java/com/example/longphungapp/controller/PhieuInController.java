package com.example.longphungapp.controller;

import com.example.longphungapp.dto.PhieuInDto;
import com.example.longphungapp.dto.PhieuResq;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.PhieuInService;
import com.example.longphungapp.service.WebSocketService;
import com.example.longphungapp.service.automation.DispatchCoordinator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Controller
@RequiredArgsConstructor
@RequestMapping("api/v1/phieu-in")
@CrossOrigin
public class PhieuInController {
    private final PhieuInService service;
    private final CongViecService congViecService;
    private final SimpMessagingTemplate messagingTemplate;
    private final DispatchCoordinator coordinator;
    private final WebSocketService webSocketService;

    @PostMapping("create")
    public ResponseEntity<?> createPhieu(@RequestBody PhieuInDto dto){
        var newPhieu = service.savePhieu(dto);
        var jobId =  congViecService.createFistJobs(newPhieu.getDonHangCT().getId());
        coordinator.dispatchForJob(jobId);

        return ResponseEntity.ok(newPhieu);
    }

    @GetMapping("loadphieu/{id}")
    public ResponseEntity<?> loadPhieu(@PathVariable Long id){
        return ResponseEntity.ok(service.findById(id));
    }





    @MessageMapping("/getListPhieuHT")
    public void getListPhieuHT(String maNV) {
        pushListPhieuHT(maNV);
    }

    @MessageMapping("/getListPhieuDaNhan")
    public void getListPhieuDaNhan(String maNV) {
        pushListPhieuNhan(maNV);
    }

    @MessageMapping("/setPhieuDaNhan")
    public void setPhieu(PhieuResq dto) {
        service.setPhieuDaNhan(dto);
        refreshPhieu(dto.getMaNV());
    }

    @MessageMapping("/setPhieuNhan")
    public void setPhieuNhan(PhieuResq dto) {
        service.setPhieuNhan(dto);
        refreshPhieu(dto.getMaNV());
    }

    @MessageMapping("/setDaIn")
    public void setPhieuHT(PhieuResq dto) {
        service.setPhieuHT(dto);
        refreshPhieu(dto.getMaNV());
    }

    // ================= Helper =================
    private void refreshPhieu(String maNV) {
        pushListPhieuNhan(maNV);
        pushListPhieuHT(maNV);
    }

    private void pushListPhieuNhan(String maNV) {
        var data = service.getListPhieuDaNhan(maNV);
        messagingTemplate.convertAndSend("/topic/phieu-in-nhan/" + maNV, data);
    }

    private void pushListPhieuHT(String maNV) {
        var data = service.getListPhieuHT(maNV);
        messagingTemplate.convertAndSend("/topic/phieu-in-ht/" + maNV, data);
    }


}
