package com.fitness.service;

import com.fitness.common.BizException;
import com.fitness.dto.Dtos.*;
import com.fitness.entity.WeightRecord;
import com.fitness.repository.WeightRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WeightService {

    private static final BigDecimal TARGET_KG = new BigDecimal("65");

    private static final List<MilestoneVO> MILESTONES = List.of(
            new MilestoneVO("第1个月", new BigDecimal("57.5")),
            new MilestoneVO("第3个月", new BigDecimal("60")),
            new MilestoneVO("第6个月", new BigDecimal("63")),
            new MilestoneVO("第9个月", new BigDecimal("65"))
    );

    private final WeightRecordRepository weightRepo;

    public WeightChartVO chart(Long userId) {
        List<WeightPointVO> points = weightRepo.findByUserIdOrderByRecordDateAsc(userId).stream()
                .map(w -> new WeightPointVO(w.getRecordDate(), w.getWeightKg()))
                .toList();
        return new WeightChartVO(points, TARGET_KG, MILESTONES);
    }

    @Transactional
    public void add(Long userId, LocalDate date, BigDecimal weightKg) {
        if (date == null || weightKg == null) {
            throw new BizException("请填写日期和体重");
        }
        if (weightKg.compareTo(new BigDecimal("30")) < 0 || weightKg.compareTo(new BigDecimal("150")) > 0) {
            throw new BizException("体重数值不合理，请检查");
        }
        WeightRecord record = weightRepo.findByUserIdAndRecordDate(userId, date).orElseGet(() -> {
            WeightRecord w = new WeightRecord();
            w.setUserId(userId);
            w.setRecordDate(date);
            return w;
        });
        record.setWeightKg(weightKg);
        weightRepo.save(record);
    }
}
