package com.fitness.entity;

import java.time.DayOfWeek;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DayType {

    UPPER_A("上肢A · 推为主", DayOfWeek.TUESDAY),
    LOWER_A("下肢A", DayOfWeek.THURSDAY),
    UPPER_B("上肢B · 拉为主", DayOfWeek.SATURDAY),
    LOWER_B("下肢B + 弱点", DayOfWeek.SUNDAY);

    private final String label;
    private final DayOfWeek defaultDay;
}
