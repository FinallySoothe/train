package com.fitness.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "exercise")
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_type")
    private DayType dayType;

    @Column(name = "target_sets")
    private Integer targetSets;

    @Column(name = "rep_range")
    private String repRange;

    @Column(name = "sort_order")
    private Integer sortOrder;
}
