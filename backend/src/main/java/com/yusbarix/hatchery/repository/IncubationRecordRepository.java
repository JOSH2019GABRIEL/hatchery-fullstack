package com.yusbarix.hatchery.repository;

import com.yusbarix.hatchery.model.IncubationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface IncubationRecordRepository extends JpaRepository<IncubationRecord, Long> {

    List<IncubationRecord> findByDateOfIncubationBetweenOrderByDateOfIncubationAscSnAsc(
            LocalDate from, LocalDate to);

    List<IncubationRecord> findAllByOrderByDateOfIncubationDescSnDesc();

    @Query("SELECT COALESCE(MAX(r.sn), 0) + 1 FROM IncubationRecord r")
    int nextSerialNumber();

    @Query("SELECT COUNT(r) FROM IncubationRecord r WHERE r.eggType.id = :eggTypeId")
    long countByEggTypeId(@Param("eggTypeId") Long eggTypeId);
}
