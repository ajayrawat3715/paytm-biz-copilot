package com.paytmbiz.copilot.util;

import java.time.LocalDate;
import java.time.ZoneId;

public final class IstDateUtil {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private IstDateUtil() {}

    public static String istToday() {
        return LocalDate.now(IST_ZONE).toString();
    }

    public static String istDaysFromToday(int days) {
        return LocalDate.now(IST_ZONE).plusDays(days).toString();
    }
}
