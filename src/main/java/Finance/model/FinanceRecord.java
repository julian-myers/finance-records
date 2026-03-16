package Finance.model;

import Finance.model.structure.MUArray;
import Finance.service.InflationCalculator;
import Finance.util.FinanceConstants;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

/**
 * Each field corresponds to a column in the csv file and is typed accordingly
 *
 * <p>
 * All fields are final. Can only be constructed from the builder or another
 * instance as a copy.
 */
public class FinanceRecord implements FinanceConstants, Comparable<FinanceRecord> {
	private final String userID;
	private final int age;
	private final Gender gender;
	private final EducationLevel educationLevel;
	private final EmploymentStatus employmentStatus;
	private final String jobTitle;
	private final double monthlyIncomeUSD;
	private final double monthlyExpensesUSD;
	private final double savingsUSD;
	private final boolean hasLoan;
	private final LoanType loanType;
	private final double loanAmount;
	private final int loanTermMonths;
	private final double monthlyEMIUSD;
	private final double loanInterestRatePct;
	private final double debtToIncomeRatio;
	private final int creditScore;
	private final double savingsToIncomeRatio;
	private final Region region;
	private final LocalDate recordDate;
	private double currentDebt;
	private double currentSavings;
	private MUArray<Flags> flags = new MUArray<>(Flags.values().length);
	private final boolean isValid;

	/** Constructor from builder. */
	public FinanceRecord(FinanceRecordBuilder builder) {
		this.userID = builder.getUserID();
		this.age = builder.getAge();
		this.gender = builder.getGender();
		this.educationLevel = builder.getEducationLevel();
		this.employmentStatus = builder.getEmploymentStatus();
		this.jobTitle = builder.getJobTitle();
		this.monthlyIncomeUSD = builder.getMonthlyIncomeUSD();
		this.monthlyExpensesUSD = builder.getMonthlyExpensesUSD();
		this.savingsUSD = builder.getSavingsUSD();
		this.hasLoan = builder.getHasLoan();
		this.loanType = builder.getLoanType();
		this.loanAmount = builder.getLoanAmount();
		this.loanTermMonths = builder.getLoanTermMonths();
		this.monthlyEMIUSD = builder.getMonthlyEMIUSD();
		this.loanInterestRatePct = builder.getLoanInterestRatePct();
		this.debtToIncomeRatio = builder.getDebtToIncomeRatio();
		this.creditScore = builder.getCreditScore();
		this.savingsToIncomeRatio = builder.getSavingsToIncomeRatio();
		this.region = builder.getRegion();
		this.recordDate = builder.getRecordDate();
		this.currentSavings = builder.getCurrentSavings();
		this.currentDebt = builder.getCurrentDebt();
		this.flags = builder.getFlags();
		this.isValid = builder.isValid();
	}

	/**
	 * Copy constructor
	 *
	 * @param other another instance of FinanceRecord
	 */
	public FinanceRecord(FinanceRecord other) {
		this.userID = other.userID;
		this.age = other.age;
		this.gender = other.gender;
		this.educationLevel = other.educationLevel;
		this.employmentStatus = other.employmentStatus;
		this.jobTitle = other.jobTitle;
		this.monthlyIncomeUSD = other.monthlyIncomeUSD;
		this.monthlyExpensesUSD = other.monthlyExpensesUSD;
		this.savingsUSD = other.savingsUSD;
		this.hasLoan = other.hasLoan;
		this.loanType = other.loanType;
		this.loanAmount = other.loanAmount;
		this.loanTermMonths = other.loanTermMonths;
		this.monthlyEMIUSD = other.monthlyEMIUSD;
		this.loanInterestRatePct = other.loanInterestRatePct;
		this.debtToIncomeRatio = other.debtToIncomeRatio;
		this.creditScore = other.creditScore;
		this.savingsToIncomeRatio = other.savingsToIncomeRatio;
		this.region = other.region;
		this.recordDate = other.recordDate;
		this.currentSavings = other.currentSavings;
		this.currentDebt = other.currentDebt;
		this.flags = other.flags;
		this.isValid = other.isValid;
	}

