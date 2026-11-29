package com.paytmbiz.copilot.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "udhar_entries")
public class UdharEntryEntity {

    @Id
    private String id;
    private String customer;
    private String phone;
    private String items;
    private double amount;
    private String soldOn;
    private String dueOn;
    private long sortOrder;

    @OneToMany(mappedBy = "udharEntry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("date ASC, id ASC")
    @JsonManagedReference
    private List<RepaymentEntity> repayments = new ArrayList<>();

    public UdharEntryEntity() {}

    public UdharEntryEntity(
            String id,
            String customer,
            String phone,
            String items,
            double amount,
            String soldOn,
            String dueOn,
            long sortOrder) {
        this.id = id;
        this.customer = customer;
        this.phone = phone;
        this.items = items;
        this.amount = amount;
        this.soldOn = soldOn;
        this.dueOn = dueOn;
        this.sortOrder = sortOrder;
    }

    public void addRepayment(RepaymentEntity repayment) {
        repayment.setUdharEntry(this);
        this.repayments.add(repayment);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getSoldOn() { return soldOn; }
    public void setSoldOn(String soldOn) { this.soldOn = soldOn; }
    public String getDueOn() { return dueOn; }
    public void setDueOn(String dueOn) { this.dueOn = dueOn; }
    public long getSortOrder() { return sortOrder; }
    public void setSortOrder(long sortOrder) { this.sortOrder = sortOrder; }
    public List<RepaymentEntity> getRepayments() { return repayments; }
    public void setRepayments(List<RepaymentEntity> repayments) { this.repayments = repayments; }
}
