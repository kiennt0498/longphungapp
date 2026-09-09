package com.example.longphungapp.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSession {

    /**
     * Mã nhân viên (Primary Key)
     */
    private String maNV;

    /**
     * Session websocket
     */
    private String sessionId;

    /**
     * Thời điểm kết nối
     */
    private LocalDateTime connectedAt;

    /**
     * Heartbeat cuối
     */
    private LocalDateTime lastHeartbeat;

}