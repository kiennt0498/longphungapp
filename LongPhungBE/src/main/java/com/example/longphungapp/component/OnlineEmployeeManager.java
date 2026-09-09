package com.example.longphungapp.component;

import com.example.longphungapp.dto.EmployeeSession;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;



@Service
public class OnlineEmployeeManager {

        /**
         * sessionId -> Session
         */
        private final ConcurrentHashMap<String, EmployeeSession> sessionsBySessionId =
                new ConcurrentHashMap<>();

        /**
         * maNV -> sessionIds
         */
        private final ConcurrentHashMap<String, Set<String>> sessionsByEmployeeId =
                new ConcurrentHashMap<>();


        public void online(EmployeeSession session) {

            sessionsBySessionId.put(session.getSessionId(), session);

            sessionsByEmployeeId
                    .computeIfAbsent(session.getMaNV(),
                            k -> ConcurrentHashMap.newKeySet())
                    .add(session.getSessionId());

        }

        public void offline(String sessionId) {

            EmployeeSession session = sessionsBySessionId.remove(sessionId);

            if (session == null) {
                return;
            }

            Set<String> sessionIds =
                    sessionsByEmployeeId.get(session.getMaNV());

            if (sessionIds == null) {
                return;
            }

            sessionIds.remove(sessionId);

            if (sessionIds.isEmpty()) {
                sessionsByEmployeeId.remove(session.getMaNV());
            }

        }

        public boolean isOnline(String maNV) {

            Set<String> sessions = sessionsByEmployeeId.get(maNV);

            return sessions != null && !sessions.isEmpty();

        }

        public Collection<EmployeeSession> getAllSessions() {
            return sessionsBySessionId.values();
        }


}
