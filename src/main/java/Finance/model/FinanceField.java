package Finance.model;

/** Enumeration of the finance fields that represent columns of a csv. */
public enum FinanceField {
	USER_ID(0),
	AGE(1),
	GENDER(2),
	EDUCATION_LEVEL(3),
	EMPLOYMENT_STATUS(4),
	JOB_TITLE(5),
	MONTHLY_INCOME(6),
	MONTHLY_EXPENSES(7),
	SAVINGS(8),
	HAS_LOAN(9),
	LOAN_TYPE(10),
	LOAN_AMOUNT(11),
	LOAN_TERM_MONTHS(12),
	MONTHLY_EMI(13),
	LOAN_INTEREST_RATE(14),
	DEBT_TO_INCOME_RATIO(15),
	CREDIT_SCORE(16),
	SAVINGS_TO_INCOME_RATIO(17),
	REGION(18),
	RECORD_DATE(19),
	CURRENT_DEBT(20),
	CURRENT_SAVINGS(21),
	FLAGS(22);

	private final int index;

	FinanceField(int index) {
		this.index = index;
	}

	public static FinanceField fromIndex(int index) {
		for (FinanceField field : values()) {
			if (field.index == index)
				return field;
		}
		throw new IllegalArgumentException("Invalid field index: " + index);
	}

	@Override
	public String toString() {
		switch (this) {
			case USER_ID:
				return "User ID";
			case AGE:
				return "Age";
			case GENDER:
				return "Gender";
			case EDUCATION_LEVEL:
				return "Education Level";
			case EMPLOYMENT_STATUS:
				return "Employment Status";
			case JOB_TITLE:
				return "Job Title";
			case MONTHLY_INCOME:
				return "Monthly Income";
			case MONTHLY_EXPENSES:
				return "Monthly Expenses";
			case SAVINGS:
				return "Savings";
			case HAS_LOAN:
				return "Has Loan";
			case LOAN_TYPE:
				return "Loan Type";
			case LOAN_AMOUNT:
				return "Loan Amount";
			case LOAN_TERM_MONTHS:
				return "Loan Term";
			case MONTHLY_EMI:
				return "Monthly Installments";
			case LOAN_INTEREST_RATE:
				return "Loan Interest Rate";
			case DEBT_TO_INCOME_RATIO:
				return "Debt To Income Ratio";
			case CREDIT_SCORE:
				return "Credit Score";
			case SAVINGS_TO_INCOME_RATIO:
				return "Savings to Income Ratio";
			case REGION:
				return "Region";
			case RECORD_DATE:
				return "Record Date";
			case CURRENT_DEBT:
				return "Current Debt";
			case CURRENT_SAVINGS:
				return "Current Savings";
			case FLAGS:
				return "Account Flags";
			default:
				throw new IllegalArgumentException();
		}
	}

	/**
	 * Static overload of toIndex().
	 *
	 * @param field on of the enum members.
	 * @return the index/ordinal of the enum member.
	 */
	public static int toIndex(FinanceField field) {
		return field.ordinal();
	}

	/**
	 * Non-static variation.
	 *
	 * @return the index/ordinal of the enum.
	 */
	public int toIndex() {
		// I suppose this is totally unnecessary since we're just calling ordinal.
		// On the other hand, I believe that the word index is a little more appropriate
		// and descriptive than the word ordinal here.
		return this.ordinal();
	}
}
