package com.teten.demandlane.service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookId;
    private Long userId;

    private LocalDateTime borrowedAt;
    private LocalDateTime dueDate;

    private LocalDateTime returnedAt;

    public boolean isActive() {
        return returnedAt == null;
    }

    public boolean isOverdue() {
        return returnedAt == null && dueDate.isBefore(LocalDateTime.now());
    }
}