package nm.common.utils;

public class Strings {

    public static final String ZERO = "0";
    private static final int PAD_LIMIT = 8192;

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.isEmpty() || "".equals(value) || value == null;
    }

    public static String createString(Object value) {
        return value == null ? "" : value.toString();
    }

    public static String booleanValue(boolean value) {
        return value ? Tools.Y : Tools.N;
    }

    public static boolean checkBoolean(String value) {
        return isNullOrEmpty(value) ? false : value.equals(Tools.Y);
    }

    public static int convertYesNoToInt(String value) {
        return Tools.Y.equals(value) ? 1 : 0;
    }

    public static String clearValue(String value) {
        return value == null ? "" : value;
    }

    public static String clearNullValue(Object value) {
        return value == null ? "null" : value.toString();
    }

    public static String leftPad(final String str, final int size, String padStr) {
        if (str == null) {
            return null;
        }
        if (isNullOrEmpty(padStr)) {
            padStr = ZERO;
        }
        final int padLen = padStr.length();
        final int strLen = str.length();
        final int pads = size - strLen;
        if (pads <= 0) {
            return str; // returns original String when possible
        }
        if (padLen == 1 && pads <= PAD_LIMIT) {
            return leftPad(str, size, padStr.charAt(0));
        }

        if (pads == padLen) {
            return padStr.concat(str);
        } else if (pads < padLen) {
            return padStr.substring(0, pads).concat(str);
        } else {
            final char[] padding = new char[pads];
            final char[] padChars = padStr.toCharArray();
            for (int i = 0; i < pads; i++) {
                padding[i] = padChars[i % padLen];
            }
            return new String(padding).concat(str);
        }
    }

    private static String leftPad(final String str, final int size, final char padChar) {
        if (str == null) {
            return null;
        }
        final int pads = size - str.length();
        if (pads <= 0) {
            return str; // returns original String when possible
        }
        if (pads > PAD_LIMIT) {
            return leftPad(str, size, String.valueOf(padChar));
        }
        return repeat(padChar, pads).concat(str);
    }

    private static String repeat(final char ch, final int repeat) {
        if (repeat <= 0) {
            return "";
        }
        final char[] buf = new char[repeat];
        for (int i = repeat - 1; i >= 0; i--) {
            buf[i] = ch;
        }
        return new String(buf);
    }

    public static String subString(String value, int lenght) {
        return subString(value, 0, lenght);
    }

    public static String subString(String value, int beginIndex, int endIndex) {
        if (isNullOrEmpty(value))
            return "";
        int length = value.length();
        beginIndex = length - 1 <= beginIndex ? length - 1 : beginIndex; /** beginIndex 0 OOS EHELDEG */
        endIndex = length <= endIndex ? length : endIndex;
        if (endIndex == 0)
            return "";
        if (endIndex < beginIndex)
            endIndex = beginIndex;
        return value.substring(beginIndex, endIndex);
    }

    public static String ConvertToPassword(String password) {
        if (isNullOrEmpty(password))
            return "";
        String value = "";
        for (char c : password.toCharArray()) {
            value += (char) (c ^ 27);
        }
        return value;
    }

    public static String decodePassword(String password) {
        if (isNullOrEmpty(password))
            return "";
        String value = "";
        for (char c : password.toCharArray()) {
            value += (char) (27 ^ c);
        }
        return value;
    }

    // public static void main(String[] args ) {

    // }
}
