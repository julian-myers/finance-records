package Finance.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.MUArray;

public final class CSV {

	/**
	 * Parse double without throwing an error/exception
	 * 
	 * @param s string to parse
	 * @return double or NaN
	 */
	public static double parseDoubleOrNaN(String s) {
		try {
			return Double.parseDouble(s);
		} catch (Exception e) {
			return Double.NaN;
		}
	}

	/**
	 * Parse double without throwing an error/exception
	 * 
	 * @param s string to parse
	 * @return double or NaN
	 */
	public static double parseDoubleOrZero(String s) {
		try {
			return Double.parseDouble(s);
		} catch (Exception e) {
			return 0.0;
		}
	}

	/**
	 * Parse int without throwing an exception
	 * 
	 * @param s   string to parse
	 * @param def default val if exception
	 * @return parsed integer or the passed default.
	 */
	public static int parseIntOrDefault(String s, int def) {
		try {
			return Integer.parseInt(s);
		} catch (Exception e) {
			return def;
		}
	}

	/**
	 * Attempts to parse date from list of formatters.
	 * 
	 * @param s date string to parse
	 * @return LocalDate of parsed string or null if not parsed.
	 */
	public static LocalDate parseDate(String s) {
		MUArray<DateTimeFormatter> formatters = new MUArray<>(
				DateTimeFormatter.ISO_LOCAL_DATE_TIME,
				DateTimeFormatter.ofPattern("MM/dd/yyyy"),
				DateTimeFormatter.ofPattern("MM-dd-yyyy"),
				DateTimeFormatter.ofPattern("M/dd/yyyy"),
				DateTimeFormatter.ofPattern("M-dd-yyyy"),
				DateTimeFormatter.ofPattern("dd/MM/yyyy"),
				DateTimeFormatter.ofPattern("dd-MM-yyyy"),
				DateTimeFormatter.ofPattern("yyyy/MM/dd"),
				DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		for (DateTimeFormatter formatter : formatters) {
			try {
				return LocalDate.parse(s, formatter);
			} catch (DateTimeParseException e) {
				continue; // try next format
			}
		}
		return LocalDate.of(2000, 1, 1);
	}

	// magic number abuse
	public static Object parseValueForField(int field, String valueStr) {
		switch (field) {
			case 0, 5 -> {
				return valueStr.trim();
			}
			case 1, 12, 16 -> {
				return Integer.parseInt(valueStr.trim());
			}
			case 2 -> {
				return Gender.fromString(valueStr.trim());
			}
			case 3 -> {
				return EducationLevel.fromString(valueStr.trim());
			}
			case 4 -> {
				return EmploymentStatus.fromString(valueStr.trim());
			}
			case 6, 7, 8, 11, 13, 14, 15, 17, 20, 21 -> {
				return Double.parseDouble(valueStr.trim());
			}
			case 9 -> {
				return (valueStr.trim().toLowerCase().equals("yes")) ? true : false;
			}
			case 10 -> {
				return LoanType.fromString(valueStr.trim());
			}
			case 18 -> {
				return Region.fromString(valueStr.trim());
			}
			case 19 -> {
				return parseDate(valueStr.trim());
			}
			default -> {
				throw new IllegalArgumentException();
			}
		}
	}
}
