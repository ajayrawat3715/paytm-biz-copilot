package com.paytmbiz.copilot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PaytmBizCopilotApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/api/state/reset")).andExpect(status().isOk());
    }

    @Test
    void healthAndDashboardEndpointsReturnSeededKiranaState() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ok")))
                .andExpect(jsonPath("$.service", is("paytm-biz-copilot-backend")));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shop.name", is("Annapurna Kirana")))
                .andExpect(jsonPath("$.customers", hasSize(8)))
                .andExpect(jsonPath("$.inventory", hasSize(8)))
                .andExpect(jsonPath("$.khataEntries", hasSize(9)))
                .andExpect(jsonPath("$.totals.outstanding", is(2950.0)))
                .andExpect(jsonPath("$.totals.overdueCount", is(5)))
                .andExpect(jsonPath("$.totals.totalStockoutItems", is(1)));
    }

    @Test
    void udharCreationRepaymentAndVoiceTransactionUpdateTotals() throws Exception {
        mockMvc.perform(post("/api/udhar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customer": "Karan Mehta",
                                  "phone": "98111 22333",
                                  "items": "Basmati Rice 5kg",
                                  "amount": 600,
                                  "dueDays": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customers", hasSize(9)))
                .andExpect(jsonPath("$.khataEntries", hasSize(10)))
                .andExpect(jsonPath("$.totals.outstanding", is(3550.0)));

        mockMvc.perform(post("/api/voice-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customer": "Karan Mehta",
                                  "items": "Paid via Paytm",
                                  "amount": 250,
                                  "type": "payment"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totals.outstanding", is(3300.0)))
                .andExpect(jsonPath("$.totals.udharCollectedToday", is(1610.0)));
    }

    @Test
    void inventoryRestockAndAutopilotAndChatWorkEndToEnd() throws Exception {
        mockMvc.perform(post("/api/inventory/inv-1/restock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 24}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totals.totalStockoutItems", is(0)))
                .andExpect(jsonPath("$.inventory[0].stock", is(24)))
                .andExpect(jsonPath("$.inventory[0].status", is("healthy")));

        mockMvc.perform(post("/api/autopilot/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autopilotCompleted", is(true)))
                .andExpect(jsonPath("$.activeCampaigns['lapsed-10']", is(true)))
                .andExpect(jsonPath("$.totals.overdueCount", is(0)));

        mockMvc.perform(post("/api/copilot/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "query": "उधार वसूली के बारे में बताओ",
                                  "lang": "hi"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text", not(emptyOrNullString())))
                .andExpect(jsonPath("$.suggestedAction.type", is("udhaar")));
    }
}
