package nm.common.utils;

import java.awt.AlphaComposite;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;

public class Tools {

	public static String Added = "Added";
	public static String Modified = "Modified";
	public static String Deleted = "Deleted";
	public static String Unchanged = "Unchanged";
	public static String Y = "Y";
	public static String N = "N";
	public static short IsDeleted = 1;
	public static short IsNotDeleted = 0;
	public static int IsFalse = 0;
	public static int IsTrue = 1;

	public static Long createNewPKey() {
		try {
			Thread.sleep(20);
		} catch (Exception ex) {

		}
		SimpleDateFormat logFormat = new SimpleDateFormat("yyMMddHHmmssSSS");

		Random r = new Random();
		int generateKey = r.nextInt(900) + 100;

		String key = String.format("%s%s", logFormat.format(new Date()), generateKey);
		// String month = cal.get(Calendar.MONTH) < 9 ? "0" + (cal.get(Calendar.MONTH) +
		// 1) : (cal.get(Calendar.MONTH) + 1) + "";
		// String date = cal.get(Calendar.DATE) < 10 ? "0" + (cal.get(Calendar.DATE)) :
		// (cal.get(Calendar.DATE)) + "";
		// String pKey = String.format("%s%s%s%s%s%s%s", cal.get(Calendar.YEAR), month,
		// date, cal.get(Calendar.HOUR), cal.get(Calendar.MINUTE),
		// cal.get(Calendar.SECOND), cal.get(Calendar.MILLISECOND));
		return Long.parseLong(key);
	}

	/**
	 * ijil ner, turultei field-udin utgig 1 object-s nuguud huulah<br>
	 * olnoor ni huulah bol copyValue(List<Object>, List<Object>) method-g
	 * ashiglaarai
	 */
	public static <T> T copyValue(Object from, Class<T> toType, FieldExclusion fieldExclusion) throws Exception {
		List<T> lst = copyValue(Arrays.asList(from), toType, fieldExclusion);
		return lst != null && !lst.isEmpty() ? lst.get(0) : null;
	}

	public static <T> List<T> copyValue(List<?> lstFrom, Class<T> toType, FieldExclusion fieldExclusion)
			throws Exception {
		if (lstFrom == null || lstFrom.isEmpty())
			return null;

		Object from = lstFrom.get(0);
		T to = null;
		Map<Field, Field> fieldMap = getFieldMap(from, toType, fieldExclusion);

		List<T> lst = new ArrayList<>();
		for (int i = 0; i < lstFrom.size(); i++) {
			from = lstFrom.get(i);
			to = toType.getDeclaredConstructor().newInstance();
			for (Map.Entry<Field, Field> entry : fieldMap.entrySet()) {
				entry.getValue().set(to, entry.getKey().get(from));
			}
			lst.add(to);
		}
		return lst;
	}

	private static Map<Field, Field> getFieldMap(Object from, Class<?> toType, FieldExclusion fieldExclusion) {
		Map<Field, Field> fieldMap = new HashMap<>();
		if (from == null || toType == null)
			return fieldMap;

		List<Field> fromFields = new ArrayList<>();
		List<Field> toFields = new ArrayList<>();
		fromFields.addAll(getAllFields(fromFields, from.getClass()));
		toFields.addAll(getAllFields(toFields, toType));

		Field toField = null;
		for (Field fromField : fromFields) {
			fromField.setAccessible(true);
			if ((fromField.getModifiers() & Modifier.STATIC) == Modifier.STATIC ||
					(fromField.getModifiers() & Modifier.TRANSIENT) == Modifier.TRANSIENT ||
					(fromField.getModifiers() & Modifier.FINAL) == Modifier.FINAL)
				continue;

			if (fieldExclusion != null && fieldExclusion.shouldExclude(fromField.getName()))
				continue;

			toField = null;
			for (Field tmpField : toFields) {
				if (!tmpField.getName().toLowerCase().equals(fromField.getName().toLowerCase()))
					continue;
				toField = tmpField;
				break;
			}
			if (toField != null) {
				fromField.setAccessible(true);
				toField.setAccessible(true);
				fieldMap.put(fromField, toField);
			}
		}

		return fieldMap;
	}

	public interface FieldExclusion {
		boolean shouldExclude(String name);
	}

	public static List<Field> getAllFields(List<Field> fields, Class<?> type) {
		fields.addAll(Arrays.asList(type.getDeclaredFields()));

		if (type.getSuperclass() != null) {
			getAllFields(fields, type.getSuperclass());
		}
		return fields;
	}

	private static final String[] tensNames = { "", " арван", " хорин", " гучин", " дөчин", " тавин", " жаран",
			" далан", " наян", " ерэн" };

	private static final String[] numNamesEnd = { "", " нэгэн", " хоёр", " гурван", " дөрвөн", " таван", " зургаан",
			" долоон", " найман", " есөн" };

	private static final String[] numNames = { "", " нэг", " хоёр", " гурван", " дөрвөн", " таван", " зургаан",
			" долоон", " найман", " есөн" };

