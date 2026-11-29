package com.paytmbiz.copilot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "copilot_state")
public class CopilotStateEntity {

    @Id
    private String id;
    private boolean autopilotCompleted;
    private double cashSales;
    private double expenses;
    private String updatedAt;

    public CopilotStateEntity() {}

    public CopilotStateEntity(String id, boolean autopilotCompleted, double cashSales, double expenses, String updatedAt) {
        this.id = id;
        this.autopilotCompleted = autopilotCompleted;
        this.cashSales = cashSales;
        this.expenses = expenses;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public boolean isAutopilotCompleted() { return autopilotCompleted; }
    public void setAutopilotCompleted(boolean autopilotCompleted) { this.autopilotCompleted = autopilotCompleted; }
    public double getCashSales() { return cashSales; }
    public void setCashSales(double cashSales) { this.cashSales = cashSales; }
    public double getExpenses() { return expenses; }
    public void setExpenses(double expenses) { this.expenses = expenses; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
