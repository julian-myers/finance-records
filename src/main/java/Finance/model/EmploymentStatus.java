package Finance.model;

/**
 * Enum to represent Employment Statuses of records.
 */
public enum EmploymentStatus implements FinanceEnum<EmploymentStatus> {
	EMPLOYED("employed"),
	SELF_EMPLOYED("self-employed"),
	STUDENT("student"),
	UNEMPLOYED("unemployed"),
	INVALID_EMPLOYMENT_STATUS("invalid");

	private final String key;

	EmploymentStatus(String key) {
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
	public static EmploymentStatus fromString(String str) {
		return FinanceEnum.parseString(str, EmploymentStatus.class, INVALID_EMPLOYMENT_STATUS);
	}

	@Override
	public String toString() {
		switch (this) {
			case EMPLOYED:
				return "Employed";
			case SELF_EMPLOYED:
				return "Self-employed";
			case STUDENT:
				return "Student";
			case UNEMPLOYED:
				return "Unemployed";
			default:
				return "Other";
		}
	}
}
