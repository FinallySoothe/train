package com.fitness.repository;

import com.fitness.entity.WeightRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeightRecordRepository extends JpaRepository<WeightRecord, Long> {

    List<WeightRecord> findAllByOrderByRecordDateAsc();

    Optional<WeightRecord> findByRecordDate(LocalDate recordDate);

    Optional<WeightRecord> findTopByOrderByRecordDateDesc();
}
