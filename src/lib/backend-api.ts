import type { PaymentMode, UdharEntry } from "./khata";
import type { InventoryItem } from "./mock-data";
import type { CustomerRecord } from "./kirana-context";
import type { ChatResponse, LanguageMode } from "./copilot-ai";

export interface BackendDashboardResponse {
  shop: {
    name: string;
    area: string;
    owner: string;
    initial: string;
  };
  customers: CustomerRecord[];
  inventory: InventoryItem[];
  khataEntries: UdharEntry[];
  activeCampaigns: Record<string, boolean>;
  autopilotCompleted: boolean;
  totals: Record<string, number>;
}

export function getSpringBootBaseUrl(): string | null {
  try {
    if (typeof import.meta !== "undefined" && import.meta.env) {
      const configured = (import.meta.env as Record<string, string | undefined>)["VITE_API_BASE_URL"];
      if (configured && configured.trim()) {
        return configured.trim().replace(/\/$/, "");
      }
    }
    if (typeof window !== "undefined") {
      const host = window.location.hostname;
      if (host === "localhost" || host === "127.0.0.1") {
        return "http://localhost:8080";
      }
    }
  } catch {
    // ignore
  }
  return null;
}

async function springRequest<T>(path: string, options: RequestInit = {}): Promise<T | null> {
  const baseUrl = getSpringBootBaseUrl();
  if (!baseUrl) return null;

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 3500);

  try {
    const res = await fetch(`${baseUrl}${path}`, {
      ...options,
      signal: controller.signal,
      headers: {
        "Content-Type": "application/json",
        ...(options.headers || {}),
      },
    });
    if (!res.ok) return null;
    return (await res.json()) as T;
  } catch {
    return null;
  } finally {
    clearTimeout(timeoutId);
  }
}

export const springBackendApi = {
  getDashboard: () => springRequest<BackendDashboardResponse>("/api/dashboard"),
  resetState: () =>
    springRequest<BackendDashboardResponse>("/api/state/reset", { method: "POST" }),
  addUdhar: (payload: {
    customer: string;
    phone: string;
    amount: number;
    items: string;
    dueDays?: number;
    dueOn?: string;
  }) =>
    springRequest<BackendDashboardResponse>("/api/udhar", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  recordRepayment: (customerIdOrName: string, amount: number, mode: PaymentMode) =>
    springRequest<BackendDashboardResponse>(
      `/api/udhar/${encodeURIComponent(customerIdOrName)}/repayments`,
      {
        method: "POST",
        body: JSON.stringify({ amount, mode }),
      },
    ),
  applyVoiceTransaction: (payload: {
    customer: string;
    items: string;
    amount: number;
    type: "credit" | "payment";
  }) =>
    springRequest<BackendDashboardResponse>("/api/voice-transactions", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  restockInventory: (itemId: string, quantity?: number) =>
    springRequest<BackendDashboardResponse>(
      `/api/inventory/${encodeURIComponent(itemId)}/restock`,
      {
        method: "POST",
        body: JSON.stringify({ quantity }),
      },
    ),
  launchCampaign: (campaignId: string) =>
    springRequest<BackendDashboardResponse>(
      `/api/campaigns/${encodeURIComponent(campaignId)}/launch`,
      { method: "POST" },
    ),
  remindCustomer: (customerId: string, optimisticCollect: boolean) =>
    springRequest<BackendDashboardResponse>(
      `/api/customers/${encodeURIComponent(customerId)}/remind`,
      {
        method: "POST",
        body: JSON.stringify({ optimisticCollect }),
      },
    ),
  remindAllOverdue: (optimisticCollect: boolean) =>
    springRequest<{ count: number; totalAmount: number; dashboard: BackendDashboardResponse }>(
      "/api/customers/remind-overdue",
      {
        method: "POST",
        body: JSON.stringify({ optimisticCollect }),
      },
    ),
  approveAutopilot: () =>
    springRequest<BackendDashboardResponse>("/api/autopilot/approve", { method: "POST" }),
  copilotChat: (payload: { query: string; lang: LanguageMode; shopContext?: string }) =>
    springRequest<ChatResponse>("/api/copilot/chat", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
};
