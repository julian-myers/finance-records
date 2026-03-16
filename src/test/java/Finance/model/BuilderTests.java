package Finance.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import Finance.model.structure.OrderedMULinkedList;
import Finance.service.InflationCalculator;
import Finance.service.RecordValidator;
import java.time.LocalDate;

@DisplayName("FinanceRecordBuilder Tests")
public class BuilderTests {

	private FinanceRecordBuilder builder;

	@BeforeEach
	void setup() {
		builder = new FinanceRecordBuilder(new RecordValidator());
	}

	@Nested
	@DisplayName("Basic Building")
	class BasicBuildingTests {

		@Test
		@DisplayName("Build record with all fields set")
		void testBuildCompleteRecord() {
			FinanceRecord record = builder
					.userID("U00001")
					.age(30)
					.gender(Gender.MALE)
					.educationLevel(EducationLevel.BACHELOR)
					.employmentStatus(EmploymentStatus.EMPLOYED)
					.jobTitle("Engineer")
					.monthlyIncomeUSD(5000.0)
					.monthlyExpensesUSD(3000.0)
					.savingsUSD(10000.0)
					.hasLoan(true)
					.loanType(LoanType.HOME)
					.loanAmount(200000.0)
					.loanTermMonths(360)
					.monthlyEMIUSD(1200.0)
					.loanInterestRatePct(3.5)
					.debtToIncomeRatio(0.24)
					.creditScore(750)
					.savingsToIncomeRatio(2.0)
					.region(Region.NORTH_AMERICA)
					.recordDate(LocalDate.of(2020, 1, 15))
					.build();
			assertNotNull(record);
			assertEquals("U00001", record.getUserID());
			assertEquals(30, record.getAge());
			assertEquals(Gender.MALE, record.getGender());
			assertEquals(5000.0, record.getMonthlyIncomeUSD());
		}

		@Test
		@DisplayName("Build minimal record with defaults")
		void testBuildMinimalRecord() {
			FinanceRecord record = builder.build();

			assertNotNull(record);
			assertFalse(record.isValid()); // Default values are invalid
		}

		@Test
		@DisplayName("Method chaining works")
		void testMethodChaining() {
			FinanceRecord record = builder.userID("U00001").age(30).gender(Gender.MALE).build();

			assertEquals("U00001", record.getUserID());
			assertEquals(30, record.getAge());
			assertEquals(Gender.MALE, record.getGender());
		}
	}

	// ========== VALIDATION TESTS ==========

	@Nested
	@DisplayName("Validation Tests")
	class ValidationTests {

		@Test
		@DisplayName("Valid record passes validation")
		void testValidRecord() {
			FinanceRecord record = createValidBuilder().validate().build();

			assertTrue(record.isValid());
		}

		@Test
		@DisplayName("Invalid age fails validation")
		void testInvalidAge() {
			FinanceRecord record = createValidBuilder()
					.age(15) // Too young
					.validate()
					.build();

			assertFalse(record.isValid());
		}

		@Test
		@DisplayName("Invalid credit score fails validation")
		void testInvalidCreditScore() {
			FinanceRecord record = createValidBuilder()
					.creditScore(900) // Too high
					.validate()
					.build();

			assertFalse(record.isValid());
		}

		@Test
		@DisplayName("Negative income fails validation")
		void testNegativeIncome() {
			FinanceRecord record = createValidBuilder().monthlyIncomeUSD(-1000.0).validate().build();

			assertFalse(record.isValid());
		}

		@Test
		@DisplayName("Invalid enum fails validation")
		void testInvalidEnum() {
			FinanceRecord record = createValidBuilder().gender(Gender.INVALID_GENDER).validate().build();

			assertFalse(record.isValid());
		}

		@Test
		@DisplayName("Record without validation is invalid")
		void testWithoutValidation() {
			FinanceRecord record = builder.build();
			assertFalse(record.isValid());
		}
	}

	// ========== FLAG TESTS ==========

	@Nested
	@DisplayName("Flag Tests")
	class FlagTests {

		@Test
		@DisplayName("Suspicious student savings sets flag")
		void testSuspiciousStudentSavings() {
			FinanceRecord record = createValidBuilder()
					.jobTitle("Student")
					.savingsUSD(600000.0) // Way too high for student
					.validate()
					.withFlags()
					.build();

			assertTrue(record.isValid());
			assertTrue(record.isFlagged());
		}

		@Test
		@DisplayName("Excessive debt ratio sets flag")
		void testExcessiveDebtRatio() {
			FinanceRecord record = createValidBuilder()
					.debtToIncomeRatio(1.5) // > 1.0
					.validate()
					.withFlags()
					.build();

			assertTrue(record.isValid());
			assertTrue(record.isFlagged());
		}

		@Test
		@DisplayName("Unlikely PhD age sets flag")
		void testUnlikelyPhDAge() {
			FinanceRecord record = createValidBuilder()
					.age(20)
					.educationLevel(EducationLevel.PHD)
					.validate()
					.withFlags()
					.build();

			assertTrue(record.isValid());
			assertTrue(record.isFlagged());
		}