	/**
	 * Defines the ordering of the records by userID.
	 *
	 * <p>
	 * Splits the userID string into two parts: "U" and "XXXXX" where the "X"'s are
	 * integers. The
	 * orderering is then determined by the ordering of the integers. I believe that
	 * String.compare
	 * will do the same, but this just makes sure.
	 *
	 * <p>
	 * Had tried this with regex, but learned that regex is actually pretty
	 * computationally
	 * expensive and it caused the runtime for insertion into the
	 * OrderedMULinkedList to balloon a
	 * massive amount.
	 *
	 * @param other another instance of FinanceRecord.
	 * @return positive int if this user id is greater than other, 0 if equal and
	 *         negative int if this
	 *         is less than other.
	 */
	@Override
	public int compareTo(FinanceRecord other) {
		if (this.userID == null || this.userID.isEmpty()) {
			return (other.userID == null || other.userID.isEmpty()) ? 0 : -1;
		}
		if (other.userID == null || other.userID.isEmpty())
			return 1;
		try {
			int userIDTail1 = Integer.parseInt(this.userID.substring(1));
			int userIDTail2 = Integer.parseInt(other.userID.substring(1));
			return Integer.compare(userIDTail1, userIDTail2);
		} catch (NumberFormatException e) {
			// if parsing fails user string comparison
			return this.userID.compareTo(other.userID);
		}
	}

	/**
	 * Copy current instance of FinanceRecord.
	 *
	 * @return shallow copy of this.
	 */
	public FinanceRecord copy() {
		return new FinanceRecord(this);
	}

	/**
	 * Use to check for duplicate records
	 *
	 * @param obj another instance of FinanceRecord to compare
	 * @return Boolean
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		FinanceRecord other = (FinanceRecord) obj;
		return age == other.age
				&& Objects.equals(gender, other.gender)
				&& Objects.equals(educationLevel, other.educationLevel)
				&& Objects.equals(employmentStatus, other.employmentStatus)
				&& Objects.equals(jobTitle, other.jobTitle)
				&& monthlyIncomeUSD == other.monthlyIncomeUSD
				&& monthlyExpensesUSD == other.monthlyExpensesUSD
				&& savingsUSD == other.savingsUSD
				&& hasLoan == other.hasLoan
				&& Objects.equals(loanType, other.loanType)
				&& loanAmount == other.loanAmount
				&& loanTermMonths == other.loanTermMonths
				&& monthlyEMIUSD == other.monthlyEMIUSD
				&& loanInterestRatePct == other.loanInterestRatePct
				&& debtToIncomeRatio == other.debtToIncomeRatio
				&& creditScore == other.creditScore
				&& savingsToIncomeRatio == other.savingsToIncomeRatio
				&& Objects.equals(region, other.region)
				&& Objects.equals(recordDate, other.recordDate);
	}

	/**
	 * Get whether or not the record is valid.
	 *
	 * @return true or false. Determining during build.
	 */
	public boolean isValid() {
		return this.isValid;
	}

	// potential record flags.
	enum Flags {
		SUSPICIOUS_STUDENT_SAVINGS,
		SUSPICIOUS_STUDENT_INCOME,
		UNLIKELY_PHD_AGE,
		DISPROPORTIONATE_SAVINGS,
		EXCESSIVE_DEBT_INCOME_RATIO,
		EXCESSIVE_SAVINGS_INCOME_RATIO,
		EXCESSIVE_INTEREST_RATE,
		EMPLOYMENT_STATUS_MISMATCH,
		EMPLOYMENT_JOBTITLE_MISMATCH
	}

	/**
	 * Whether or not the finance record is flagged.
	 *
	 * @return true if there is a flag, else false.
	 */
	public boolean isFlagged() {
		return this.flags.size() > 0;
	}

