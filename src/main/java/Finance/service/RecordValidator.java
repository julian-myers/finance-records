package Finance.service;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;
import java.time.LocalDate;

/**
 * Used to validate the fields of the builder as the FinanceRecord is being
 * built.
 */
public class RecordValidator implements FinanceConstants {

	public enum Reason {
		USER_ID,
		AGE,
		GENDER,
		EDUCATION_LEVEL,
		EMPLOYMENT_STATUS,
		JOB_TITLE,
		MONTHLY_INCOME,
		MONTHLY_EXPENSES,
		SAVINGS,
		HAS_LOAN,
		LOAN_TYPE,
		LOAN_AMOUNT,
		LOAN_TERM_MONTHS,
		MONTHLY_EMI,
		LOAN_INTEREST_RATE,
		DEBT_TO_INCOME_RATIO,
		CREDIT_SCORE,
		SAVINGS_TO_INCOME_RATIO,
		REGION,
		RECORD_DATE,
	}

	private MUArray<Reason> reasons;

	public RecordValidator() {
		this.reasons = new MUArray<>(Reason.values().length);
	}

	public boolean validate(FinanceRecordBuilder builder) {
		return isValidUserID(builder)
				&& isValidGender(builder)
				&& isValidEducationLevel(builder)
				&& isValidEmploymentStatus(builder)
				&& isValidJobTitle(builder)
				&& isValidAge(builder)
				&& isValidMonthlyIncome(builder)
				&& isValidMonthlyExpenses(builder)
				&& isValidMonthlyEMI(builder)
				&& isValidLoanInteresetRatePct(builder)
				&& isValidDebtToIncomeRatio(builder)
				&& isValidSavingsToIncomeRatio(builder)
				&& isValidLoanType(builder)
				&& isValidLoanTerm(builder)
				&& isValidRegion(builder)
				&& isValidCreditScore(builder)
				&& isValidSavings(builder)
				&& isValidLoanAmount(builder)
				&& isValidDate(builder);
	}

	private boolean isValidUserID(FinanceRecordBuilder builder) {
		if (builder.getUserID() != null && builder.getUserID().matches("U\\d+")) {
			return true;
		}
		this.reasons.add(Reason.USER_ID);
		return false;
	}

	private boolean isValidAge(FinanceRecordBuilder builder) {
		if (builder.getAge() >= MIN_AGE && builder.getAge() <= MAX_AGE) {
			return true;
		}
		;
		this.reasons.add(Reason.AGE);
		return false;
	}

	private boolean isValidGender(FinanceRecordBuilder builder) {
		if (builder.getGender() != Gender.INVALID_GENDER) {
			return true;
		}
		this.reasons.add(Reason.GENDER);
		return false;
	}

	private boolean isValidEducationLevel(FinanceRecordBuilder builder) {
		if (builder.getEducationLevel() != EducationLevel.INVALID_EDUCATION_LEVEL) {
			return true;
		}
		this.reasons.add(Reason.EDUCATION_LEVEL);
		return false;
	}

	private boolean isValidEmploymentStatus(FinanceRecordBuilder builder) {
		if (builder.getEmploymentStatus() != EmploymentStatus.INVALID_EMPLOYMENT_STATUS) {
			return true;
		}
		this.reasons.add(Reason.EMPLOYMENT_STATUS);
		return false;
	}

	private boolean isValidJobTitle(FinanceRecordBuilder builder) {
		if (!(builder.getJobTitle() == null || "?".equals(builder.getJobTitle()))) {
			return true;
		}
		this.reasons.add(Reason.JOB_TITLE);
		return false;
	}

	private boolean isValidMonthlyIncome(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getMonthlyIncomeUSD())) {
			return true;
		}
		this.reasons.add(Reason.MONTHLY_INCOME);
		return false;
	}

	private boolean isValidMonthlyExpenses(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getMonthlyExpensesUSD())) {
			return true;
		}
		this.reasons.add(Reason.MONTHLY_EXPENSES);
		return false;
	}

	private boolean isValidSavings(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getSavingsUSD())) {
			return true;
		}
		this.reasons.add(Reason.SAVINGS);
		return false;
	}

	private boolean isValidLoanAmount(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getLoanAmount())) {
			return true;
		}
		this.reasons.add(Reason.LOAN_AMOUNT);
		return false;
	}

	private boolean isValidLoanInteresetRatePct(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getLoanInterestRatePct())) {
			return true;
		}
		this.reasons.add(Reason.LOAN_INTEREST_RATE);
		return false;
	}

	private boolean isValidDebtToIncomeRatio(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getDebtToIncomeRatio())) {
			return true;
		}
		this.reasons.add(Reason.DEBT_TO_INCOME_RATIO);
		return false;
	}

	private boolean isValidSavingsToIncomeRatio(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getSavingsToIncomeRatio())) {
			return true;
		}
		this.reasons.add(Reason.SAVINGS_TO_INCOME_RATIO);
		return false;
	}

	private boolean isValidMonthlyEMI(FinanceRecordBuilder builder) {
		if (checkDoubleFields(builder.getSavingsToIncomeRatio())) {
			return true;
		}
		this.reasons.add(Reason.SAVINGS_TO_INCOME_RATIO);
		return false;
	}

	private boolean isValidLoanType(FinanceRecordBuilder builder) {
		if (builder.getLoanType() != LoanType.INVALID_LOAN_TYPE) {
			return true;
		}
		this.reasons.add(Reason.LOAN_TYPE);
		return false;
	}

	private boolean isValidLoanTerm(FinanceRecordBuilder builder) {
		if (builder.getLoanTermMonths() >= 0) {
			return true;
		}
		this.reasons.add(Reason.LOAN_TERM_MONTHS);
		return false;
	}

	private boolean isValidRegion(FinanceRecordBuilder builder) {
		if (builder.getRegion() != Region.INVALID_REGION) {
			return true;
		}
		this.reasons.add(Reason.REGION);
		return false;
	}

	private boolean isValidDate(FinanceRecordBuilder builder) {
		if (!builder.getRecordDate().isBefore(MIN_RECORD_DATE)
				&& !builder.getRecordDate().isAfter(LocalDate.now())) {
			return true;
		}
		this.reasons.add(Reason.RECORD_DATE);
		return false;
	}

	private boolean isValidCreditScore(FinanceRecordBuilder builder) {
		if (builder.getCreditScore() >= MIN_CREDIT_SCORE
				&& builder.getCreditScore() <= MAX_CREDIT_SCORE) {
			return true;
		}
		this.reasons.add(Reason.CREDIT_SCORE);
		return false;
	}

	/**
	 * Use to check that validity of fields that are doubles.
	 *
	 * @param field one of the FinanceRecord field that stores a double.
	 * @return true if \(field \in \mathbb{R}^+ \cup {0}\) else false (i.e. field <
	 *         0 or NaN).
	 */
	private boolean checkDoubleFields(double field) {
		if (field < 0 || Double.isNaN(field))
			return false;
		return true;
	}

	public MUArray<Reason> getReasons() {
		return reasons;
	}
}
