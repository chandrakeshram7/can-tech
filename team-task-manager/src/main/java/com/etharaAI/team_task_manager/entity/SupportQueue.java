package com.etharaAI.team_task_manager.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String queueName;

    private String description;

    private boolean active = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    // MANY USERS CAN BE IN MANY QUEUES (CORRECT DESIGN)
    @ManyToMany
    @JoinTable(
            name = "queue_members",
            joinColumns = @JoinColumn(name = "queue_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<Users> members = new ArrayList<>();

    @OneToMany(mappedBy = "queue")
    @JsonManagedReference
    private List<Ticket> tickets = new ArrayList<>();
}