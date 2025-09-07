/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoField;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;

/**
 *
 * @author toog
 */
public class DateUtil {

    public static String convertChangedFormatString(String formatFirst, String formatSecond, String value) {
        try {
            if (formatFirst == null)
                formatFirst = "yyyy/MM/dd";
            SimpleDateFormat format1 = new SimpleDateFormat(formatFirst);
            SimpleDateFormat format2 = new SimpleDateFormat(formatSecond);
            Date date = format2.parse(value);
            return format1.format(date);
        } catch (Exception ex) {
            return null;
        }
    }

    public static Date getDateWithoutTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static String convertDateToFormatString(Date date) {
        return convertDateToFormatString(date, null);
    }

    public static String convertDateToFormatStringWithTime(Date date) {
        return convertDateToFormatString(date, "yyyy/MM/dd HH:mm");
    }

    public static String convertDateToFormatString(Date date, String format) {
        if (format == null)
            format = "yyyy/MM/dd";
        DateFormat fromFormat = new SimpleDateFormat(format);
        return fromFormat.format(date);
    }

    public static Date convertStringToDate(String dateString) {
        return convertStringToDate(dateString, null);
    }

    public static Date convertStringToDate(String dateString, String format) {
        if (format == null)
            format = "yyyy/MM/dd";
        try {
            return new SimpleDateFormat(format).parse(dateString);
        } catch (ParseException e) {

        }
        return null;
    }

    public static boolean compareDates(Date firstDate, Date secondDate) {
        if (firstDate == null || secondDate == null)
            return false;
        return compareDate(firstDate, secondDate) == 0;
    }

    public static int compareDate(Date firstDate, Date secondDate) {
        if (firstDate == null || secondDate == null)
            return -1;
        return dateWithTimeZero(firstDate).compareTo(dateWithTimeZero(secondDate));
    }

    public static Date dateWithTimeZero(Date date) {
        Calendar calDate = Calendar.getInstance();
        calDate.setTime(date);
        calDate.set(Calendar.HOUR_OF_DAY, 0);
        calDate.set(Calendar.MINUTE, 0);
        calDate.set(Calendar.SECOND, 0);
        calDate.set(Calendar.MILLISECOND, 0);
        return calDate.getTime();
    }

    public static Date dateWithTimeLast(Date date) {
        Calendar calDate = Calendar.getInstance();
        calDate.setTime(date);
        calDate.set(Calendar.HOUR_OF_DAY, 23);
        calDate.set(Calendar.MINUTE, 59);
        calDate.set(Calendar.SECOND, 59);
        calDate.set(Calendar.MILLISECOND, 0);
        return calDate.getTime();
    }

