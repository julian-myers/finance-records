package Finance.model;

// import com.example.app.interfaces.FinanceEnum;

public enum Region implements FinanceEnum<Region> {
	NORTH_AMERICA("north america"),
	AFRICA("africa"),
	EUROPE("europe"),
	ASIA("asia"),
	OTHER("other"),
	INVALID_REGION("invalid");

	private final String key;

	Region(String key) {
		this.key = key;
	}

	/**
	 * gets the key representation of the enum member
	 * 
	 * @return String from of enum member
	 */
	@Override
	public String getKey() {
		return key;
	}

	/**
	 * Parses a string and determines which member it to.
	 * 
	 * @return one of the enum members
	 */
	public static Region fromString(String str) {
		return FinanceEnum.parseString(str, Region.class, INVALID_REGION);
	}

	/**
	 * Gets a more displayed orientated version of the string representation of the
	 * enum member for console output.
	 *
	 * @return a String representation of an enum member
	 */
	@Override
	public String toString() {
		switch (this) {
			case NORTH_AMERICA:
				return "North America";
			case AFRICA:
				return "Africa";
			case EUROPE:
				return "Europe";
			case ASIA:
				return "Asia";
			default:
				return "Other";
		}
	}
}
