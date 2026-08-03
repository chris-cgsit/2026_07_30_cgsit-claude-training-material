package at.cgs.training.legacy;

import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    public static long daysBetween(Date from, Date to) {
        long diff = to.getTime() - from.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    public static Date addDays(Date base, int days) {
        return new Date(base.getTime() + ((long) days) * 86400000L);
    }

    public static boolean isLeapYear(int year) {
        if (year % 4 == 0) {
            if (year % 100 == 0) {
                if (year % 400 == 0) {
                    return true;
                } else {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public static int daysInMonth(int year, int month) {
        if (month == 1 || month == 3 || month == 5 || month == 7 || month == 8 || month == 10 || month == 12) {
            return 31;
        } else if (month == 4 || month == 6 || month == 9 || month == 11) {
            return 30;
        } else {
            if (isLeapYear(year)) {
                return 29;
            } else {
                return 28;
            }
        }
    }

    public static Date date(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, day, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    public static String format(Date d) {
        if (d == null) {
            return "-";
        }
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        String day = "" + c.get(Calendar.DAY_OF_MONTH);
        String month = "" + (c.get(Calendar.MONTH) + 1);
        if (day.length() == 1) {
            day = "0" + day;
        }
        if (month.length() == 1) {
            month = "0" + month;
        }
        return day + "." + month + "." + c.get(Calendar.YEAR);
    }

    public static int quarterOf(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        int m = c.get(Calendar.MONTH) + 1;
        if (m < 4) {
            return 1;
        }
        if (m < 7) {
            return 2;
        }
        if (m < 10) {
            return 3;
        }
        return 4;
    }
}
