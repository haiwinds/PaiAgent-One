package com.paiagent.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "execution_record")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long workflowId;

    @Lob
    private String userInput;

    @Column(nullable = false, length = 20)
    private String status;

    @Lob
    private String finalOutput;

    @Lob
    private String nodeDetails;

    @Lob
    private String errorMessage;

    private Instant startedAt;

    private Instant completedAt;

    private Long durationMs;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