    public static Date getFirstDateOfMonth(int valueYear, int valueMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, valueYear);
        cal.set(Calendar.MONTH, valueMonth - 1);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMinimum(Calendar.DAY_OF_MONTH));
        return cal.getTime();
    }

    public static Date getEndDateOfMonth(int valueYear, int valueMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, valueYear);
        cal.set(Calendar.MONTH, valueMonth - 1);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        return cal.getTime();
    }

    public static int correctYear(Object value) {
        return correctValue(value, 1900, 1000, 9999);
    }

    public static int correctMonth(Object value) {
        return correctValue(value, 1, 1, 12);
    }

    public static int correctSeason(Object value) {
        return correctValue(value, 1, 1, 4);
    }

    public static int correctHalfYear(Object value) {
        return correctValue(value, 1, 1, 2);
    }

    public static int correctValue(Object objValue, int defaultValue, int minValue, int maxValue) {
        int value = defaultValue;
        try {
            value = Integer.parseInt("" + objValue);
        } catch (Exception ex) {

        }

        if (value >= minValue && value <= maxValue) {
            return value;
        }
        return defaultValue;
    }

    public static int getYear(Date date) {
        return getDateInfo(Calendar.YEAR, date);
    }

    public static int getMonth(Date date) {
        int month = getDateInfo(Calendar.MONTH, date) + 1;
        return month;
    }

    public static int getDayOfMonth(Date date) {
        return getDateInfo(Calendar.DAY_OF_MONTH, date);
    }

    public static int getSeason(Date date) {
        int month = getMonth(date);
        int season = (month - 1) / 3 + 1;
        return season;
    }

    public static int getHalfYear(Date date) {
        int month = getMonth(date);
        int halfYear = (month - 1) / 6 + 1;
        return halfYear;
    }

    private static int getDateInfo(int type, Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(type);
    }

    public static Date addDays(Date date, int days) {
        return addDays(date, days, true);
    }

    public static Date addDays(Date date, int days, boolean withTime) {
        return addDates(Calendar.DATE, days, date, withTime);
    }

    public static Date addMonths(Date date, int months) {
        return addMonths(date, months, true);
    }

    public static Date addMonths(Date date, int months, boolean withTime) {
        return addDates(Calendar.MONTH, months, date, withTime);
    }

    public static Date addYears(Date date, int years) {
        return addYears(date, years, true);
    }

    public static Date addYears(Date date, int years, boolean withTime) {
        return addDates(Calendar.YEAR, years, date, withTime);
    }

    private static Date addDates(int addType, int addDate, Date date, boolean withTime) {
        if (date == null)
            return null;

        ZoneId defaultZoneId = ZoneId.systemDefault();
        Instant instant = date.toInstant();
        if (withTime) {
            LocalDateTime localDateTime = instant.atZone(defaultZoneId).toLocalDateTime();
            switch (addType) {
                case Calendar.YEAR:
                    localDateTime = localDateTime.plusYears(addDate);
                    break;
                case Calendar.MONTH:
                    localDateTime = localDateTime.plusMonths(addDate);
                    break;
                case Calendar.DATE:
                    localDateTime = localDateTime.plusDays(addDate);
                    break;
                case Calendar.HOUR:
                    localDateTime = localDateTime.plusHours(addDate);
                    break;
                case Calendar.MINUTE:
                    localDateTime = localDateTime.plusMinutes(addDate);
                    break;
                case Calendar.SECOND:
                    localDateTime = localDateTime.plusSeconds(addDate);
                    break;
            }
            return Date.from(localDateTime.atZone(defaultZoneId).toInstant());
        } else {
            LocalDate localDate = instant.atZone(defaultZoneId).toLocalDate();
            switch (addType) {
                case Calendar.YEAR:
                    localDate = localDate.plusYears(addDate);
                    break;
                case Calendar.MONTH:
                    localDate = localDate.plusMonths(addDate);
                    break;
                case Calendar.DATE:
                    localDate = localDate.plusDays(addDate);
                    break;
            }
            return Date.from(localDate.atStartOfDay(defaultZoneId).toInstant());
        }
    }

    public static Long diffDate(Date beginDate, Date endDate) {
        long value = endDate.getTime() - beginDate.getTime();
        return value < 0 ? 0 : value;
    }

    public static Long diffDate(Date beginDate) {
        Date endDate = new Date();
        return diffDate(beginDate, endDate);
    }

    public static java.sql.Date toSqlDate(Object obj) {
        if (obj == null) {
            return null;
        }

        if (obj instanceof java.sql.Date) {
            return (java.sql.Date) obj;
        }

        if (obj instanceof java.util.Date) {
            java.util.Date utilDate = (java.util.Date) obj;
            return new java.sql.Date(utilDate.getTime());
        }

        if (obj instanceof LocalDate) {
            return java.sql.Date.valueOf((LocalDate) obj);
        }

        if (obj instanceof String) {
            return asDate((String) obj);
        }

        throw new RuntimeException("Can not convert '" + obj.getClass().getName() + "' object to java.sql.Date!");
    }

    public static String toStr(java.sql.Timestamp timestamp) {
        return toStr(timestamp, "yyyyMMddHHmmssSSS");
    }

    public static String toStr(java.sql.Date date) {
        return toStr(date, "yyyyMMdd");
    }

    public static String toStr(java.util.Date date, String format) {
        if (date == null || format == null) {
            return null;
        }

        SimpleDateFormat sdf = SimpleFormat.getInstance(format);
        return sdf.format(date);
    }

    public static java.sql.Date asDate(String value) {
        return asDate(value, "yyyyMMdd");
    }

    public static java.sql.Date asDate(String value, String format) {
        if (value == null || format == null) {
            return null;
        }

        if ("".equals(value)) {
            return null;
        }

        if ("null".equals(value)) {
            return null;
        }

        SimpleDateFormat sdf = SimpleFormat.getInstance(format);
        sdf.setLenient(false);
        try {
            java.util.Date d = sdf.parse(value);
            return new java.sql.Date(d.getTime());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static java.sql.Timestamp asTimestamp(String value) {
        return asTimestamp(value, "yyyyMMddHHmmssSSS");
    }

    public static java.sql.Timestamp asTimestamp(String value, String format) {
        SimpleDateFormat sdf = SimpleFormat.getInstance(format);
        try {
            java.util.Date d = sdf.parse(value);
            return new java.sql.Timestamp(d.getTime());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static LocalDate convertToLocalDateViaInstant(Date dateToConvert) {
        return dateToConvert.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    public static LocalDateTime convertToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    public static java.sql.Date localDateToDate(LocalDate localDate) {
        return java.sql.Date.valueOf(localDate);
    }

    public static Date localDateToUtilDate(LocalDate localDate) {
        return new Date(java.sql.Date.valueOf(localDate).getTime());
    }

    public static class SimpleFormat extends ThreadLocal<SimpleDateFormat> {

        private static final Map<String, SimpleFormat> SIMPLE_FORMAT_MAP = new ConcurrentHashMap<>();

        public static SimpleDateFormat getInstance(String format) {
            SimpleFormat sf = SIMPLE_FORMAT_MAP.get(format);
            if (sf == null) {
                sf = new SimpleFormat(format);
                SIMPLE_FORMAT_MAP.put(format, sf);
            }

            return sf.get();
        }

        /*
         * Instance members
         */
        private String format;

        public SimpleFormat(String format) {
            this.format = format;
        }

        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat(format);
        }
    }

    public static int daysBetween(java.sql.Date src, java.sql.Date trg) {
        LocalDate _src = src.toLocalDate();
        LocalDate _trg = trg.toLocalDate();

        long days = _src.getLong(ChronoField.EPOCH_DAY) - _trg.getLong(ChronoField.EPOCH_DAY);
        return (int) Math.abs(days);
    }

    public static int daysBetween(Date src, Date trg) {
        return daysBetween(toSqlDate(src), toSqlDate(trg));
    }

    public static Date getT2Day() {
        Date targetDateTmp = new Date();
        int day = targetDateTmp.getDay();

        int addIndex = 2;

        if (day == 4 || day == 5) {
            addIndex = 4;
        }

        targetDateTmp.setDate(targetDateTmp.getDate() + addIndex);

        return targetDateTmp;
    }

    public static Date truncateDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTime();
    }

    /**
     * Аливаа хугацааг хүн ойлгох хэлбэрт оруулахад ашиглана. Хөгжүүлэгчид
     * дотооддоо ашиглахад зориулсан болно.
     *
     * @author Ganbat Bayarbaatar
     * @Date 2015/04/04
     */
    public static enum TimeUnit {
        NANO_SEC(1, 0, true, "ns"),
        MICRO_SEC(1000, 1, true, "µs"),
        MILLI_SEC(1000, 2, true, "ms"),
        SEC(1000, 3, true, " сек"),
        MIN(60, 4, false, " мин"),
        HOUR(60, 5, false, " цаг"),
        DAY(24, 6, false, " өдөр"),
        MONTH(30, 7, false, " сар");

        private static final NumberFormat NUMBER_FORMAT = new DecimalFormat("0.#");

        private TimeUnit(long magnitude, int order, boolean fraction, String symbol) {
            this.magnitude = magnitude;
            this.order = order;
            this.fraction = fraction;
            this.symbol = symbol;
        }

        public final long magnitude;
        public final int order;
        public final boolean fraction;
        public final String symbol;

        public String toStr(long value) {
            return timeToStr(value, 1, this);
        }

        public static TimeUnit byOrder(int order) {
            for (TimeUnit unit : values()) {
                if (unit.order == order) {
                    return unit;
                }
            }

            return null;
        }

        public static String nanoToStr(long ns) {
            return timeToStr(ns, 1, TimeUnit.NANO_SEC);
        }

        public static String milliToStr(long ns) {
            return timeToStr(ns, 1, TimeUnit.MILLI_SEC);
        }

        private static String timeToStr(long value, long curMagnitude, TimeUnit unit) {
            long aValue = Math.abs(value);
            TimeUnit next = TimeUnit.byOrder(unit.order + 1);
            if (next != null) {
                if (aValue / curMagnitude >= next.magnitude) {
                    return timeToStr(value, curMagnitude * next.magnitude, next);
                }
            }

            long div = aValue / curMagnitude;
            long rem = aValue % curMagnitude;

            StringBuilder str = new StringBuilder();
            if (value < 0L) {
                str.append("-");
            }
            str.append(div);

            if (unit.fraction) {
                rem = (rem * 10) / curMagnitude;
                if (rem != 0L) {
                    str.append(".");
                    str.append(rem);
                }

                str.append(unit.symbol);
                return str.toString();
            }

            str.append(unit.symbol);
            if (rem == 0L) {
                return str.toString();
            }

            long mag = curMagnitude / unit.magnitude;
            rem = rem / mag;
            if (rem != 0) {
                TimeUnit prev = TimeUnit.byOrder(unit.order - 1);
                str.append(" ");
                str.append(rem);
                str.append(prev.symbol);
            }

            return str.toString();
        }

    }

}
