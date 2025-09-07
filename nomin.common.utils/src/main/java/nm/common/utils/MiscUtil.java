/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.math.BigDecimal;

/**
 *
 * @author toog
 */
public class MiscUtil {

    public static int compare(Object src, Object trg) {
        if ((src == null) && (trg == null)) {
            return 0;
        }

        if (src == null) {
            return -1;
        }

        if (trg == null) {
            return 1;
        }

        if (src instanceof String) {
            return ((String) src).compareTo((String) trg);
        }

        if (src instanceof Long) {
            return ((Long) src).compareTo((Long) trg);
        }

        if (src instanceof Integer) {
            return ((Integer) src).compareTo((Integer) trg);
        }

        if (src instanceof Boolean) {
            return ((Boolean) src).compareTo((Boolean) trg);
        }

        if (src instanceof BigDecimal) {
            return ((BigDecimal) src).compareTo((BigDecimal) trg);
        }

        if (src instanceof Double) {
            return ((Double) src).compareTo((Double) trg);
        }

        if (src instanceof java.sql.Date) {
            return ((java.sql.Date) src).compareTo((java.sql.Date) trg);
        }

        if (src instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) src).compareTo((java.sql.Timestamp) trg);
        }

        throw new RuntimeException("AL.Exception : Can not compare [" + src + " : " + trg + "]");
    }

    public static boolean equals(Object src, Object trg) {
        if ((src == null) && (trg == null)) {
            return true;
        }

        if ((src == null) || (trg == null)) {
            return false;
        }

        return src.equals(trg);
    }

    public static boolean in(Object src, Object... values) {
        if (values == null) {
            return equals(src, null);
        }

        for (Object value : values) {
            if (equals(src, value)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isAllNull(Object... values) {
        if (values != null) {
            for (Object value : values) {
                if (value != null) {
                    return false;
                }
            }
        }

        return true;
    }

}
