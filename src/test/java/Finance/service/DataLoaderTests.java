package Finance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.OrderedMULinkedList;
import java.io.IOException;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Data loader tests")
public class DataLoaderTests {

	@Nested
	class InflationCalculationTests {

		private DataLoader loader;
		private OrderedMULinkedList<FinanceRecord> list;
		// this is the 2024 row for the test csv.
		private double cumulativeFactor2024 = monthlyFactor(0.003) // Jan
				* monthlyFactor(0.004) // Feb
				* monthlyFactor(0.005) // Mar
				* monthlyFactor(0.004) // Apr
				* monthlyFactor(0.003) // May
				* monthlyFactor(0.004) // Jun
				* monthlyFactor(0.005) // Jul
				* monthlyFactor(0.004) // Aug
				* monthlyFactor(0.003) // Sep
				* monthlyFactor(0.004) // Oct
				* monthlyFactor(0.005) // Nov
				* monthlyFactor(0.004); // Dec

		@BeforeEach
		void setup() throws IOException {
			String path = getClass().getClassLoader().getResource("test_inflation_rate.csv").getPath();
			loader = new DataLoader(path, new RecordStats());
			list = createTestRecords();
		}

		@AfterEach
		void takedown() {
			loader = null;
			list.clear();
		}

		OrderedMULinkedList<FinanceRecord> createTestRecords() {
			OrderedMULinkedList<FinanceRecord> records = new OrderedMULinkedList<FinanceRecord>();

			for (int i = 0; i < 5; i++) {
				FinanceRecord record = new FinanceRecordBuilder(new RecordValidator())
						.userID("U0000" + 1)
						.age(i + 20)
						.gender(Gender.MALE)
						.educationLevel(EducationLevel.BACHELOR)
						.employmentStatus(EmploymentStatus.EMPLOYED)
						.jobTitle("Good Job")
						.monthlyIncomeUSD(i * 1000.0)
						.monthlyExpensesUSD(i * 200.0)
						.savingsUSD(i * 2000.0)
						.hasLoan(true)
						.loanType(LoanType.CAR)
						.loanAmount(20000.0)
						.loanTermMonths(60)
						.monthlyEMIUSD(400.0)
						.loanInterestRatePct(5.0)
						.debtToIncomeRatio(0.4)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.withInflationAdjustments(loader.getCalculator())
						.withFlags()
						.build();
				records.insert(record);
			}
			return records;
		}

		double monthlyFactor(double r) {
			return 1 + r;
		}

		@Test
		void inflationCalculationsAreAccurate() {
			InflationCalculator calculator = loader.getCalculator();
			FinanceRecordBuilder builder = new FinanceRecordBuilder(new RecordValidator())
					.userID("U0000" + 1)
					.age(20)
					.gender(Gender.MALE)
					.educationLevel(EducationLevel.BACHELOR)
					.employmentStatus(EmploymentStatus.EMPLOYED)
					.jobTitle("Good Job")
					.monthlyIncomeUSD(1000.0)
					.monthlyExpensesUSD(200.0)
					.savingsUSD(2000.0)
					.hasLoan(true)
					.loanType(LoanType.CAR)
					.loanAmount(20000.0)
					.loanTermMonths(60)
					.monthlyEMIUSD(400.0)
					.loanInterestRatePct(5.0)
					.debtToIncomeRatio(0.4)
					.region(Region.ASIA)
					.creditScore(700)
					.savingsToIncomeRatio(2.0)
					.recordDate(LocalDate.of(2024, 1, 1))
					.validate()
					.withFlags()
					.withInflationAdjustments(calculator);

			System.out.println("Builder Valid?: " + builder.isValid());

			FinanceRecord record = builder.build();
			double actualSavings = record.getCurrentSavings();
			double actualDebt = record.getCurrentDebt();
			double expectedSavings = cumulativeFactor2024 * record.getSavingsUSD();
			double expectedDebt = cumulativeFactor2024 * record.getLoanAmount();
			assertEquals(expectedSavings, actualSavings);
			assertEquals(expectedDebt, actualDebt);
		}
	}

	@Nested
	@DisplayName("Record Loader tests")
	class RecordLoaderTests {

	}
}
