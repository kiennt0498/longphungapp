package com.example.longphungapp.service;

import com.example.longphungapp.dto.CongViecCTDto;
import com.example.longphungapp.dto.SocketMessage;
import com.example.longphungapp.fileEnum.TrangThai;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public void reloadCongViecDaNhan(String id, List<CongViecCTDto> data){
        messagingTemplate.convertAndSend("/topic/jobsNhan/" + id, data);
    }
}
