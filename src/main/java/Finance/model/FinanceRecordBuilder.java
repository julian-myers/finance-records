package Finance.model;

import Finance.model.FinanceRecord.Flags;
import Finance.model.structure.MUArray;
import Finance.service.InflationCalculator;
import Finance.service.RecordValidator;
import Finance.util.FinanceConstants;
import java.time.LocalDate;

/** Builder class that allows the fields in FinanceRecord to be immutable. */
public class FinanceRecordBuilder implements FinanceConstants {
	// Java has Optional<T> types similar to Rust. Could be useful?
	private String userID;
	private int age;
	private Gender gender;
	private EducationLevel educationLevel;
	private EmploymentStatus employmentStatus;
	private String jobTitle;
	private double monthlyIncomeUSD;
	private double monthlyExpensesUSD;
	private double savingsUSD;
	private boolean hasLoan;
	private LoanType loanType;
	private double loanAmount;
	private int loanTermMonths;
	private double monthlyEMIUSD;
	private double loanInterestRatePct;
	private double debtToIncomeRatio;
	private int creditScore;
	private double savingsToIncomeRatio;
	private Region region;
	private LocalDate recordDate;
	private double currentDebt;
	private double currentSavings;
	private MUArray<FinanceRecord.Flags> flags;
	private boolean isValid;
	private boolean hasBeenValidated;
	private RecordValidator validator;

	/**
	 * No arg Constructor.
	 *
	 * <p>
	 * Using this constructor does not allow for validation.
	 */
	public FinanceRecordBuilder() {
		this.userID = "";
		this.age = DEFAULT_INT_FIELD_VALUE_ZERO;
		this.gender = Gender.INVALID_GENDER;
		this.educationLevel = EducationLevel.INVALID_EDUCATION_LEVEL;
		this.employmentStatus = EmploymentStatus.INVALID_EMPLOYMENT_STATUS;
		this.jobTitle = "";
		this.monthlyIncomeUSD = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.monthlyExpensesUSD = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.savingsUSD = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.hasLoan = false;
		this.loanType = LoanType.INVALID_LOAN_TYPE;
		this.loanAmount = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.loanTermMonths = DEFAULT_INT_FIELD_VALUE_ZERO;
		this.monthlyEMIUSD = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.loanInterestRatePct = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.debtToIncomeRatio = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.creditScore = DEFAULT_INT_FIELD_VALUE_ZERO;
		this.savingsToIncomeRatio = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.region = Region.INVALID_REGION;
		this.recordDate = DEFAULT_RECORD_DATE;
		this.currentDebt = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.currentSavings = DEFAULT_DOUBLE_FIELD_VALUE_ZERO;
		this.flags = new MUArray<>(FinanceRecord.Flags.values().length);
		this.isValid = false;
		this.hasBeenValidated = false;
		this.validator = null;
	}

	/**
	 * Constructor.
	 *
	 * @param validator Pass an new instance of validator for dependency injection.
	 *                  Previous constructor lead to tight coupling I believe.
	 */
	public FinanceRecordBuilder(RecordValidator validator) {
		this();
		this.validator = validator;
	}

	/**
	 * Set field by passing the field type.
	 *
	 * @param field member of {@link FinanceField}
	 * @param value the value of the field to set.
	 * @return {@link FinanceRecordBuilder}
	 */
	public FinanceRecordBuilder setField(FinanceField field, Object value) {
		switch (field) {
			case USER_ID:
				return this.userID((String) value);
			case AGE:
				return this.age((int) value);
			case GENDER:
				return this.gender((Gender) value);
			case EDUCATION_LEVEL:
				return this.educationLevel((EducationLevel) value);
			case EMPLOYMENT_STATUS:
				return this.employmentStatus((EmploymentStatus) value);
			case JOB_TITLE:
				return this.jobTitle((String) value);
			case MONTHLY_INCOME:
				return this.monthlyIncomeUSD((double) value);
			case MONTHLY_EXPENSES:
				return this.monthlyExpensesUSD((double) value);
			case SAVINGS:
				return this.savingsUSD((double) value);
			case HAS_LOAN:
				return this.hasLoan((boolean) value);
			case LOAN_TYPE:
				return this.loanType((LoanType) value);
			case LOAN_AMOUNT:
				return this.loanAmount((double) value);
			case LOAN_TERM_MONTHS:
				return this.loanTermMonths((int) value);
			case MONTHLY_EMI:
				return this.monthlyEMIUSD((double) value);
			case LOAN_INTEREST_RATE:
				return this.loanInterestRatePct((double) value);
			case DEBT_TO_INCOME_RATIO:
				return this.debtToIncomeRatio((double) value);
			case CREDIT_SCORE:
				return this.creditScore((int) value);
			case SAVINGS_TO_INCOME_RATIO:
				return this.savingsToIncomeRatio((double) value);
			case REGION:
				return this.region((Region) value);
			case RECORD_DATE:
				return this.recordDate((LocalDate) value);
			case CURRENT_DEBT:
				return this.currentDebt((double) value);
			case CURRENT_SAVINGS:
				return this.currentSavings((double) value);
			default:
				throw new IllegalArgumentException();
		}
	}

