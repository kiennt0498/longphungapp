package com.example.longphungapp.component;

import com.example.longphungapp.dto.EmployeeSession;
import com.example.longphungapp.entity.CongDoan;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.service.automation.DispatchCoordinator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final OnlineEmployeeManager onlineEmployeeManager;
    private final DispatchCoordinator dispatchCoordinator;
    private final NhanVienRepository nhanVienRepository;

    @Transactional
    public void handleConnect(String username, String sessionId) {

        var nv = nhanVienRepository.findByTaiKhoan_Sdt(username);

        if (nv == null) {
            throw new RuntimeException("Không tìm thấy nhân viên");
        }

        String maNV = nv.getId();

        EmployeeSession session = EmployeeSession.builder()
                .maNV(maNV)
                .sessionId(sessionId)
                .connectedAt(LocalDateTime.now())
                .lastHeartbeat(LocalDateTime.now())
                .build();

        onlineEmployeeManager.online(session);
        try {
            List<LoaiCongDoan> listLoaiCD = nv.getNhanVienCongDoans().stream()
                    .map(nvcd -> nvcd.getCongDoan().getLoaiCongDoan())
                    .distinct()
                    .toList();
            dispatchCoordinator.dispatchForEmployee(maNV, listLoaiCD);
        } catch (Exception e) {
            log.error("Dispatch failed for {}", maNV, e);
        }
        log.info("online employee " + maNV);
        log.info("phan viec thanh cong ");
    }

    public void handleDisconnect(String sessionId) {

        onlineEmployeeManager.offline(sessionId);

    }

}
