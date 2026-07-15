package com.example.longphungapp.service;

import com.example.longphungapp.dto.SocketMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void reloadListDonHang(){

        messagingTemplate.convertAndSend(
                "/topic/listDon",
                new SocketMessage("reload")
        );
    }

    public void reloadJobs(){

        messagingTemplate.convertAndSend(
                "/topic/jobs",
                new SocketMessage("reload")
        );
    }

    public void reloadJobsQL(){

        messagingTemplate.convertAndSend(
                "/topic/jobs/all",
                new SocketMessage("reload")
        );
    }
}