	private static String convertLessThanOneThousand(int number) {
		String soFar = "";

		if (number < 10) {
			return numNames[number];
		} else if (number % 100 < 10) {
			soFar = numNamesEnd[number % 100];
			number /= 100;
		} else {
			soFar = numNamesEnd[number % 10];
			number /= 10;

			soFar = tensNames[number % 10] + soFar;
			number /= 10;
		}
		if (number == 0)
			return soFar;
		return numNames[number] + " зуун " + soFar;
	}

	public static String currencyToLetterFcy(BigDecimal value, String unitDescription) {

		if (value.equals(BigDecimal.ZERO)) {
			return "тэг";
		}

		String snumber = value.toString();

		String mask = "000000000000.00";
		DecimalFormat df = new DecimalFormat(mask);
		snumber = df.format(value);

		int billions = Integer.parseInt(snumber.substring(0, 3));
		int millions = Integer.parseInt(snumber.substring(3, 6));
		int hundredThousands = Integer.parseInt(snumber.substring(6, 9));
		int thousands = Integer.parseInt(snumber.substring(9, 12));
		int fractions = Integer.parseInt(snumber.substring(13, 15));

		String tradBillions;
		switch (billions) {
			case 0:
				tradBillions = "";
				break;
			case 1:
				tradBillions = convertLessThanOneThousand(billions) + " тэрбум ";
				break;
			default:
				tradBillions = convertLessThanOneThousand(billions) + " тэрбум ";
		}
		String result = tradBillions;

		String tradMillions;
		switch (millions) {
			case 0:
				tradMillions = "";
				break;
			case 1:
				tradMillions = convertLessThanOneThousand(millions) + " сая ";
				break;
			default:
				tradMillions = convertLessThanOneThousand(millions) + " сая ";
		}
		result = result + tradMillions;

		String tradHundredThousands;
		switch (hundredThousands) {
			case 0:
				tradHundredThousands = "";
				break;
			case 1:
				tradHundredThousands = " нэг мянга ";
				break;
			default:
				tradHundredThousands = convertLessThanOneThousand(hundredThousands) + " мянга ";
		}
		result = result + tradHundredThousands;

		String tradThousand;
		tradThousand = convertLessThanOneThousand(thousands);
		result = result + tradThousand + " " + unitDescription + " ";

		if (fractions > 0) {
			String frac = convertLessThanOneThousand(fractions) + " ";
			result += frac;
		}
		result = result.replaceAll("^\\s+", "").replaceAll("\\b\\s{2,}\\b", " ");
		return "(" + result.substring(0, 1).toUpperCase() + result.substring(1, result.length()) + ")";
	}

	public static String currencyToLetter(BigDecimal value) {

		if (value.equals(BigDecimal.ZERO)) {
			return "тэг";
		}

		String snumber = value.toString();

		String mask = "000000000000.00";
		DecimalFormat df = new DecimalFormat(mask);
		snumber = df.format(value);

		int billions = Integer.parseInt(snumber.substring(0, 3));
		int millions = Integer.parseInt(snumber.substring(3, 6));
		int hundredThousands = Integer.parseInt(snumber.substring(6, 9));
		int thousands = Integer.parseInt(snumber.substring(9, 12));
		int fractions = Integer.parseInt(snumber.substring(13, 15));

		String tradBillions;
		switch (billions) {
			case 0:
				tradBillions = "";
				break;
			case 1:
				tradBillions = convertLessThanOneThousand(billions) + " тэрбум ";
				break;
			default:
				tradBillions = convertLessThanOneThousand(billions) + " тэрбум ";
		}
		String result = tradBillions;

		String tradMillions;
		switch (millions) {
			case 0:
				tradMillions = "";
				break;
			case 1:
				tradMillions = convertLessThanOneThousand(millions) + " сая ";
				break;
			default:
				tradMillions = convertLessThanOneThousand(millions) + " сая ";
		}
		result = result + tradMillions;

		String tradHundredThousands;
		switch (hundredThousands) {
			case 0:
				tradHundredThousands = "";
				break;
			case 1:
				tradHundredThousands = " нэг мянга ";
				break;
			default:
				tradHundredThousands = convertLessThanOneThousand(hundredThousands) + " мянга ";
		}
		result = result + tradHundredThousands;

		String tradThousand;
		tradThousand = convertLessThanOneThousand(thousands);
		result = result + tradThousand + " төгрөг ";

		if (fractions > 0) {
			String frac = convertLessThanOneThousand(fractions) + " мөнгө";
			result += frac;
		}
		result = result.replaceAll("^\\s+", "").replaceAll("\\b\\s{2,}\\b", " ");
		result = result.substring(0, 1).toUpperCase() + result.substring(1, result.length());
		return result;
	}