	/**
	 * Compare by field
	 *
	 * <p>
	 * Overload 1: pass field enum
	 *
	 * @param field the enum of the field.
	 * @return Comparator<FinanceRecord> based on a specific field.
	 */
	public static Comparator<FinanceRecord> compareByField(FinanceField field) {
		return switch (field) {
			case USER_ID -> {
				yield (record1, record2) -> record1.getUserID().compareTo(record2.getUserID());
			}
			case AGE -> {
				yield (record1, record2) -> Integer.compare(record1.getAge(), record2.getAge());
			}
			case GENDER -> {
				yield (record1, record2) -> record1.getGender().compareTo(record2.getGender());
			}
			case EDUCATION_LEVEL -> {
				yield (record1, record2) -> EducationLevel.compareEducationLevels(
						record1.getEducationLevel(), record2.getEducationLevel());
			}
			case EMPLOYMENT_STATUS -> {
				yield (record1, record2) -> record1.getEmploymentStatus().compareTo(record2.getEmploymentStatus());
			}
			case JOB_TITLE -> {
				yield (record1, record2) -> record1.getJobTitle().compareTo(record2.getJobTitle());
			}
			case MONTHLY_INCOME -> {
				yield (record1, record2) -> Double.compare(record1.getMonthlyIncomeUSD(), record2.getMonthlyIncomeUSD());
			}
			case MONTHLY_EXPENSES -> {
				yield (record1, record2) -> Double.compare(record1.getMonthlyExpensesUSD(), record2.getMonthlyExpensesUSD());
			}
			case SAVINGS -> {
				yield (record1, record2) -> Double.compare(record1.getSavingsUSD(), record2.getSavingsUSD());
			}
			case HAS_LOAN -> {
				yield (record1, record2) -> Boolean.compare(record1.getHasLoan(), record2.getHasLoan());
			}
			case LOAN_TYPE -> {
				yield (record1, record2) -> record1.getLoanType().compareTo(record2.getLoanType());
			}
			case LOAN_AMOUNT -> {
				yield (record1, record2) -> Double.compare(record1.getLoanAmount(), record2.getLoanAmount());
			}
			case LOAN_TERM_MONTHS -> {
				yield (record1, record2) -> Integer.compare(record1.getLoanTermMonths(), record2.getLoanTermMonths());
			}
			case MONTHLY_EMI -> {
				yield (record1, record2) -> Double.compare(record1.getMonthlyEMIUSD(), record2.getMonthlyEMIUSD());
			}
			case LOAN_INTEREST_RATE -> {
				yield (record1, record2) -> Double.compare(record1.getLoanInterestRatePct(), record2.getLoanInterestRatePct());
			}
			case DEBT_TO_INCOME_RATIO -> {
				yield (record1, record2) -> Double.compare(record1.getDebtToIncomeRatio(), record2.getDebtToIncomeRatio());
			}
			case CREDIT_SCORE -> {
				yield (record1, record2) -> Integer.compare(record1.getCreditScore(), record2.getCreditScore());
			}
			case SAVINGS_TO_INCOME_RATIO -> {
				yield (record1, record2) -> Double.compare(record1.getSavingsToIncomeRatio(),
						record2.getSavingsToIncomeRatio());
			}
			case REGION -> {
				yield (record1, record2) -> record1.getRegion().compareTo(record2.getRegion());
			}
			case RECORD_DATE -> {
				yield (record1, record2) -> {
					LocalDate date1 = record1.getRecordDate();
					LocalDate date2 = record2.getRecordDate();
					if (date1 == null && date2 == null)
						return 0;
					if (date1 == null)
						return 1;
					if (date2 == null)
						return -1;
					return date1.compareTo(date2);
				};
			}
			case CURRENT_DEBT -> {
				yield (record1, record2) -> Double.compare(record1.getCurrentDebt(), record2.getCurrentDebt());
			}
			case CURRENT_SAVINGS -> {
				yield (record1, record2) -> Double.compare(record1.getCurrentSavings(), record2.getCurrentSavings());
			}
			case FLAGS -> {
				yield (record1, record2) -> {
					int size1 = record1.getFlags().size();
					int size2 = record2.getFlags().size();
					return Integer.compare(size1, size2);
				};
			}
		};
	}

