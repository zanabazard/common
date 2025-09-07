package nm.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Tax {

	public static BigDecimal hundred = BigDecimals.createBigdecimal("100");

	/** NUATIIN DUN */
	public static BigDecimal getVatAmount(BigDecimal amount, BigDecimal percent) {
		if (BigDecimals.isNullorZero(amount) || BigDecimals.isNullorZero(percent))
			return BigDecimal.ZERO;
		return amount.multiply(percent).divide((hundred.add(percent)), 2, RoundingMode.HALF_UP); // 1000 * 10/(100 + 10)
	}

	/** NUATGUI DUN */
	public static BigDecimal getNonVatAmount(BigDecimal amount, BigDecimal percent) {
		if (BigDecimals.isNullorZero(amount) || BigDecimals.isNullorZero(percent))
			return BigDecimal.ZERO;
		return amount.subtract(getVatAmount(amount, percent));
	}
}
