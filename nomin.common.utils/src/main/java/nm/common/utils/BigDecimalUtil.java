/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalUtil {

    public static final int SCALE = 6;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    public static BigDecimal add(Object value_1, Object value_2) {
        return add(value_1, value_2, SCALE);
    }

    public static BigDecimal add(Object value_1, Object value_2, int scale) {
        BigDecimal returnValue = (value_1 == null && value_2 == null) ? null
                : nullToZero(value_1).add(nullToZero(value_2));
        return setScale(returnValue, scale);
    }

    public static BigDecimal subtract(Object value_1, Object value_2) {
        return subtract(value_1, value_2, SCALE);
    }

    public static BigDecimal subtract(Object value_1, Object value_2, int scale) {
        BigDecimal returnValue = (value_1 == null && value_2 == null) ? null
                : nullToZero(value_1).subtract(nullToZero(value_2));
        return setScale(returnValue, scale);
    }

    public static BigDecimal multiply(Object value_1, Object value_2) {
        return multiply(value_1, value_2, SCALE);
    }

    public static BigDecimal multiply(Object value_1, Object value_2, int scale) {
        BigDecimal returnValue = (value_1 == null && value_2 == null) ? null
                : nullToZero(value_1).multiply(nullToZero(value_2));
        return setScale(returnValue, scale);
    }

    public static BigDecimal divide(Object value_1, Object value_2) {
        return divide(value_1, value_2, SCALE);
    }

    public static BigDecimal divide(Object value_1, Object value_2, int scale) {
        BigDecimal returnValue = (value_1 == null || value_2 == null)
                ? null
                : nullToZero(value_1).divide(nullToOne(value_2), scale, ROUNDING_MODE);
        return returnValue;
    }

    public static BigDecimal percent(Object value_1, Object value_2) {
        BigDecimal returnValue = (value_1 == null || value_2 == null) ? null
                : divide(multiply(value_1, value_2), "100");
        return setScale(returnValue);
    }

    public static BigDecimal remainder(Object value_1, Object value_2) {
        BigDecimal returnValue = (value_1 == null || value_2 == null) ? null
                : nullToZero(value_1).remainder(nullToZero(value_2));
        return setScale(returnValue);
    }

    public static int compareTo(Object value_1, Object value_2) {
        int returnValue = (value_1 == null && value_2 == null) ? 0 : nullToZero(value_1).compareTo(nullToZero(value_2));
        return returnValue;
    }

    public static boolean equals(Object value_1, Object value_2) {
        boolean returnValue = (value_1 == null && value_2 == null) ? true
                : nullToZero(value_1).equals(nullToZero(value_2));
        return returnValue;
    }

    public static BigDecimal setScale(Object value) {
        return setScale(value, SCALE);
    }

    public static BigDecimal setScale(Object value, int scale) {
        return setScale(value, scale, ROUNDING_MODE);
    }

    public static BigDecimal setScale(Object value, int scale, RoundingMode pRoundingMode) {
        BigDecimal bigdecimal = parseToBigDecimal(value, BigDecimal.ZERO, scale, pRoundingMode);
        return value == null ? null : bigdecimal;
    }

    public static BigDecimal negate(BigDecimal value) {
        return value == null ? null : value.negate();
    }

    public static BigDecimal zeroToNull(Object value) {
        BigDecimal bigdecimal = parseToBigDecimal(value, BigDecimal.ZERO);
        return (bigdecimal == null || bigdecimal.compareTo(BigDecimal.ZERO) == 0) ? null : bigdecimal;
    }

    public static BigDecimal nullToZero(Object value) {
        return parseToBigDecimal(value, BigDecimal.ZERO);
    }

    public static BigDecimal nullToOne(Object value) {
        BigDecimal bigDecimal = nullToZero(value);
        return bigDecimal.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ONE : bigDecimal;
    }

    public static BigDecimal parseToBigDecimal(Object value) {
        return parseToBigDecimal(value, null);
    }

    public static BigDecimal parseToBigDecimal(Object value, BigDecimal defaultValue) {
        return parseToBigDecimal(value, defaultValue, BigDecimalUtil.SCALE, BigDecimalUtil.ROUNDING_MODE);
    }

    public static BigDecimal parseToBigDecimal(Object value, BigDecimal defaultValue, int scale) {
        return parseToBigDecimal(value, defaultValue, scale, BigDecimalUtil.ROUNDING_MODE);
    }

    public static BigDecimal parseToBigDecimal(Object value, BigDecimal defaultValue, int scale,
            RoundingMode roundingMode) {

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Number) {
            if (value instanceof BigDecimal) {
                return ((BigDecimal) value).setScale(scale, roundingMode);
            } else {
                BigDecimal.valueOf(((Number) value).doubleValue()).setScale(scale, roundingMode);
            }
        }

        try {
            String stringValue = value.toString().replace(",", "");
            BigDecimal bigDecimal = new BigDecimal(stringValue);
            if (bigDecimal != null) {
                bigDecimal = bigDecimal.setScale(scale, roundingMode);
            }
            return bigDecimal;
        } catch (NumberFormatException ex) {
        }

        return defaultValue;
    }

    public static BigDecimal min(BigDecimal src, BigDecimal trg) {
        BigDecimal value = compare(src, trg) > 0 ? trg : src;
        return value != null ? value : BigDecimal.ZERO;
    }

    public static BigDecimal max(BigDecimal src, BigDecimal trg) {
        BigDecimal value = compare(src, trg) > 0 ? src : trg;
        return value != null ? value : BigDecimal.ZERO;
    }

    // https://math.stackexchange.com/questions/18464/is-positive-the-same-as-non-negative
    public static boolean isNeg(BigDecimal value) {
        return compare(value, BigDecimal.ZERO) < 0;
    }

    // https://math.stackexchange.com/questions/18464/is-positive-the-same-as-non-negative
    public static boolean isPos(BigDecimal value) {
        return compare(value, BigDecimal.ZERO) > 0;
    }

    public static boolean isZero(BigDecimal value) {
        return isZero(value, SCALE, ROUNDING_MODE);
    }

    public static boolean isZero(BigDecimal value, int scale, RoundingMode rMode) {
        value = adjScale(value, scale, rMode);
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    public static BigDecimal adjScale(BigDecimal value) {
        return adjScale(value, SCALE, ROUNDING_MODE);
    }

    public static BigDecimal adjScale(BigDecimal value, int scale, RoundingMode rMode) {
        value = value != null ? value : BigDecimal.ZERO;
        return value.setScale(scale, rMode);
    }

    public static int compare(BigDecimal src, BigDecimal trg) {
        if ((src == null) && (trg == null)) {
            return 0;
        }

        if (src == null) {
            return -1;
        }

        if (trg == null) {
            return 1;
        }

        return src.compareTo(trg);
    }
}
