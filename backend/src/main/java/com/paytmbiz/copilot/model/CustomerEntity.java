package com.paytmbiz.copilot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class CustomerEntity {

    @Id
    private String id;
    private String name;
    private String phone;
    private String status; // overdue | regular | inactive
    private String riskLevel; // high | moderate | low | opportunity
    private double balance;
    private int daysOverdue;
    private String lastPurchase;
    private String items;
    private int totalVisits;
    private String paymentPreference;
    private boolean reminded;

    public CustomerEntity() {}

    public CustomerEntity(
            String id,
            String name,
            String phone,
            String status,
            String riskLevel,
            double balance,
            int daysOverdue,
            String lastPurchase,
            String items,
            int totalVisits,
            String paymentPreference,
            boolean reminded) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.status = status;
        this.riskLevel = riskLevel;
        this.balance = balance;
        this.daysOverdue = daysOverdue;
        this.lastPurchase = lastPurchase;
        this.items = items;
        this.totalVisits = totalVisits;
        this.paymentPreference = paymentPreference;
        this.reminded = reminded;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public int getDaysOverdue() { return daysOverdue; }
    public void setDaysOverdue(int daysOverdue) { this.daysOverdue = daysOverdue; }
    public String getLastPurchase() { return lastPurchase; }
    public void setLastPurchase(String lastPurchase) { this.lastPurchase = lastPurchase; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public int getTotalVisits() { return totalVisits; }
    public void setTotalVisits(int totalVisits) { this.totalVisits = totalVisits; }
    public String getPaymentPreference() { return paymentPreference; }
    public void setPaymentPreference(String paymentPreference) { this.paymentPreference = paymentPreference; }
    public boolean isReminded() { return reminded; }
    public void setReminded(boolean reminded) { this.reminded = reminded; }
}
