package com.paytmbiz.copilot.service;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.dto.TotalsDto;
import com.paytmbiz.copilot.model.CampaignStateEntity;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class KiranaService {

    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final UdharRepository udharRepository;
    private final CampaignStateRepository campaignStateRepository;
    private final CopilotStateRepository copilotStateRepository;
    private final SeedDataService seedDataService;

    public KiranaService(
            CustomerRepository customerRepository,
            InventoryRepository inventoryRepository,
            UdharRepository udharRepository,
            CampaignStateRepository campaignStateRepository,
            CopilotStateRepository copilotStateRepository,
            SeedDataService seedDataService) {
        this.customerRepository = customerRepository;
        this.inventoryRepository = inventoryRepository;
        this.udharRepository = udharRepository;
        this.campaignStateRepository = campaignStateRepository;
        this.copilotStateRepository = copilotStateRepository;
        this.seedDataService = seedDataService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<CustomerEntity> customers = customerRepository.findAllByOrderByIdAsc();
        List<InventoryItemEntity> inventory = inventoryRepository.findAllByOrderByIdAsc();
        List<UdharEntryEntity> khataEntries = udharRepository.findAllByOrderBySortOrderAsc();
        Map<String, Boolean> activeCampaigns = new LinkedHashMap<>();
        campaignStateRepository.findAll().forEach(c -> activeCampaigns.put(c.getId(), c.isActive()));

        CopilotStateEntity state = copilotStateRepository.findById(SeedDataService.DEFAULT_STATE_ID)
                .orElse(new CopilotStateEntity(SeedDataService.DEFAULT_STATE_ID, false, 18420, 1250, Instant.now().toString()));

        TotalsDto totals = computeTotals(customers, inventory, khataEntries, state);

        return new DashboardResponse(
                TotalsDto.shopInfo(),
                customers,
                inventory,
                khataEntries,
                activeCampaigns,
                state.isAutopilotCompleted(),
                totals
        );
    }

    public TotalsDto computeTotals(
            List<CustomerEntity> customers,
            List<InventoryItemEntity> inventory,
            List<UdharEntryEntity> khataEntries,
            CopilotStateEntity state) {

        double outstanding = customers.stream().mapToDouble(CustomerEntity::getBalance).sum();
        int openCount = (int) customers.stream().filter(c -> c.getBalance() > 0).count();

        List<CustomerEntity> overdueList = customers.stream()
                .filter(c -> "overdue".equals(c.getStatus()) && c.getBalance() > 0)
                .toList();
        double overdueAmount = overdueList.stream().mapToDouble(CustomerEntity::getBalance).sum();
        int overdueCount = overdueList.size();

        List<InventoryItemEntity> outOfStock = inventory.stream().filter(i -> i.getStock() == 0).toList();
        int totalStockoutItems = outOfStock.size();
        double estimatedStockLoss = outOfStock.stream()
                .mapToDouble(i -> i.getDailyVelocity() * i.getPrice())
                .sum();

        String today = IstDateUtil.istToday();
        List<RepaymentEntity> todaysRepayments = khataEntries.stream()
                .flatMap(e -> e.getRepayments().stream())
                .filter(r -> today.equals(r.getDate()))
                .toList();

        double udharCollectedToday = todaysRepayments.stream().mapToDouble(RepaymentEntity::getAmount).sum();
        double collectedCash = todaysRepayments.stream()
                .filter(r -> "cash".equalsIgnoreCase(r.getMode()))
                .mapToDouble(RepaymentEntity::getAmount)
                .sum();
        double collectedPaytm = todaysRepayments.stream()
                .filter(r -> "paytm_qr".equalsIgnoreCase(r.getMode()) || "upi".equalsIgnoreCase(r.getMode()))
                .mapToDouble(RepaymentEntity::getAmount)
                .sum();

        double cashSales = state.getCashSales();
        double expenses = state.getExpenses();
        double netDaily = cashSales + udharCollectedToday - expenses;

        double lentTotal = khataEntries.stream().mapToDouble(UdharEntryEntity::getAmount).sum();
        double repaidTotal = khataEntries.stream()
                .flatMap(e -> e.getRepayments().stream())
                .mapToDouble(RepaymentEntity::getAmount)
                .sum();

        return new TotalsDto(
                outstanding,
                openCount,
                overdueAmount,
                overdueCount,
                udharCollectedToday,
                collectedCash,
                collectedPaytm,
                cashSales,
                expenses,
                netDaily,
                totalStockoutItems,
                estimatedStockLoss,
                lentTotal,
                repaidTotal
        );
    }

    @Transactional
    public DashboardResponse addUdhar(Requests.NewUdharRequest req) {
        if (req == null || req.customer() == null || req.customer().isBlank() || req.amount() <= 0) {
            throw new IllegalArgumentException("Customer name and positive amount are required.");
        }

        String name = req.customer().trim();
        String phone = (req.phone() == null || req.phone().isBlank()) ? "98350 00000" : req.phone().trim();
        String items = (req.items() == null || req.items().isBlank()) ? "Counter Udhaar" : req.items().trim();
        String today = IstDateUtil.istToday();
        String dueOn = (req.dueOn() != null && !req.dueOn().isBlank())
                ? req.dueOn().trim()
                : IstDateUtil.istDaysFromToday(req.dueDays() != null ? req.dueDays() : 7);

        List<CustomerEntity> customers = customerRepository.findAllByOrderByIdAsc();
        Optional<CustomerEntity> existingCustomer = customers.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst();

        if (existingCustomer.isPresent()) {
            CustomerEntity c = existingCustomer.get();
            c.setBalance(c.getBalance() + req.amount());
            c.setItems(items + " (+₹" + Math.round(req.amount()) + ")");
            c.setLastPurchase("Udhaar ₹" + Math.round(req.amount()) + " (" + today + ")");
            customerRepository.save(c);
        } else {
            customerRepository.save(new CustomerEntity(
                    "cust-" + shortUuid(),
                    name,
                    phone,
                    "regular",
                    "low",
                    req.amount(),
                    0,
                    "Today",
                    items,
                    1,
                    "Paytm UPI",
                    false
            ));
        }

        long minSort = udharRepository.findAllByOrderBySortOrderAsc().stream()
                .mapToLong(UdharEntryEntity::getSortOrder)
                .min()
                .orElse(0L);

        udharRepository.save(new UdharEntryEntity(
                "u-" + shortUuid(),
                name,
                phone,
                items,
                req.amount(),
                today,
                dueOn,
                minSort - 1
        ));

        return getDashboard();
    }

    @Transactional
    public DashboardResponse recordRepayment(String customerIdOrEntryIdOrName, double amount, String mode) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Repayment amount must be positive.");
        }

        String today = IstDateUtil.istToday();
        String normalizedMode = (mode == null || mode.isBlank()) ? "paytm_qr" : mode.trim().toLowerCase(Locale.ROOT);
        String target = customerIdOrEntryIdOrName.trim();
        String matchedCustomerName = "";

        List<UdharEntryEntity> entries = udharRepository.findAllByOrderBySortOrderAsc();
        Optional<UdharEntryEntity> matchedEntry = entries.stream()
                .filter(e -> e.getId().equals(target)
                        || e.getCustomer().equalsIgnoreCase(target)
                        || e.getCustomer().toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT))
                        || target.toLowerCase(Locale.ROOT).contains(e.getCustomer().toLowerCase(Locale.ROOT)))
                .findFirst();

        if (matchedEntry.isPresent()) {
            UdharEntryEntity entry = matchedEntry.get();
            matchedCustomerName = entry.getCustomer();
            entry.addRepayment(new RepaymentEntity("r-" + shortUuid(), amount, today, normalizedMode));
            udharRepository.save(entry);
        } else {
            long minSort = entries.stream().mapToLong(UdharEntryEntity::getSortOrder).min().orElse(0L);
            UdharEntryEntity created = new UdharEntryEntity(
                    "u-paytm-" + shortUuid(),
                    target,
                    "98350 00000",
                    "Paytm UPI Repayment",
                    amount,
                    today,
                    today,
                    minSort - 1
            );
            created.addRepayment(new RepaymentEntity("r-" + shortUuid(), amount, today, normalizedMode));
            udharRepository.save(created);
        }

        final String resolvedName = matchedCustomerName;
        List<CustomerEntity> customers = customerRepository.findAllByOrderByIdAsc();
        for (CustomerEntity c : customers) {
            boolean matches = c.getId().equals(target)
                    || c.getName().equalsIgnoreCase(target)
                    || c.getName().toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT))
                    || target.toLowerCase(Locale.ROOT).contains(c.getName().toLowerCase(Locale.ROOT))
                    || (!resolvedName.isEmpty() && c.getName().equalsIgnoreCase(resolvedName));

            if (matches) {
                double newBalance = Math.max(0, c.getBalance() - amount);
                c.setBalance(newBalance);
                if (newBalance == 0) {
                    c.setStatus("regular");
                    c.setDaysOverdue(0);
                }
                c.setLastPurchase("Repaid ₹" + Math.round(amount) + " via Paytm UPI (" + today + ")");
                c.setReminded(true);
                customerRepository.save(c);
            }
        }

        return getDashboard();
    }

    @Transactional
    public DashboardResponse applyVoiceTransaction(Requests.VoiceTransactionRequest req) {
        if (req == null || req.customer() == null || req.customer().isBlank() || req.amount() <= 0) {
            throw new IllegalArgumentException("Customer, type, and positive amount are required.");
        }
        String type = req.type() == null ? "credit" : req.type().trim().toLowerCase(Locale.ROOT);
        if ("payment".equals(type)) {
            return recordRepayment(req.customer().trim(), req.amount(), "paytm_qr");
        }
        return addUdhar(new Requests.NewUdharRequest(
                req.customer().trim(),
                "98350 00000",
                req.items(),
                req.amount(),
                7,
                null
        ));
    }

    @Transactional
    public DashboardResponse restockInventory(String itemId, Integer quantity) {
        InventoryItemEntity item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + itemId));

        int addQty = (quantity != null && quantity > 0) ? quantity : item.getReorderLevel();
        int newStock = item.getStock() + addQty;
        double daysRemaining = item.getDailyVelocity() > 0
                ? Math.round(((double) newStock / item.getDailyVelocity()) * 10.0) / 10.0
                : 7.0;

        item.setStock(newStock);
        item.setDaysRemaining(daysRemaining);
        item.setStatus("healthy");
        inventoryRepository.save(item);

        return getDashboard();
    }

    @Transactional
    public DashboardResponse launchCampaign(String campaignId) {
        campaignStateRepository.save(new CampaignStateEntity(campaignId, true, Instant.now().toString()));
        return getDashboard();
    }

    @Transactional
    public DashboardResponse sendCustomerReminder(String customerId, boolean optimisticCollect) {
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));

        if (optimisticCollect && customer.getBalance() > 0) {
            return recordRepayment(customer.getId(), customer.getBalance(), "paytm_qr");
        }
        customer.setReminded(true);
        customerRepository.save(customer);
        return getDashboard();
    }

    @Transactional
    public Map<String, Object> sendAllOverdueReminders(boolean optimisticCollect) {
        List<CustomerEntity> overdue = customerRepository.findAllByOrderByIdAsc().stream()
                .filter(c -> "overdue".equals(c.getStatus()) && c.getBalance() > 0)
                .toList();

        int count = overdue.size();
        double totalAmount = overdue.stream().mapToDouble(CustomerEntity::getBalance).sum();

        for (CustomerEntity c : overdue) {
            if (optimisticCollect) {
                recordRepayment(c.getId(), c.getBalance(), "paytm_qr");
            } else {
                c.setReminded(true);
                customerRepository.save(c);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", count);
        result.put("totalAmount", totalAmount);
        result.put("dashboard", getDashboard());
        return result;
    }

    @Transactional
    public DashboardResponse approveAutopilotActions() {
        restockInventory("inv-1", 24);
        campaignStateRepository.save(new CampaignStateEntity("lapsed-10", true, Instant.now().toString()));
        campaignStateRepository.save(new CampaignStateEntity("tuesday-flash", true, Instant.now().toString()));
        sendAllOverdueReminders(true);

        CopilotStateEntity state = copilotStateRepository.findById(SeedDataService.DEFAULT_STATE_ID)
                .orElse(new CopilotStateEntity(SeedDataService.DEFAULT_STATE_ID, false, 18420, 1250, Instant.now().toString()));
        state.setAutopilotCompleted(true);
        state.setUpdatedAt(Instant.now().toString());
        copilotStateRepository.save(state);

        return getDashboard();
    }

    @Transactional
    public DashboardResponse resetState() {
        seedDataService.resetAll();
        return getDashboard();
    }

    private String shortUuid() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
