package com.kokankatta.common.util;

import com.kokankatta.common.constants.AppConstants;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateTimeUtils {

    private static final ZoneId IST_ZONE = ZoneId.of(AppConstants.DEFAULT_TIMEZONE);
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateTimeUtils() {
    }

    public static LocalDate todayIst() {
        return LocalDate.now(IST_ZONE);
    }

    public static String todayIsoString() {
        return todayIst().format(ISO_DATE);
    }
}
