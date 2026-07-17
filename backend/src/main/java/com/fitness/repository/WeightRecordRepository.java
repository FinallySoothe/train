package com.fitness.repository;

import com.fitness.entity.WeightRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeightRecordRepository extends JpaRepository<WeightRecord, Long> {

    List<WeightRecord> findByUserIdOrderByRecordDateAsc(Long userId);

    Optional<WeightRecord> findByUserIdAndRecordDate(Long userId, LocalDate recordDate);

    Optional<WeightRecord> findTopByUserIdOrderByRecordDateDesc(Long userId);
}
