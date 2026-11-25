package com.example.longphungapp.controller;

import com.example.longphungapp.dto.HoanDonDto;
import com.example.longphungapp.dto.JobFilter;
import com.example.longphungapp.dto.JobPageResponse;
import com.example.longphungapp.dto.NhanViecReq;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.DonHangService;
import com.example.longphungapp.service.ThongBaoDonHangService;
import com.example.longphungapp.service.WebSocketService;
import com.example.longphungapp.service.automation.DispatchCoordinator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/v1/cv")
public class CongViecController {
    private final CongViecService service;
    private final ThongBaoDonHangService tbService;
    private final SimpMessagingTemplate messagingTemplate;
    private final DonHangService donHangService;
    private final ThongBaoDonHangService thongBao;
    private final WebSocketService webSocketService;
    private final DispatchCoordinator dispatchCoordinator;


    @GetMapping("/jobs")
    public JobPageResponse getJobs(
            @RequestParam Integer page,
            @RequestParam Integer size,
             @RequestParam(required = false) Integer congDoanId,
            @RequestParam(required = false) String maNV) {

        return service.findJobPage(page,size,congDoanId);
    }





    @MessageMapping("/nhan")
    public void acceptJob(NhanViecReq req) {
        try {
            Long id = req.getId();
            String maNV = req.getMaNV();
            log.info("maNV: {}", maNV);
            service.setViec(id,maNV, TrangThai.DANG_SAN_XUAT,true);

            webSocketService.reloadJobs();

            messagingTemplate.convertAndSend("/topic/jobsNhan/" + maNV, service.findByNhanVien_IdAndTrangThai(maNV, TrangThai.DANG_SAN_XUAT));
        } catch (Exception e) {
            log.error("Lỗi khi nhận việc: ", e);
            if (req != null && req.getMaNV() != null) {
                messagingTemplate.convertAndSend("/topic/jobsError/" + req.getMaNV(), e.getMessage() != null ? e.getMessage() : "Lỗi khi nhận việc");
            }
        }
    }

    @MessageMapping("/getJobsNhan")
    public void getJobsNhan(@Payload String id) {
        id = cleanId(id);
        messagingTemplate.convertAndSend("/topic/jobsNhan/" + id, service.findByNhanVien_IdAndTrangThai(id, TrangThai.DANG_SAN_XUAT));
    }

//    @MessageMapping("noptk")
//    public void nop(@Payload NhanViecReq req) {
//
//        service.setViec(req.getId(), null, TrangThai.CHO_DUYET, true);
//        service.setDonHangCT(req.getId(), TrangThai.CHO_DUYET, true);
//        donHangService.setImage(req.getId(), req.getFile());
//
//        String maNVTao = service.getMaNVTao(req.getId());
//
//        messagingTemplate.convertAndSend("/topic/jobsNhan/" + req.getMaNV(), service.findByNhanVien_IdAndTrangThai(req.getMaNV(), TrangThai.DANG_SAN_XUAT));
//        messagingTemplate.convertAndSend("/topic/jobsduyet/" + req.getMaNV(), service.findByNhanVien_IdAndTrangThai(req.getMaNV(), TrangThai.CHO_DUYET));
//        tbService.thongBaoDonChoDuyet(maNVTao);
//    }

    @MessageMapping("nopcv")
    public void nopcv(@Payload NhanViecReq req) {
        try {
            Long id = req.getId();
            String maNV = req.getMaNV();

            var idCV = service.hoanThanhCV(id, maNV);

            dispatchCoordinator.dispatchNextAfterComplete(idCV,maNV);
            messagingTemplate.convertAndSend("/topic/jobshoanthanhtk/" + maNV, service.findByNhanVien_IdAndTrangThai(maNV, TrangThai.DA_GIAO));
            getJobsNhan(maNV);
            getJobsDuyet(maNV);
            webSocketService.reloadJobs();
        } catch (Exception e) {
            log.error("Lỗi khi nộp việc: ", e);
            if (req != null && req.getMaNV() != null) {
                messagingTemplate.convertAndSend("/topic/jobsError/" + req.getMaNV(), e.getMessage() != null ? e.getMessage() : "Lỗi khi nộp việc");
            }
        }
    }

    @MessageMapping("/getJobsDuyet")
    public void getJobsDuyet(@Payload String id) {
        id = cleanId(id);
        var jobs = service.findByNhanVien_IdAndTrangThai(id, TrangThai.CHO_XAC_NHAN);

        messagingTemplate.convertAndSend("/topic/jobsduyet/" + id, jobs);
    }

    @MessageMapping("/duyet")
    public void duyetBill(NhanViecReq req) {
        Long id = req.getId();

        service.setViec(id,null, TrangThai.DA_GIAO, false);

        service.setDonHangCT(id,TrangThai.DA_GIAO, false);
        donHangService.setDonHang(id,TrangThai.CHO_NHAN_DON, true);
//        service.createFistJobs(id);

        String maNVTK = service.getNhanVienTK(id, false);
        String maNVTao = service.getMaNVTao(id);

        tbService.thongBaoDonChoDuyet(maNVTao);
        updateJobsAfterApproval(maNVTK);
    }

    @MessageMapping("/lamlai")
    public void lamLaiSP(NhanViecReq req) {
        Long id = req.getId();
        String maNV = req.getMaNV();

        service.setViec(id,null, TrangThai.DANG_SAN_XUAT, false);
        service.setDonHangCT(id, TrangThai.CHO_NHAN_DON, false);

        String maNVTao = service.getMaNVTao(id);

        tbService.thongBaoDonChoDuyet(maNVTao);
        messagingTemplate.convertAndSend("/topic/jobsNhan/" + maNV, service.findByNhanVien_IdAndTrangThai(maNV, TrangThai.DANG_SAN_XUAT));
        messagingTemplate.convertAndSend("/topic/jobsduyet/" + maNV, service.findByNhanVien_IdAndTrangThai(maNV, TrangThai.CHO_DUYET));
    }

    @MessageMapping("/getJobsTKHoanThanh")
    public void getJobsTKHoanThanh(@Payload String id) {
        id = cleanId(id);
        messagingTemplate.convertAndSend("/topic/jobshoanthanhtk/" + id, service.findCongViecHoanThanh(id));
    }

    @MessageMapping("/hoandon")
    public void handelHoanDonCV(@Payload HoanDonDto dto){
        System.out.println("maNV: " + dto.getMaNV());
        service.hoanDon(dto.getId(),dto.getSoLuongHoan());
        dispatchCoordinator.dispatchNextJob(dto.getMaNV());
        getJobsNhan(dto.getMaNV());
        getJobsDuyet(dto.getMaNV());
        webSocketService.reloadJobs();
    }

    @GetMapping("/qr/{id}")
    public ResponseEntity qrScan(@PathVariable String id) {
        id = cleanId(id);
        log.info("id: " + id);
        var cv = service.findCVByQR(id);
        return ResponseEntity.ok(cv);
    }

    private String cleanId(String id) {
        return id.replace("\"", "");
    }

    private void updateJobsAfterApproval(String nv) {
        messagingTemplate.convertAndSend("/topic/jobsduyet/" + nv, service.findByNhanVien_IdAndTrangThai(nv, TrangThai.CHO_DUYET));
        messagingTemplate.convertAndSend("/topic/jobshoanthanhtk/" + nv, service.findByNhanVien_IdAndTrangThai(nv, TrangThai.DA_GIAO));
    }
}
