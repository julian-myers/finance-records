package Finance.model;

/**
 * Enum to represent all possible loan type options.
 */
public enum LoanType implements FinanceEnum<LoanType> {
	CAR("car"),
	HOME("home"),
	EDUCATION("education"),
	BUSINESS("business"),
	NONE("none"),
	INVALID_LOAN_TYPE("invalid");

	private final String key;

	LoanType(String key) {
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
	public static LoanType fromString(String str) {
		return FinanceEnum.parseString(str, LoanType.class, INVALID_LOAN_TYPE);
	}

	/**
	 * Convert member of enum into its string representation.
	 * 
	 * @return String
	 */
	@Override
	public String toString() {
		switch (this) {
			case CAR:
				return "Car";
			case HOME:
				return "Home";
			case EDUCATION:
				return "Education";
			case BUSINESS:
				return "Business";
			default:
				return "None";
		}
	}
}
