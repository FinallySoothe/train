package com.fitness.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "workout_set_log")
public class WorkoutSetLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "exercise_id")
    private Long exerciseId;

    @Column(name = "set_no")
    private Integer setNo;

    @Column(name = "weight_kg")
    private BigDecimal weightKg;

    private Integer reps;
}
