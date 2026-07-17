package com.fitness.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;

@Data
@Entity
@Table(name = "meal_log")
public class MealLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "log_date")
    private LocalDate logDate;

    @Column(name = "meal_type")
    private Integer mealType;

    private Boolean checked = false;
}