	/**
	 * Set the builder's user id.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder userID(String userID) {
		this.userID = userID;
		return this;
	}

	/**
	 * Set the builder's age
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder age(int age) {
		this.age = age;
		return this;
	}

	/**
	 * Set the builder's gender
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder gender(Gender gender) {
		this.gender = gender;
		return this;
	}

	/**
	 * Set the builder's education level.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder educationLevel(EducationLevel educationLevel) {
		this.educationLevel = educationLevel;
		return this;
	}

	/**
	 * Set the builder's EmploymentStatus.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder employmentStatus(EmploymentStatus employmentStatus) {
		this.employmentStatus = employmentStatus;
		return this;
	}

	/**
	 * Set the builder's job title.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder jobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
		return this;
	}

	/**
	 * Set the builder's monthly income.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder monthlyIncomeUSD(double monthlyIncomeUSD) {
		this.monthlyIncomeUSD = monthlyIncomeUSD;
		return this;
	}

	/**
	 * Set the builder's monthly expenses.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder monthlyExpensesUSD(double monthlyExpensesUSD) {
		this.monthlyExpensesUSD = monthlyExpensesUSD;
		return this;
	}

	/**
	 * Set the builder's savings.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder savingsUSD(double savingsUSD) {
		this.savingsUSD = savingsUSD;
		return this;
	}

	/**
	 * Set whether or not the builder has a loan.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder hasLoan(boolean hasLoan) {
		this.hasLoan = hasLoan;
		return this;
	}

	/**
	 * Set whether or not the user has a loan.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder hasLoan(String hasLoan) {
		switch (hasLoan.toLowerCase()) {
			case "yes":
			case "y":
			case "true":
			case "1":
				this.hasLoan = true;
				break;
			case "no":
			case "n":
			case "false":
			case "0":
				this.hasLoan = false;
				break;
			default:
				this.hasLoan = false;
		}
		return this;
	}

	/**
	 * Set the builder's loan type.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder loanType(LoanType loanType) {
		this.loanType = loanType;
		return this;
	}

	/**
	 * Set the builder's loan amount
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder loanAmount(double loanAmount) {
		this.loanAmount = loanAmount;
		return this;
	}

	/**
	 * Set the builder's loan term months
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder loanTermMonths(int loanTermMonths) {
		this.loanTermMonths = loanTermMonths;
		return this;
	}

	/**
	 * Set the builder's monthly installments
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder monthlyEMIUSD(double monthlyEMIUSD) {
		this.monthlyEMIUSD = monthlyEMIUSD;
		return this;
	}

	/**
	 * Set the builder's loan interest rate
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder loanInterestRatePct(double loanInterestRatePct) {
		this.loanInterestRatePct = loanInterestRatePct;
		return this;
	}

	/**
	 * Set the builder's debt to income ratio.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder debtToIncomeRatio(double debtToIncomeRatio) {
		this.debtToIncomeRatio = debtToIncomeRatio;
		return this;
	}

	/**
	 * Set the builder's credit score.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder creditScore(int creditScore) {
		this.creditScore = creditScore;
		return this;
	}

	/**
	 * Set the builder's savings to income ratio.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder savingsToIncomeRatio(double savingsToIncomeRatio) {
		this.savingsToIncomeRatio = savingsToIncomeRatio;
		return this;
	}

	/**
	 * Set the builder's region.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder region(Region region) {
		this.region = region;
		return this;
	}

	/**
	 * Set the builder's record date.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder recordDate(LocalDate recordDate) {
		this.recordDate = recordDate;
		return this;
	}

	/**
	 * Set the builder's current debt.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder currentDebt(double currentDebt) {
		this.currentDebt = currentDebt;
		return this;
	}

	/**
	 * Set the builder's current savings.
	 *
	 * @param userID
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder currentSavings(double currentSavings) {
		this.currentSavings = currentSavings;
		return this;
	}

	/**
	 * Set the builder's flags.
	 *
	 * @param flags
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder flags(MUArray<FinanceRecord.Flags> flags) {
		this.flags = flags;
		return this;
	}

	/**
	 * Adjust for inflation before building. Requires that the record be validated
	 * and valid first. If
	 * this is not the case then it will set the initial savings/debt as the values.
	 *
	 * @param calculator
	 * @return FinanceRecordBuilder
	 */
	public FinanceRecordBuilder withInflationAdjustments(InflationCalculator calculator) {
		this.currentSavings = (this.hasBeenValidated && this.isValid)
				? calculator.adjustForInflation(this.savingsUSD, this.recordDate)
				: this.savingsUSD;
		this.currentDebt = (this.hasBeenValidated && this.isValid)
				? calculator.adjustForInflation(this.loanAmount, this.recordDate)
				: this.loanAmount;
		return this;
	}

