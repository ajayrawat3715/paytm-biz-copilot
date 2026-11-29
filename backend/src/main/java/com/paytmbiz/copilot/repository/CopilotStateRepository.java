package com.paytmbiz.copilot.repository;

import com.paytmbiz.copilot.model.CopilotStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CopilotStateRepository extends JpaRepository<CopilotStateEntity, String> {
}
