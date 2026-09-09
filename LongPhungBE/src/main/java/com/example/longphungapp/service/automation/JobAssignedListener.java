package com.example.longphungapp.service.automation;

import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobAssignedListener {
    private final CongViecService congViecService;
    private final WebSocketService webSocketService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(JobAssignedEvent event) {

        var data = congViecService.findByNhanVien_IdAndTrangThai(
                event.maNV(),
                TrangThai.DANG_SAN_XUAT
        );

        webSocketService.reloadCongViecDaNhan(event.maNV(), data);
    }
}
