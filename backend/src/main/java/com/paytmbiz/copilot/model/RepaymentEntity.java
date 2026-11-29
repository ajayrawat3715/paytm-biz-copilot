package com.paytmbiz.copilot.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "repayments")
public class RepaymentEntity {

    @Id
    private String id;
    private double amount;
    private String date;
    private String mode; // cash | paytm_qr | upi

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "udhar_entry_id")
    @JsonBackReference
    private UdharEntryEntity udharEntry;

    public RepaymentEntity() {}

    public RepaymentEntity(String id, double amount, String date, String mode) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.mode = mode;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public UdharEntryEntity getUdharEntry() { return udharEntry; }
    public void setUdharEntry(UdharEntryEntity udharEntry) { this.udharEntry = udharEntry; }
}
