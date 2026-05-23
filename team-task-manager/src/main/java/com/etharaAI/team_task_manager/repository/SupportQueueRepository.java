package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.SupportQueue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupportQueueRepository
        extends JpaRepository<SupportQueue, Long> {

    Optional<SupportQueue> findByQueueName(String queueName);

    boolean existsByQueueName(String name);
}