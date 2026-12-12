package com.mutualfund.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Date formatting / parsing helpers used across the UI
 */
public final class DateUtil {
    public static final String DISPLAY_DATE = "dd-MM-yyyy";
    public static final String DISPLAY_DATE_TIME = "dd-MM-yyyy HH:mm";
    public static final String ISO_DATE = "yyyy-MM-dd";

    private DateUtil() { }

    public static String format(Date date) {
        return format(date, DISPLAY_DATE);
    }

    public static String formatDateTime(Date date) {
        return format(date, DISPLAY_DATE_TIME);
    }

    public static String format(Date date, String pattern) {
        if (date == null) return "";
        return new SimpleDateFormat(pattern).format(date);
    }

    /**
     * Parse a date typed by the user as dd-MM-yyyy (or yyyy-MM-dd)
     */
    public static Date parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Date is required");
        }
        String value = text.trim();
        String pattern = value.matches("\\d{4}-\\d{2}-\\d{2}") ? ISO_DATE : DISPLAY_DATE;
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setLenient(false);
        try {
            return sdf.parse(value);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date '" + value + "'. Use " + DISPLAY_DATE);
        }
    }

    public static Date startOfMonth() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    public static Date daysAgo(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -days);
        return c.getTime();
    }

    /**
     * Age in completed years on the given date
     */
    public static int ageInYears(Date dateOfBirth, Date on) {
        Calendar dob = Calendar.getInstance();
        dob.setTime(dateOfBirth);
        Calendar now = Calendar.getInstance();
        now.setTime(on);
        int age = now.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (now.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        return age;
    }
}
