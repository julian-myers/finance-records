package Finance.model;

/**
 * Enum to represent education levels
 */
public enum EducationLevel implements FinanceEnum<EducationLevel> {
	HIGHSCHOOL("high school"),
	BACHELOR("bachelor"),
	MASTER("master"),
	PHD("phd"),
	OTHER("other"),
	INVALID_EDUCATION_LEVEL("invalid");

	private final String key;

	/**
	 * @param key
	 */
	EducationLevel(String key) {
		this.key = key;
	}

	/**
	 * @return string representation of enum member.
	 */
	@Override
	public String getKey() {
		return key;
	}

	/**
	 * Translate a string into a member of this enum.
	 *
	 * @param str string to be parsed into enum member.
	 * @return member of this enum
	 */
	public static EducationLevel fromString(String str) {
		return FinanceEnum.parseString(str, EducationLevel.class, INVALID_EDUCATION_LEVEL);
	}

	/**
	 * Compares two instances of EducationLevel for use in a comparator.
	 * 
	 * @return int
	 */
	public static int compareEducationLevels(EducationLevel level1, EducationLevel level2) {
		int order1 = getOrder(level1);
		int order2 = getOrder(level2);
		return Integer.compare(order1, order2);
	}

	/**
	 * Defines the ordering for EducationLevel enum
	 * 
	 * @return int
	 */
	private static int getOrder(EducationLevel level) {
		switch (level) {
			case INVALID_EDUCATION_LEVEL:
				return -1;
			case OTHER:
				return 0;
			case HIGHSCHOOL:
				return 1;
			case BACHELOR:
				return 2;
			case MASTER:
				return 3;
			case PHD:
				return 4;
			default:
				return 0;
		}
	}

	@Override
	public String toString() {
		switch (this) {
			case HIGHSCHOOL:
				return "High School";
			case BACHELOR:
				return "Bachelor";
			case MASTER:
				return "Master";
			case PHD:
				return "PhD";
			default:
				return "Other";
		}
	}
}
