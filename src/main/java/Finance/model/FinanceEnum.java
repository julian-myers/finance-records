package Finance.model;

/**
 * Enum Interface for unifying and standardizing the set of enums used as fields
 * in FinanceRecord.
 * The parse string method gets called from the .fromString() method in the
 * enums that implements
 * this. Also, allows one to check whether or not an object belongs to this type
 * for type
 * safety/enforcement and cleaner code patterns.
 */
public interface FinanceEnum<E extends Enum<E>> {

	/**
	 * gets the string representation of the enum
	 *
	 * @return enum in string representation.
	 */
	String getKey();

	/**
	 * Default implementation of the fromString method Checks for matching keys from
	 * the enum members
	 * and assigns it a value
	 *
	 * @param str          string to be parsed.
	 * @param enumClass    an enum which implements this interface.
	 * @param invalidValue the enum member which is used for invalid arguments.
	 * @return a member of an enum that implements this interface.
	 */
	static <E extends Enum<E> & FinanceEnum<E>> E parseString(
			String str, Class<E> enumClass, E invalidValue) {
		if (str == null)
			return invalidValue;
		String normalized = str.toLowerCase().trim();
		for (E constant : enumClass.getEnumConstants()) {
			if (constant.getKey().equalsIgnoreCase(normalized)) {
				return constant;
			}
		}
		return invalidValue;
	}
}
