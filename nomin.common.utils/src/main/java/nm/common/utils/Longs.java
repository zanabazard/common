package nm.common.utils;

public class Longs {

	public static boolean isNullorZero(Long value) {
		return value == null || value.compareTo(Long.parseLong("0")) == 0;
	}

	public static boolean compareLongs(Long firstValue, Long secondValue) {
		return getNotNullValue(firstValue).compareTo(getNotNullValue(secondValue)) == 0;
	}

	public static Long getNotNullValue(Long value) {
		return value == null ? 0 : value;
	}

	public static Long createLong(Object obj) {
		try {
			return Long.parseLong(obj + "");
		} catch (Exception e) {
			return 0L;
		}
	}
}
