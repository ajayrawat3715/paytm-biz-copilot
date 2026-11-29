package com.paytmbiz.copilot.service;

import com.paytmbiz.copilot.model.CopilotStateEntity;
import com.paytmbiz.copilot.model.CustomerEntity;
import com.paytmbiz.copilot.model.InventoryItemEntity;
import com.paytmbiz.copilot.model.RepaymentEntity;
import com.paytmbiz.copilot.model.UdharEntryEntity;
import com.paytmbiz.copilot.repository.CampaignStateRepository;
import com.paytmbiz.copilot.repository.CopilotStateRepository;
import com.paytmbiz.copilot.repository.CustomerRepository;
import com.paytmbiz.copilot.repository.InventoryRepository;
import com.paytmbiz.copilot.repository.UdharRepository;
import com.paytmbiz.copilot.util.IstDateUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SeedDataService {

    public static final String DEFAULT_STATE_ID = "default";

    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final UdharRepository udharRepository;
    private final CampaignStateRepository campaignStateRepository;
    private final CopilotStateRepository copilotStateRepository;

    public SeedDataService(
            CustomerRepository customerRepository,
            InventoryRepository inventoryRepository,
            UdharRepository udharRepository,
            CampaignStateRepository campaignStateRepository,
            CopilotStateRepository copilotStateRepository) {
        this.customerRepository = customerRepository;
        this.inventoryRepository = inventoryRepository;
        this.udharRepository = udharRepository;
        this.campaignStateRepository = campaignStateRepository;
        this.copilotStateRepository = copilotStateRepository;
    }

    @PostConstruct
    @Transactional
    public void ensureSeeded() {
        if (customerRepository.count() == 0) {
            seedCustomers();
        }
        if (inventoryRepository.count() == 0) {
            seedInventory();
        }
        if (udharRepository.count() == 0) {
            seedUdhar();
        }
        if (copilotStateRepository.findById(DEFAULT_STATE_ID).isEmpty()) {
            copilotStateRepository.save(
                    new CopilotStateEntity(DEFAULT_STATE_ID, false, 18420, 1250, Instant.now().toString())
            );
        }
    }

    @Transactional
    public void resetAll() {
        udharRepository.deleteAll();
        customerRepository.deleteAll();
        inventoryRepository.deleteAll();
        campaignStateRepository.deleteAll();
        copilotStateRepository.deleteAll();
        ensureSeeded();
    }

    private void seedCustomers() {
        customerRepository.saveAll(List.of(
                new CustomerEntity("cust-1", "Sunita Sharma", "+91 98765 43210", "overdue", "high", 800, 14, "14 days ago", "Aashirvaad Atta 5kg, Fortune Mustard Oil", 18, "Paytm UPI", false),
                new CustomerEntity("cust-2", "Vikram Singh", "+91 98123 45678", "overdue", "high", 650, 12, "12 days ago", "Tata Salt, MDH Deggi Mirch, Basmati Rice", 22, "Paytm UPI", false),
                new CustomerEntity("cust-3", "Rajesh Kumar", "+91 98989 12345", "overdue", "high", 500, 9, "9 days ago", "Amul Butter, Taj Mahal Tea, Sugar 2kg", 14, "Paytm UPI", false),
                new CustomerEntity("cust-4", "Meena Devi", "+91 98711 22334", "overdue", "moderate", 450, 8, "8 days ago", "Surf Excel 500g, Maggi Noodles, Biscuits", 9, "Cash / UPI", false),
                new CustomerEntity("cust-5", "Amit Verma", "+91 98222 33445", "overdue", "moderate", 400, 7, "7 days ago", "Mosquito coils, Dettol soap, Batteries", 11, "Paytm UPI", false),
                new CustomerEntity("cust-6", "Anita Gupta", "+91 98333 44556", "regular", "low", 0, 0, "Today (Morning)", "Amul Milk, Bread, Eggs 6pcs", 46, "Paytm UPI Soundbox", false),
                new CustomerEntity("cust-7", "Manoj Tiwari", "+91 98444 55667", "regular", "low", 150, 0, "Yesterday", "Toothpaste, Coconut Oil", 31, "Paytm UPI", false),
                new CustomerEntity("cust-8", "Inactive Cohort (240 Customers)", "Multiple Phone Numbers", "inactive", "opportunity", 0, 0, "15 to 45 days ago", "Lapsed evening grocery buyers", 240, "Paytm UPI", false)
        ));
    }

    private void seedInventory() {
        inventoryRepository.saveAll(List.of(
                new InventoryItemEntity("inv-1", "Parle-G Glucose Biscuits 250g", "Biscuits & Snacks", 0, "packs", 18, 0.0, 24, "Sharma Distributors", "+91 98350 12345", 30, 24, "out_of_stock"),
                new InventoryItemEntity("inv-2", "Fortune Kachi Ghani Mustard Oil 1L", "Edible Oils", 4, "pouches", 6, 0.7, 18, "Gupta FMCG Patna", "+91 98350 67890", 155, 138, "low_stock"),
                new InventoryItemEntity("inv-3", "Maggi 2-Minute Masala Noodles 70g", "Instant Food", 12, "packs", 22, 0.5, 48, "Sharma Distributors", "+91 98350 12345", 14, 11.5, "low_stock"),
                new InventoryItemEntity("inv-4", "Britannia Good Day Butter 100g", "Biscuits & Snacks", 6, "packs", 14, 0.4, 24, "Sharma Distributors", "+91 98350 12345", 25, 20, "low_stock"),
                new InventoryItemEntity("inv-5", "Tata Salt Vacuum Evaporated 1kg", "Staples & Spices", 28, "packs", 12, 2.3, 30, "Gupta FMCG Patna", "+91 98350 67890", 28, 23, "healthy"),
                new InventoryItemEntity("inv-6", "Aashirvaad Shudh Chakki Atta 5kg", "Flours & Grains", 15, "bags", 5, 3.0, 20, "Gupta FMCG Patna", "+91 98350 67890", 260, 230, "healthy"),
                new InventoryItemEntity("inv-7", "Surf Excel Easy Wash Detergent 500g", "Cleaning & Hygiene", 9, "packs", 4, 2.2, 15, "Sharma Distributors", "+91 98350 12345", 82, 70, "healthy"),
                new InventoryItemEntity("inv-8", "Taj Mahal Premium Tea 250g", "Beverages", 11, "boxes", 4, 2.8, 12, "Sharma Distributors", "+91 98350 12345", 190, 165, "healthy")
        ));
    }

    private void seedUdhar() {
        String today = IstDateUtil.istToday();

        UdharEntryEntity u1 = new UdharEntryEntity("u-overdue-1", "Rajesh Kumar", "98350 41122", "Atta 10kg, Mustard Oil", 800, IstDateUtil.istDaysFromToday(-15), IstDateUtil.istDaysFromToday(-8), 100L);
        UdharEntryEntity u2 = new UdharEntryEntity("u-overdue-2", "Sunita Devi", "98721 55431", "Monthly spices, Turmeric, Dal", 650, IstDateUtil.istDaysFromToday(-20), IstDateUtil.istDaysFromToday(-12), 200L);
        UdharEntryEntity u3 = new UdharEntryEntity("u-overdue-3", "Amit Verma", "99341 88204", "Sugar 5kg, Tata Tea Premium", 500, IstDateUtil.istDaysFromToday(-10), IstDateUtil.istDaysFromToday(-5), 300L);
        UdharEntryEntity u4 = new UdharEntryEntity("u-overdue-4", "Manoj Singh", "97712 33417", "Amul Milk 2L, Butter, Bread", 450, IstDateUtil.istDaysFromToday(-14), IstDateUtil.istDaysFromToday(-7), 400L);
        UdharEntryEntity u5 = new UdharEntryEntity("u-overdue-5", "Vikram Patel", "96190 77510", "Detergent powder, Lifebuoy soap", 400, IstDateUtil.istDaysFromToday(-25), IstDateUtil.istDaysFromToday(-14), 500L);
        UdharEntryEntity u6 = new UdharEntryEntity("u-today-1", "Anita Sharma", "99340 77510", "Milk, curd, bakery basket", 1800, IstDateUtil.istDaysFromToday(-3), today, 600L);

        UdharEntryEntity u7 = new UdharEntryEntity("u-today-2", "Suresh Yadav", "97710 88204", "Monthly ration, Basmati rice", 2400, IstDateUtil.istDaysFromToday(-8), today, 700L);
        u7.addRepayment(new RepaymentEntity("r-suresh", 1000, today, "upi"));

        UdharEntryEntity u8 = new UdharEntryEntity("u-active-1", "Lakshmi Devi", "98350 41122", "Refined oil 5L, Dry fruits", 4200, IstDateUtil.istDaysFromToday(-2), IstDateUtil.istDaysFromToday(5), 800L);

        UdharEntryEntity u9 = new UdharEntryEntity("u-active-2", "Ravi Prasad", "95720 60113", "Sugar 5kg, tea leaf, biscuits", 3000, IstDateUtil.istDaysFromToday(-4), IstDateUtil.istDaysFromToday(8), 900L);
        u9.addRepayment(new RepaymentEntity("r-ravi", 360, today, "cash"));

        udharRepository.saveAll(List.of(u1, u2, u3, u4, u5, u6, u7, u8, u9));
    }
}