	public static byte[] resizeName(byte[] data, String name) throws Exception {

		String[] array = name.split("\\.");
		String ext = "jpg";
		if (array.length > 0) {
			ext = array[array.length - 1];
		}

		ByteArrayInputStream bis = new ByteArrayInputStream(data);
		BufferedImage rawImage = ImageIO.read(bis);

		int type = rawImage.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : rawImage.getType();
		BufferedImage resizeImageJpg = resizeImageWithHint(rawImage, type);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(resizeImageJpg, ext, baos);
		baos.flush();
		byte[] resizedData = baos.toByteArray();
		return resizedData;
	}

	public static byte[] resize(byte[] data) throws Exception {
		ByteArrayInputStream bis = new ByteArrayInputStream(data);
		BufferedImage rawImage = ImageIO.read(bis);

		int type = rawImage.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : rawImage.getType();
		BufferedImage resizeImageJpg = resizeImageWithHint(rawImage, type);

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(resizeImageJpg, "jpg", baos);
		baos.flush();
		byte[] resizedData = baos.toByteArray();

		if (resizedData.length == 0) {
			baos = new ByteArrayOutputStream();
			ImageIO.write(resizeImageJpg, "png", baos);
			baos.flush();
		}

		return resizedData;
	}

	public static BufferedImage resizeImageWithHint(BufferedImage originalImage, int type) {
		Dimension dimension = new Dimension(originalImage.getWidth(), originalImage.getHeight());
		Dimension size = getScaledDimension(dimension, new Dimension(1500, 1500));

		BufferedImage resizedImage = new BufferedImage((int) size.getWidth(), (int) size.getHeight(), type);

		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, (int) size.getWidth(), (int) size.getHeight(), null);
		g.dispose();
		g.setComposite(AlphaComposite.Src);

		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		return resizedImage;
	}

	public static Dimension getScaledDimension(Dimension imgSize, Dimension boundary) {

		int original_width = imgSize.width;
		int original_height = imgSize.height;
		int bound_width = boundary.width;
		int bound_height = boundary.height;
		int new_width = original_width;
		int new_height = original_height;
		if (original_width > bound_width) {
			new_width = bound_width;
			new_height = (new_width * original_height) / original_width;
		}
		if (new_height > bound_height) {
			new_height = bound_height;
			new_width = (new_height * original_width) / original_height;
		}
		return new Dimension(new_width, new_height);
	}

	public static void main(String[] args) {
		System.out.println(currencyToLetter(new BigDecimal(374856784365.34)));
	}

	public static String returnBeforeSpace(int spaceSize, String value) {
		return String.format("%-" + spaceSize + "s%s", "", value);
	}
	
	public static Long generatePinCode() {
		Random rand = new Random();
		Long pinCode = (long) Math.floor(rand.nextDouble() * 10000);
		if (pinCode < 1000) {
			pinCode += 1000;
		}
		return pinCode;
	}
	
	public static Map<String, String> getLanguageDictionary() {
		Map<String, String> map = new HashMap<>();
		map.put("А", "A");
		map.put("Б", "B");
		map.put("В", "V");
		map.put("Г", "G");
		map.put("Д", "D");
		map.put("Е", "Ye");
		map.put("Ё", "Yo");
		map.put("Ж", "J");
		map.put("З", "Z");
		map.put("К", "K");
		map.put("И", "I");
		map.put("Й", "Y");
		map.put("Л", "L");
		map.put("М", "M");
		map.put("Н", "N");
		map.put("О", "O");
		map.put("Ө", "O");
		map.put("П", "P");
		map.put("Р", "R");
		map.put("С", "S");
		map.put("Т", "T");
		map.put("У", "U");
		map.put("Ү", "U");
		map.put("Ф", "F");
		map.put("Х", "Kh");
		map.put("Ц", "Ts");
		map.put("Ч", "Ch");
		map.put("Ш", "Sh");
		map.put("Щ", "Sh");
		map.put("Ъ", "I");
		map.put("Ы", "I");
		map.put("Ь", "Y");
		map.put("Э", "E");
		map.put("Ю", "Yu");
		map.put("Я", "Ya");
		map.put("а", "a");
		map.put("б", "b");
		map.put("в", "v");
		map.put("г", "g");
		map.put("д", "d");
		map.put("е", "ye");
		map.put("ё", "yo");
		map.put("ж", "j");
		map.put("з", "z");
		map.put("к", "k");
		map.put("и", "i");
		map.put("й", "y");
		map.put("л", "l");
		map.put("м", "m");
		map.put("н", "n");
		map.put("о", "o");
		map.put("ө", "o");
		map.put("п", "p");
		map.put("р", "r");
		map.put("с", "s");
		map.put("т", "t");
		map.put("у", "u");
		map.put("ү", "u");
		map.put("ф", "f");
		map.put("х", "kh");
		map.put("ц", "ts");
		map.put("ч", "ch");
		map.put("ш", "sh");
		map.put("щ", "sh");
		map.put("ъ", "i");
		map.put("ы", "i");
		map.put("ь", "y");
		map.put("э", "e");
		map.put("ю", "yu");
		map.put("я", "ya");
		return map;
	}
}