	/**
	 * Determine flags before building. If the record has not been validated, then
	 * the flags will not
	 * be determined and will remain empty.
	 *
	 * @return FinanceRecordBuilder.
	 */
	public FinanceRecordBuilder withFlags() {
		if (!this.hasBeenValidated) {
			return this;
		}
		// FLAG_1
		// Unlikely for a student have that much money
		if (this.savingsUSD > SUS_STUDENT_SAVINGS_AMOUNT && "Student".equalsIgnoreCase(this.jobTitle)) {
			this.flags.add(FinanceRecord.Flags.SUSPICIOUS_STUDENT_SAVINGS);
		}
		// FLAG_2
		// Students and the unemployed probably won't have a high monthly income
		if (this.monthlyIncomeUSD > HIGH_MONTHLY_INCOME
				&& ("Student".equalsIgnoreCase(this.jobTitle)
						|| "Unemployed".equalsIgnoreCase(this.jobTitle))) {
			this.flags.add(FinanceRecord.Flags.SUSPICIOUS_STUDENT_INCOME);
		}
		// FLAG_3
		// There are probably very few 23 year olds with PhD's in the world
		if (this.age <= LOW_AGE_FOR_PHD && this.educationLevel == EducationLevel.PHD) {
			this.flags.add(FinanceRecord.Flags.UNLIKELY_PHD_AGE);
		}
		// FLAG_4
		// disproportionate savings relative to income/age
		if ((this.savingsUSD > (HIGH_SAVINGS_INCOME_RATIO * this.monthlyIncomeUSD))
				|| (this.savingsUSD > (HIGH_SAVINGS_AGE_RATIO * this.age))) {
			this.flags.add(FinanceRecord.Flags.DISPROPORTIONATE_SAVINGS);
		}
		// FLAG_5
		// Someone probably wouldn't be able to handle a debt to income ratio
		// greater than 1
		if (this.debtToIncomeRatio > HIGH_DEBT_TO_INCOME_RATIO) {
			this.flags.add(FinanceRecord.Flags.EXCESSIVE_DEBT_INCOME_RATIO);
		}
		// FLAG_6
		// Savings to income ratio being oddly large
		if (this.savingsToIncomeRatio > HIGH_SAVINGS_INCOME_RATIO) {
			this.flags.add(FinanceRecord.Flags.EXCESSIVE_SAVINGS_INCOME_RATIO);
		}
		// FLAG_7
		// Interest rates on loans shouldn't be that high.
		if (this.loanInterestRatePct > MAX_INTEREST_RATE) {
			this.flags.add(FinanceRecord.Flags.EXCESSIVE_INTEREST_RATE);
		}
		// FLAG_8
		// can't be both employed and unemployed
		if (this.employmentStatus == EmploymentStatus.UNEMPLOYED
				&& !"Unemployed".equalsIgnoreCase(this.jobTitle)) {
			this.flags.add(FinanceRecord.Flags.EMPLOYMENT_STATUS_MISMATCH);
		}
		// FLAG_9
		// can't be both employed and unemployed
		if (this.employmentStatus == EmploymentStatus.EMPLOYED
				&& "Unemployed".equalsIgnoreCase(this.jobTitle)) {
			this.flags.add(FinanceRecord.Flags.EMPLOYMENT_JOBTITLE_MISMATCH);
		}
		return this;
	}

