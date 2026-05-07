package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.entity.Session;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.repository.SessionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    private static final Integer SESSION_LIMIT=2;

    @Transactional
    public void createNewSession(Users user, String refreshToken){
        List<Session> sessions = sessionRepository.findByUser(user) ;

        if(sessions.size() == SESSION_LIMIT){
            sessions.sort(Comparator.comparing(Session::getLastUpdatedAt));
            Session lastUpdatedSession = sessions.getFirst();
            sessionRepository.delete(lastUpdatedSession);
        }

        Session newSession = new Session();
        newSession.setUser(user);
        newSession.setRefreshToken(refreshToken);
        sessionRepository.save(newSession);

    }

    @Transactional
    public void validateSession(String refreshToken){
        Session session = sessionRepository.findByRefreshToken(refreshToken).orElse(null);
        if(session == null){
            throw new SessionAuthenticationException("Problem in authentication");
        }

        session.setLastUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

    }

}