		@Test
		@DisplayName("Employment status mismatch sets flag")
		void testEmploymentMismatch() {
			FinanceRecord record = createValidBuilder()
					.employmentStatus(EmploymentStatus.UNEMPLOYED)
					.jobTitle("Engineer")
					.validate()
					.withFlags()
					.build();

			assertTrue(record.isValid());
			assertTrue(record.isFlagged());
		}

		@Test
		@DisplayName("No flags for normal record")
		void testNoFlags() {
			FinanceRecord record = createValidBuilder().validate().withFlags().build();

			assertTrue(record.isValid());
			assertFalse(record.isFlagged());
		}

		@Test
		@DisplayName("Flags not set without withFlags() call")
		void testFlagsNotSetWithoutCall() {
			FinanceRecord record = createValidBuilder()
					.jobTitle("Student")
					.savingsUSD(600000.0)
					.validate()
					.build();

			assertFalse(record.isFlagged());
		}
	}

	@Nested
	@DisplayName("Field Setting Tests")
	class FieldSettingTests {

		@Test
		@DisplayName("setField method works for USER_ID")
		void testSetFieldUserID() {
			FinanceRecord record = builder.setField(FinanceField.USER_ID, "U12345").build();

			assertEquals("U12345", record.getUserID());
		}

		@Test
		@DisplayName("setField method works for AGE")
		void testSetFieldAge() {
			FinanceRecord record = builder.setField(FinanceField.AGE, 35).build();

			assertEquals(35, record.getAge());
		}

		@Test
		@DisplayName("setField method works for enums")
		void testSetFieldEnum() {
			FinanceRecord record = builder.setField(FinanceField.GENDER, Gender.FEMALE).build();

			assertEquals(Gender.FEMALE, record.getGender());
		}

		@Test
		@DisplayName("hasLoan with string 'Yes' sets to true")
		void testHasLoanStringYes() {
			FinanceRecord record = builder.hasLoan("Yes").build();

			assertTrue(record.getHasLoan());
		}

		@Test
		@DisplayName("hasLoan with string 'No' sets to false")
		void testHasLoanStringNo() {
			FinanceRecord record = builder.hasLoan("No").build();

			assertFalse(record.getHasLoan());
		}
	}

	@Nested
	@DisplayName("Builder Workflow Tests")
	class WorkflowTests {

		@Test
		@DisplayName("Test .validate().withFlags().build()")
		void testCompleteWorkflow() {
			FinanceRecord record = createValidBuilder().validate().withFlags().build();
			assertTrue(record.isValid());
			assertFalse(record.isFlagged());
		}

		@Test
		void testWorkflowWithInflation() throws Exception {
			OrderedMULinkedList<InflationData> data = new OrderedMULinkedList<>();
			InflationData year2024 = new InflationData(2024);
			for (int month = 1; month <= 12; month++) {
				year2024.setRate(month, 0.02);
			}
			data.insert(year2024);
			InflationCalculator calculator = new InflationCalculator(data);
			FinanceRecord record = createValidBuilder()
					.recordDate(LocalDate.of(2024, 1, 1))
					.validate()
					.withInflationAdjustments(calculator)
					.withFlags()
					.build();
			assertTrue(record.isValid());
			assertTrue(record.getCurrentSavings() > 0);
		}

		@Test
		@DisplayName("Build multiple records from same builder")
		void testReuseBuilder() {
			FinanceRecord record1 = builder.userID("U00001").build();
			FinanceRecord record2 = builder.userID("U00002").age(28).build();
			assertEquals("U00002", record2.getUserID());
			assertNotEquals(record1, record2);
		}
	}

	@Nested
	@DisplayName("Edge Cases")
	class EdgeCaseTests {

		@Test
		@DisplayName("Null values handled")
		void testNullValues() {
			FinanceRecord record = builder.userID(null).jobTitle(null).build();

			assertNotNull(record);
		}

		@Test
		@DisplayName("Boundary age values")
		void testBoundaryAges() {
			FinanceRecord minAge = createValidBuilder().age(18).validate().build();
			FinanceRecord maxAge = createValidBuilder().age(70).validate().build();
			assertTrue(minAge.isValid());
			assertTrue(maxAge.isValid());
		}

		@Test
		@DisplayName("Boundary credit scores")
		void testBoundaryCreditScores() {
			FinanceRecord minCredit = createValidBuilder().creditScore(300).validate().build();
			FinanceRecord maxCredit = createValidBuilder().creditScore(850).validate().build();
			assertTrue(minCredit.isValid());
			assertTrue(maxCredit.isValid());
		}

		@Test
		@DisplayName("Zero values handled")
		void testZeroValues() {
			FinanceRecord record = createValidBuilder()
					.monthlyIncomeUSD(0.0)
					.monthlyExpensesUSD(0.0)
					.savingsUSD(0.0)
					.validate()
					.build();

			assertTrue(record.isValid()); // Zero is valid, negative is not
		}
	}

	private FinanceRecordBuilder createValidBuilder() {
		return new FinanceRecordBuilder(new RecordValidator())
				.userID("U00001")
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
}