	/**
	 * Validate the fields of the builder.
	 *
	 * @return FinanceRecordBuilder whose isValid flag is now set.
	 * @throws IllegalStateException if called without passing an instance of
	 *                               {@link RecordValidator} in the constructor.
	 */
	public FinanceRecordBuilder validate() {
		if (this.validator == null) {
			throw new IllegalStateException("Cannot validate a record builder without a Validator");
		}
		this.isValid = validator.validate(this);
		this.hasBeenValidated = true;
		return this;
	}

	/**
	 * Pass the builder into a constructor of Finance Record.
	 *
	 * @return a new instance of {@link FinanceRecordBuilder}.
	 */
	public FinanceRecord build() {
		return new FinanceRecord(this);
	}

	// ========================= Getters ====================================

	/**
	 * @return the user id
	 */
	public String getUserID() {
		return userID;
	}

	/**
	 * @return age as an integer
	 */
	public int getAge() {
		return age;
	}

	/**
	 * @return enum member of {@link Gender}
	 */
	public Gender getGender() {
		return gender;
	}

	/**
	 * @return enum member of {@link EducationLevel}
	 */
	public EducationLevel getEducationLevel() {
		return educationLevel;
	}

	/**
	 * @return enum member of {@link EmploymentStatus}
	 */
	public EmploymentStatus getEmploymentStatus() {
		return employmentStatus;
	}

	/**
	 * @return string representing the job title
	 */
	public String getJobTitle() {
		return jobTitle;
	}

	/**
	 * @return the monthly income double
	 */
	public double getMonthlyIncomeUSD() {
		return monthlyIncomeUSD;
	}

	/**
	 * @return the monthly expenses double
	 */
	public double getMonthlyExpensesUSD() {
		return monthlyExpensesUSD;
	}

	/**
	 * @return the savings double
	 */
	public double getSavingsUSD() {
		return savingsUSD;
	}

	/**
	 * @return true if hasLoan is true else false.
	 */
	public boolean getHasLoan() {
		return hasLoan;
	}

	/**
	 * @return enum member of {@link LoanType}
	 */
	public LoanType getLoanType() {
		return loanType;
	}

	/**
	 * @return double of loan amount
	 */
	public double getLoanAmount() {
		return loanAmount;
	}

	/**
	 * @return int representing months of the loan term
	 */
	public int getLoanTermMonths() {
		return loanTermMonths;
	}

	/**
	 * @return double of monthly installments
	 */
	public double getMonthlyEMIUSD() {
		return monthlyEMIUSD;
	}

	/**
	 * @return double of the loan interest rate percentage
	 */
	public double getLoanInterestRatePct() {
		return loanInterestRatePct;
	}

	/**
	 * @return double of debt to income ratio
	 */
	public double getDebtToIncomeRatio() {
		return debtToIncomeRatio;
	}

	/**
	 * @return int of credit score
	 */
	public int getCreditScore() {
		return creditScore;
	}

	/**
	 * @return double of savings to income ratio
	 */
	public double getSavingsToIncomeRatio() {
		return savingsToIncomeRatio;
	}

	/**
	 * @return enum member of {@link Region}
	 */
	public Region getRegion() {
		return region;
	}

	/**
	 * @return LocalDate indicating the initial date of the record
	 */
	public LocalDate getRecordDate() {
		return recordDate;
	}

	/**
	 * @return double representing debt calculated by inflation adjustments
	 */
	public double getCurrentDebt() {
		return currentDebt;
	}

	/**
	 * @return double representing savings calculated from inflation adjustments
	 */
	public double getCurrentSavings() {
		return currentSavings;
	}

	/**
	 * @return {@link MUArray} of enum members of {@link Flags}
	 */
	public MUArray<FinanceRecord.Flags> getFlags() {
		return flags;
	}

	/**
	 * @return whether or not the record is valid. Default is invalid
	 */
	public boolean isValid() {
		return isValid;
	}

	/** Get the list of reasons why a record is invalid. */
	public MUArray<RecordValidator.Reason> getReasonsForInvalid() {
		return this.validator.getReasons();
	}
}
