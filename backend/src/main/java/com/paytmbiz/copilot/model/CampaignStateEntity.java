package com.paytmbiz.copilot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "campaign_states")
public class CampaignStateEntity {

    @Id
    private String id;
    private boolean active;
    private String activatedAt;

    public CampaignStateEntity() {}

    public CampaignStateEntity(String id, boolean active, String activatedAt) {
        this.id = id;
        this.active = active;
        this.activatedAt = activatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getActivatedAt() { return activatedAt; }
    public void setActivatedAt(String activatedAt) { this.activatedAt = activatedAt; }
}
