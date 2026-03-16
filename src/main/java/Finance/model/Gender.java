package Finance.model;

/**
 * Enums to represent the possible genders
 */
public enum Gender implements FinanceEnum<Gender> {
	MALE("male"),
	FEMALE("female"),
	OTHER("other"),
	INVALID_GENDER("invalid");

	private final String key;

	Gender(String key) {
		this.key = key;
	}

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
	public static Gender fromString(String str) {
		return FinanceEnum.parseString(str, Gender.class, INVALID_GENDER);
	}

	/** converts enum back into string */
	@Override
	public String toString() {
		switch (this) {
			case MALE:
				return "Male";
			case FEMALE:
				return "Female";
			default:
				return "Other";
		}
	}
}
