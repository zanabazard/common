/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author toog
 */
public class NumberUtil {

    public static String toStr(Number value, String format) {
        return NumberFormat.getInstance(format).format(value);
    }

    public static BigDecimal nonNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    public static class NumberFormat extends ThreadLocal<DecimalFormat> {

        private static final Map<String, NumberFormat> SIMPLE_FORMAT_MAP = new ConcurrentHashMap<>();

        public static DecimalFormat getInstance(String format) {
            NumberFormat sf = SIMPLE_FORMAT_MAP.get(format);
            if (sf == null) {
                sf = new NumberFormat(format);
                SIMPLE_FORMAT_MAP.put(format, sf);
            }

            return sf.get();
        }

        /*
         * Instance members
         */
        private String format;

        public NumberFormat(String format) {
            this.format = format;
        }

        @Override
        protected DecimalFormat initialValue() {
            return new DecimalFormat(format);
        }
    }

    public static Integer convertToInteger(Object value) {

        if (value == null) {
            return 0;
        }

        String strValue = String.valueOf(value);
        if (strValue.contains(".")) {
            return (int) Double.parseDouble(strValue);
        } else {
            return Integer.parseInt(String.valueOf(value));
        }
    }

    public static Double convertToDouble(Object value) {
        if (value == null) {
            return 0d;
        }

        return Double.parseDouble(String.valueOf(value));
    }

    public static BigDecimal convertToBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(String.valueOf(value));
    }

    public static BigInteger convertToBigInteger(Object value) {
        if (value == null) {
            return BigInteger.ZERO;
        }

        return new BigInteger(String.valueOf(value));
    }

    public static Long convertToLong(Object value) {
        if (value == null) {
            return 0L;
        }

        return Long.valueOf(String.valueOf(value));
    }

    public static double round(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }

        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }

    public static String generateRandomNumber() {
        Random rand = new Random();
        int randomNum = rand.nextInt((999999 - 111111) + 1) + 111111;
        String text = String.valueOf(randomNum);

        return text;
    }

    public static String generateRandomNumberSize(Integer size1, Integer size) {
        Random rand = new Random();
        int randomNum = rand.nextInt((size1 - size) + 1) + size;
        String text = String.valueOf(randomNum);

        return text;
    }

    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return false;
        } catch (NullPointerException e) {
            return false;
        }
        return true;
    }
}
