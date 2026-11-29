package com.paytmbiz.copilot.service;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.dto.TotalsDto;
import com.paytmbiz.copilot.model.InventoryItemEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class CopilotChatService {

    private static final Pattern DEVANAGARI_PATTERN = Pattern.compile("[\\u0900-\\u097F]");

    private final KiranaService kiranaService;
    private final RestClient restClient;

    @Value("${app.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${app.gemini.model:gemini-flash-latest}")
    private String geminiModel;

    public CopilotChatService(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
        this.restClient = RestClient.create();
    }

    public Requests.ChatResponseDto ask(Requests.ChatRequest request) {
        String query = request != null && request.query() != null ? request.query().trim() : "";
        String langParam = request != null && request.lang() != null ? request.lang() : "en";
        boolean isHindi = "hi".equalsIgnoreCase(langParam) || DEVANAGARI_PATTERN.matcher(query).find();

        DashboardResponse snapshot = kiranaService.getDashboard();

        if (geminiApiKey != null && !geminiApiKey.isBlank() && !query.isEmpty()) {
            String geminiReply = tryGemini(query, isHindi, request.shopContext(), snapshot);
            if (geminiReply != null && !geminiReply.isBlank()) {
                return new Requests.ChatResponseDto(geminiReply, detectSuggestedAction(query, geminiReply, isHindi));
            }
        }

        return ruleBasedReply(query, isHindi, snapshot);
    }

    @SuppressWarnings("unchecked")
    private String tryGemini(String query, boolean isHindi, String shopContext, DashboardResponse snapshot) {
        TotalsDto t = snapshot.totals();
        String systemPrompt = String.format(
                "You are Bharat (भारत), AI Kirana Business Copilot for Ramesh ji at Annapurna Kirana, Patna. " +
                        "Live DB snapshot: Cash sales ₹%.0f, Outstanding udhaar ₹%.0f, Overdue ₹%.0f (%d customers), " +
                        "Today udhaar collected ₹%.0f, Stockout items %d. " +
                        "Reply in %s concisely with bullet points and ₹ metrics.",
                t.cashSales(), t.outstanding(), t.overdueAmount(), t.overdueCount(),
                t.udharCollectedToday(), t.totalStockoutItems(),
                isHindi ? "Devanagari Hindi (हिंदी)" : "English"
        );

        String userPrompt = (shopContext != null && !shopContext.isBlank() ? "Context: " + shopContext + "\n" : "") +
                "Merchant Query: " + query;

        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of(
                            "role", "user",
                            "parts", List.of(Map.of("text", systemPrompt + "\n\n---\n\n" + userPrompt))
                    )),
                    "generationConfig", Map.of("temperature", 0.65, "maxOutputTokens", 1000)
            );

            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + geminiModel + ":generateContent?key=" + geminiApiKey.trim();
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.get("candidates") instanceof List<?> candidates && !candidates.isEmpty()) {
                Object first = candidates.get(0);
                if (first instanceof Map<?, ?> candidateMap
                        && candidateMap.get("content") instanceof Map<?, ?> contentMap
                        && contentMap.get("parts") instanceof List<?> parts
                        && !parts.isEmpty()
                        && parts.get(0) instanceof Map<?, ?> partMap
                        && partMap.get("text") instanceof String text) {
                    return text.trim();
                }
            }
        } catch (Exception ignored) {
            // Fall back to deterministic Kirana intelligence
        }
        return null;
    }

    private Requests.ChatResponseDto ruleBasedReply(String query, boolean isHindi, DashboardResponse snapshot) {
        String q = query.toLowerCase(Locale.ROOT);
        TotalsDto t = snapshot.totals();

        if (containsAny(q, "tuesday", "slow", "quiet", "sales drop", "kam", "बिक्री", "मंगलवार", "धीमी")) {
            if (isHindi) {
                return new Requests.ChatResponseDto(
                        String.format(
                                "मंगलवार की बिक्री आपके सामान्य दिनों से लगभग 16%% कम चल रही है (आज ₹%.0f बनाम सामान्य ₹21,900)।\n\n" +
                                        "इसके 3 मुख्य कारण पाए गए हैं:\n" +
                                        "• 240 नियमित ग्राहक पिछले 15+ दिनों से दुकान नहीं आए हैं\n" +
                                        "• शाम के समय काउंटर ट्रांजेक्शन में 21%% की कमी है\n" +
                                        "• ग्राहकों का औसत बास्केट साइज थोड़ा कम है\n\n" +
                                        "💡 भारत की सलाह: इन 240 पुराने ग्राहकों को 10%% मंगलवार स्पेशल ऑफर भेजें।\nअनुमानित अतिरिक्त बिक्री: ₹6,100।",
                                t.cashSales()),
                        new Requests.SuggestedAction("10% ऑफर अभियान देखें व भेजें", "campaign")
                );
            }
            return new Requests.ChatResponseDto(
                    String.format(
                            "Tuesday sales are running about 16%% below your normal baseline (₹%.0f today vs ₹21,900 usual).\n\n" +
                                    "I identified 3 likely reasons:\n" +
                                    "• 240 regular customers haven't visited in 15+ days\n" +
                                    "• Evening rush transactions are down 21%%\n" +
                                    "• Average basket size is 8%% lower than normal\n\n" +
                                    "💡 Recommendation: Launch a 10%% Tuesday evening flash offer to inactive customers.\nEstimated revenue lift: ₹6,100.",
                            t.cashSales()),
                    new Requests.SuggestedAction("Review & launch campaign", "campaign")
            );
        }

        if (containsAny(q, "udhaar", "udhar", "credit", "remind", "bahi", "khata", "overdue", "उधार", "खाता", "वसूली")) {
            if (isHindi) {
                return new Requests.ChatResponseDto(
                        String.format(
                                "अन्नपूर्णा किराना का कुल बकाया उधार ₹%.0f है, जिसमें से ₹%.0f की राशि %d ग्राहकों पर ओवरड्यू है (आज वसूली: ₹%.0f)।\n\n" +
                                        "इन सभी ग्राहकों के लिए विनम्र व्हाट्सएप मैसेज और पेटीएम यूपीआई क्यूआर तैयार है।",
                                t.outstanding(), t.overdueAmount(), t.overdueCount(), t.udharCollectedToday()),
                        new Requests.SuggestedAction("उधार रिमाइंडर देखें व भेजें", "udhaar")
                );
            }
            return new Requests.ChatResponseDto(
                    String.format(
                            "Total pending credit in your khata is ₹%.0f. Currently ₹%.0f is overdue across %d customers (collected today: ₹%.0f).\n\n" +
                                    "Friendly WhatsApp reminder drafts with your dynamic Paytm UPI QR are ready to send.",
                            t.outstanding(), t.overdueAmount(), t.overdueCount(), t.udharCollectedToday()),
                    new Requests.SuggestedAction("Review reminders", "udhaar")
            );
        }

        if (containsAny(q, "reorder", "order", "stock", "parle", "स्टॉक", "रीस्टॉक", "ऑर्डर", "बिस्कुट")) {
            long lowOrOut = snapshot.inventory().stream()
                    .filter(i -> !"healthy".equals(i.getStatus()))
                    .count();
            InventoryItemEntity parle = snapshot.inventory().stream()
                    .filter(i -> "inv-1".equals(i.getId()))
                    .findFirst()
                    .orElse(null);
            int parleStock = parle != null ? parle.getStock() : 0;

            if (isHindi) {
                return new Requests.ChatResponseDto(
                        String.format(
                                "इन्वेंट्री स्थिति: %d आइटम पर ध्यान देने की जरूरत है।\n" +
                                        "• 📦 **पारले-जी बिस्कुट**: वर्तमान स्टॉक **%d** है। शाम की भीड़ से पहले शर्मा डिस्ट्रीब्यूटर्स को 24 पैकेट का ऑर्डर भेजें।",
                                lowOrOut, parleStock),
                        new Requests.SuggestedAction("शर्मा डिस्ट्रीब्यूटर्स का ऑर्डर भेजें", "inventory")
                );
            }
            return new Requests.ChatResponseDto(
                    String.format(
                            "Inventory alert: %d items currently need restocking.\n" +
                                    "• 📦 **Parle-G Biscuits**: Current stock is **%d**. Reorder 24 units from Sharma Distributors before the 5 PM evening rush.",
                            lowOrOut, parleStock),
                    new Requests.SuggestedAction("Review order with Sharma Dist.", "inventory")
            );
        }

        if (isHindi) {
            return new Requests.ChatResponseDto(
                    String.format(
                            "नमस्ते रमेश जी! अन्नपूर्णा किराना का लाइव डेटा:\n" +
                                    "• 📊 **आज की बिक्री**: ₹%.0f\n" +
                                    "• 📒 **कुल बकाया उधार**: ₹%.0f (ओवरड्यू: ₹%.0f)\n" +
                                    "• 📦 **आउट ऑफ स्टॉक आइटम**: %d",
                            t.cashSales(), t.outstanding(), t.overdueAmount(), t.totalStockoutItems()),
                    null
            );
        }
        return new Requests.ChatResponseDto(
                String.format(
                        "Hello Ramesh ji! Here is Annapurna Kirana's live backend snapshot:\n" +
                                "• 📊 **Today's Sales**: ₹%.0f\n" +
                                "• 📒 **Total Udhaar Outstanding**: ₹%.0f (Overdue: ₹%.0f across %d customers)\n" +
                                "• 📦 **Out-of-stock Items**: %d",
                        t.cashSales(), t.outstanding(), t.overdueAmount(), t.overdueCount(), t.totalStockoutItems()),
                null
        );
    }

    private Requests.SuggestedAction detectSuggestedAction(String query, String reply, boolean isHindi) {
        String combined = (query + " " + reply).toLowerCase(Locale.ROOT);
        if (containsAny(combined, "reorder", "stock", "parle", "distributor", "स्टॉक", "रीस्टॉक", "ऑर्डर")) {
            return new Requests.SuggestedAction(
                    isHindi ? "शर्मा डिस्ट्रीब्यूटर्स का ऑर्डर भेजें" : "Review order with Sharma Dist.",
                    "inventory"
            );
        }
        if (containsAny(combined, "campaign", "lapsed", "inactive", "offer", "10%", "अभियान", "ऑफर")) {
            return new Requests.SuggestedAction(
                    isHindi ? "10% ऑफर अभियान देखें व भेजें" : "Review & launch campaign",
                    "campaign"
            );
        }
        if (containsAny(combined, "udhaar", "udhar", "credit", "remind", "overdue", "उधार", "खाता", "वसूली")) {
            return new Requests.SuggestedAction(
                    isHindi ? "उधार रिमाइंडर देखें व भेजें" : "Review reminders",
                    "udhaar"
            );
        }
        return null;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }
}
