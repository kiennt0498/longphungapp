package com.example.longphungapp.confi;


import com.example.longphungapp.component.WebSocketEventListener;

import com.example.longphungapp.jwt.JwtService;

import com.example.longphungapp.service.CustomUserDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final WebSocketEventListener webSocketEventListener;


    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        // 👇 chỉ intercept lúc CONNECT
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {

                String token = authHeader.substring(7);

                if (jwtService.isValid(token)) {

                    String username = jwtService.extractUsername(token);

                    var userDetails = userDetailsService.loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    log.info("CONNECT intercepted");

                    accessor.setUser(auth);

                    webSocketEventListener.handleConnect(username, accessor.getSessionId());

                }
            }
        }

        if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            webSocketEventListener.handleDisconnect(accessor.getSessionId());
        }

        return message;
    }
}