	/**
	 * Compare by field
	 *
	 * <p>
	 * Overload 2: pass index
	 *
	 * @param field the index of the field/ column order.
	 * @return Comparator<FinanceRecord>
	 */
	public static Comparator<FinanceRecord> compareByField(int fieldIndex) {
		return compareByField(FinanceField.fromIndex(fieldIndex));
	}

	/**
	 * Calculate inflation adjust values for savings and debt since original record
	 * date and updates
	 * the values for currentSavings, currentDebt.
	 *
	 * @param calculator an instance of the InflationCalculator class
	 */
	public void computeInflationAdjustBalances(InflationCalculator calculator) {
		// in case of null record date, leave as original instantiated
		// NOTE TO SELF:: check if still in use!
		if (this.recordDate == null) {
			this.currentSavings = this.savingsUSD;
			this.currentDebt = this.loanAmount;
			return;
		}
		this.currentSavings = calculator.adjustForInflation(this.savingsUSD, this.recordDate);
		this.currentDebt = calculator.adjustForInflation(this.loanAmount, this.recordDate);
	}

	/**
	 * @return userID
	 */
	public String getUserID() {
		return userID;
	}

	/**
	 * @return user's age
	 */
	public int getAge() {
		return age;
	}

	/**
	 * @return user's gender
	 */
	public Gender getGender() {
		return gender;
	}

	/**
	 * @return user's education level
	 */
	public EducationLevel getEducationLevel() {
		return educationLevel;
	}

	/**
	 * @return user's EmploymentStatus
	 */
	public EmploymentStatus getEmploymentStatus() {
		return employmentStatus;
	}

	/**
	 * @return jobTitle
	 */
	public String getJobTitle() {
		return jobTitle;
	}

	/**
	 * @return monthly income
	 */
	public double getMonthlyIncomeUSD() {
		return monthlyIncomeUSD;
	}

	/**
	 * @return monthly expenses
	 */
	public double getMonthlyExpensesUSD() {
		return monthlyExpensesUSD;
	}

	/**
	 * @return savings in usd
	 */
	public double getSavingsUSD() {
		return savingsUSD;
	}

	/**
	 * @return true if user has loan
	 */
	public boolean getHasLoan() {
		return hasLoan;
	}

	/**
	 * @return the type of loan
	 */
	public LoanType getLoanType() {
		return loanType;
	}

	/**
	 * @return the amount borrowed
	 */
	public double getLoanAmount() {
		return loanAmount;
	}

	/**
	 * @return the length of the loan agreement in months
	 */
	public int getLoanTermMonths() {
		return loanTermMonths;
	}

	/**
	 * @return monthly emi in usd
	 */
	public double getMonthlyEMIUSD() {
		return monthlyEMIUSD;
	}

	/**
	 * @return interest rate of the loan
	 */
	public double getLoanInterestRatePct() {
		return loanInterestRatePct;
	}

	/**
	 * @return debt to income ratio
	 */
	public double getDebtToIncomeRatio() {
		return debtToIncomeRatio;
	}

	/**
	 * @return credit score
	 */
	public int getCreditScore() {
		return creditScore;
	}

	/**
	 * @return savings to income ratio
	 */
	public double getSavingsToIncomeRatio() {
		return savingsToIncomeRatio;
	}

	/**
	 * @return continent the user resides presumably
	 */
	public Region getRegion() {
		return region;
	}

	/**
	 * @return the date of the record
	 */
	public LocalDate getRecordDate() {
		return recordDate;
	}

	/**
	 * @return debt adjusted for inflation
	 */
	public double getCurrentDebt() {
		return currentDebt;
	}

	/**
	 * @return current savings based on inflation rates
	 */
	public double getCurrentSavings() {
		return currentSavings;
	}

	/**
	 * @return the muarray of the record's flags
	 */
	public MUArray<Flags> getFlags() {
		return flags;
	}

	// ------------------ End Setter/Getters -------------------------

