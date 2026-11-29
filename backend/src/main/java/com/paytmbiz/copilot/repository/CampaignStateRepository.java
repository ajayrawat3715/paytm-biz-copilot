package com.paytmbiz.copilot.repository;

import com.paytmbiz.copilot.model.CampaignStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignStateRepository extends JpaRepository<CampaignStateEntity, String> {
}
