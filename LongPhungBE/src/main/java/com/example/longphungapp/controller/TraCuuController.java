package com.example.longphungapp.controller;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.dto.TraCuuRPDto;
import com.example.longphungapp.dto.WsResponse;
import com.example.longphungapp.service.TraCuuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/tra-cuu")
@CrossOrigin
@RequiredArgsConstructor

public class TraCuuController {
    private final TraCuuService traCuuService;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping
    public ResponseEntity<?> addTraCuu(@RequestParam String id) {
        System.out.println("id tra cuu: " + id);

        var list = traCuuService.getDonHangTC(id);

        return ResponseEntity.ok(list);
    }

    @MessageMapping("tra-cuu")
    public void traCuu(@Payload String id) {
        try {
            var data = traCuuService.getTraCuuDto(id);

            messagingTemplate.convertAndSend("/topic/tra-cuu/" + id,
                    new WsResponse<>(true, null, data)
            );

        } catch (BadReqException e) {

            messagingTemplate.convertAndSend("/topic/tra-cuu/" + id,
                    new WsResponse<>(false, e.getMessage(), null)
            );
        }
    }
}
