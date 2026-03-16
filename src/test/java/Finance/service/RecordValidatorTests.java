package Finance.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;

public class RecordValidatorTests {

	@Nested
	@DisplayName("Finance Record Validation Tests")
	class ValidatorTests {

		private FinanceRecordBuilder builder;

		@BeforeEach
		void createValidBuilderWithRecordValidator() {
			builder = new FinanceRecordBuilder(new RecordValidator());
			builder.userID("U00001")
					.age(30)
					.gender(Gender.MALE)
					.educationLevel(EducationLevel.BACHELOR)
					.employmentStatus(EmploymentStatus.EMPLOYED)
					.jobTitle("Engineer")
					.monthlyIncomeUSD(5000.0)
					.monthlyExpensesUSD(3000.0)
					.savingsUSD(10000.0)
					.hasLoan(false)
					.loanType(LoanType.NONE)
					.loanAmount(0.0)
					.loanTermMonths(0)
					.monthlyEMIUSD(0.0)
					.loanInterestRatePct(0.0)
					.debtToIncomeRatio(0.0)
					.creditScore(750)
					.savingsToIncomeRatio(2.0)
					.region(Region.NORTH_AMERICA)
					.recordDate(LocalDate.of(2020, 1, 15));
		}

		@Test
		@DisplayName("Valid Records are valid")
		void validRecordsAreValid() {
			builder.validate();
			assertTrue(builder.isValid());
			this.builder.validate();
			assertTrue(this.builder.isValid());
		}

		@Test
		@DisplayName("Catches invalid userID")
		void catchesInvalidUserID() {
			builder.validate();
			assertTrue(builder.isValid());
			this.builder.userID("X00001").validate();
			assertFalse(this.builder.isValid());
		}

		@Test
		@DisplayName("Catches invalid ages")
		void catchesInvalidAge() {
			builder.validate();
			assertTrue(builder.isValid());
			this.builder.age(10).validate();
			assertFalse(this.builder.isValid());
			this.builder.age(100).validate();
			assertFalse(this.builder.isValid());
		}

		@Test
		@DisplayName("Catches invalid gender")
		void invalidGender() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.gender(Gender.INVALID_GENDER).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("Catches invalid invalid education level")
		void invalidEducationLevel() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.educationLevel(EducationLevel.INVALID_EDUCATION_LEVEL).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("Catches invalid invalid education level")
		void invalidEmploymentStatus() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.employmentStatus(EmploymentStatus.INVALID_EMPLOYMENT_STATUS).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("catches invalid job title")
		void invalidJobTitle() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.jobTitle(null).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("catches invalid monthly income")
		void invalidMonthlyIncome() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.monthlyIncomeUSD(-100.0).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("catches invalid monthly expenses")
		void invalidMonthlyExpenses() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.monthlyExpensesUSD(-100.0).validate();
			assertFalse(builder.isValid());
		}

		@Test
		@DisplayName("catches invalid savings")
		void invalidSavingsUSD() {
			builder.validate();
			assertTrue(builder.isValid());
			builder.savingsUSD(-100.0).validate();
			assertFalse(builder.isValid());
		}
	}
}
