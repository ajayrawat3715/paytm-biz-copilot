package com.paytmbiz.copilot.repository;

import com.paytmbiz.copilot.model.InventoryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<InventoryItemEntity, String> {
    List<InventoryItemEntity> findAllByOrderByIdAsc();
}
