package com.paytmbiz.copilot.repository;

import com.paytmbiz.copilot.model.UdharEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UdharRepository extends JpaRepository<UdharEntryEntity, String> {
    List<UdharEntryEntity> findAllByOrderBySortOrderAsc();
}
