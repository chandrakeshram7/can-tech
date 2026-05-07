package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.Session;
import com.etharaAI.team_task_manager.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByUser(Users user);
    Optional<Session> findByRefreshToken(String refreshToken);
}
