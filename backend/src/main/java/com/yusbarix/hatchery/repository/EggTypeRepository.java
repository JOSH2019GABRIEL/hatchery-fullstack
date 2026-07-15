package com.yusbarix.hatchery.repository;

import com.yusbarix.hatchery.model.EggType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EggTypeRepository extends JpaRepository<EggType, Long> {
    List<EggType> findAllByOrderByNameAsc();
    List<EggType> findAllByActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
    Optional<EggType> findByNameIgnoreCase(String name);
}
