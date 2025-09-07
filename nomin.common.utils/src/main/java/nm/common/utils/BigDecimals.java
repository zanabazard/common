package nm.common.utils;

import java.math.BigDecimal;
import java.util.function.BinaryOperator;

/**
 * BigDecimal класс дээр хийгддэг үйлдлүүдийг хялбарчилсан функцүүдийг агуулсан
 * класс *
 * 
 * @author Nomin Holding LLC
 * @version v1.0.0 *
 */
public class BigDecimals {

	public static BinaryOperator<BigDecimal> bigDecimalAddOperator = (p, c) -> p.add(c != null ? c : BigDecimal.ZERO);

	/**
	 * Тухайн value null эсвэл 0 эсэхийг шалгана.
	 * 
	 * @param value BigDecimal тоо байна.
	 * @return true эсвэл false
	 */
	public static boolean isNullorZero(BigDecimal value) {
		return value == null || value.compareTo(BigDecimal.ZERO) == 0;
	}

	/**
	 * Тухайн value null байвал 0 болгож хөрвүүлнэ
	 * 
	 * @param value
	 * @return
	 */
	public static BigDecimal convertNullToZero(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	public static BigDecimal createBigdecimal(Object obj) {
		try {
			return new BigDecimal(obj + "");
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}

	public static boolean compareDecimal(BigDecimal firstValue, BigDecimal secondValue) {
		return convertNullToZero(firstValue).compareTo(convertNullToZero(secondValue)) == 0;
	}

	public static int compareDecimals(BigDecimal firstValue, BigDecimal secondValue) {
		return convertNullToZero(firstValue).compareTo(convertNullToZero(secondValue));
	}
}