	/** Convert the boolean value to "Yes" if true and "No" if false. */
	private String hasLoantoString() {
		if (hasLoan) {
			return "Yes";
		} else {
			return "No";
		}
	}

	/** Format the flags so that they are surrounded by a bracket. */
	private String flagsToString() {
		if (flags.size() == 0) {
			return "None";
		}
		StringBuilder stringBuilder = new StringBuilder();
		int counter = 0;
		stringBuilder.append("Flags: [");
		for (Flags flag : flags) {
			stringBuilder.append(flag.toString());
			if (counter < flags.size() - 1) {
				stringBuilder.append("; ");
			}
			counter++;
		}
		stringBuilder.append("]");
		return stringBuilder.toString();
	}

	/**
	 * @return comma separarted version of each field in finance record.
	 */
	@Override
	public String toString() {
		return new StringBuilder()
				.append(userID)
				.append(", ")
				.append(age)
				.append(", ")
				.append(gender)
				.append(", ")
				.append(educationLevel)
				.append(", ")
				.append(employmentStatus)
				.append(", ")
				.append(jobTitle)
				.append(", ")
				.append(String.format("%.2f", monthlyIncomeUSD))
				.append(", ")
				.append(String.format("%.2f", monthlyExpensesUSD))
				.append(", ")
				.append(String.format("%.2f", savingsUSD))
				.append(", ")
				.append(this.hasLoantoString())
				.append(", ")
				.append(String.format("%.2f", loanAmount))
				.append(", ")
				.append(loanTermMonths)
				.append(", ")
				.append(String.format("%.2f", monthlyEMIUSD))
				.append(", ")
				.append(String.format("%.2f", loanInterestRatePct))
				.append(", ")
				.append(String.format("%.2f", debtToIncomeRatio))
				.append(", ")
				.append(creditScore)
				.append(", ")
				.append(String.format("%.2f", savingsToIncomeRatio))
				.append(", ")
				.append(region)
				.append(", ")
				.append(recordDate)
				.append(", ")
				.append(String.format("%.2f", currentDebt))
				.append(", ")
				.append(String.format("%.2f", currentSavings))
				.append(", ")
				.append(this.flagsToString())
				.toString();
	}

	/**
	 * Returns the field associated with the column index of the finance record csv
	 *
	 * @param field the column index
	 * @return the value of the chosen field.
	 */
	public Object getFieldByInt(int fieldIndex) {
		FinanceField field = FinanceField.fromIndex(fieldIndex);
		switch (field) {
			case USER_ID:
				return this.userID;
			case AGE:
				return this.age;
			case GENDER:
				return this.gender;
			case EDUCATION_LEVEL:
				return this.educationLevel;
			case EMPLOYMENT_STATUS:
				return this.employmentStatus;
			case JOB_TITLE:
				return this.jobTitle;
			case MONTHLY_INCOME:
				return this.monthlyIncomeUSD;
			case MONTHLY_EXPENSES:
				return this.monthlyExpensesUSD;
			case SAVINGS:
				return this.savingsUSD;
			case HAS_LOAN:
				return this.hasLoan;
			case LOAN_TYPE:
				return this.loanType;
			case LOAN_AMOUNT:
				return this.loanAmount;
			case LOAN_TERM_MONTHS:
				return this.loanTermMonths;
			case MONTHLY_EMI:
				return this.monthlyEMIUSD;
			case LOAN_INTEREST_RATE:
				return this.loanInterestRatePct;
			case DEBT_TO_INCOME_RATIO:
				return this.debtToIncomeRatio;
			case CREDIT_SCORE:
				return this.creditScore;
			case SAVINGS_TO_INCOME_RATIO:
				return this.savingsToIncomeRatio;
			case REGION:
				return this.region;
			case RECORD_DATE:
				return this.recordDate;
			case CURRENT_DEBT:
				return this.currentDebt;
			case CURRENT_SAVINGS:
				return this.currentSavings;
			case FLAGS:
				return this.flags;
			default:
				throw new IllegalArgumentException();
		}
	}
}
