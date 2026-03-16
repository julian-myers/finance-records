package Finance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.AVLTree;
import Finance.util.NoStagedRecordsException;
import java.io.IOException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Data Processor Tests")
public class DataProcessorTests {

	@Nested
	@DisplayName("Constructor Tests")
	class ConstrutorTests {

		@Test
		void invalidFilePassedThrowsExcpetion() {
			String fakeFile = "fakefile.csv";
			assertThrows(IOException.class, () -> new DataProcessor(fakeFile));
		}
	}

	@Nested
	@DisplayName("mergeStagedRecords() / purgeStagedRecords() method tests")
	class MergeRecordsTests {

		private DataProcessor processor;
		private AVLTree<FinanceRecord> list1;
		private AVLTree<FinanceRecord> list2;

		@BeforeEach
		void setup() {
			try {
				this.processor = new DataProcessor("src/test/resources/test_inflation_rate.csv");
			} catch (IOException e) {
				System.out.println(e.getMessage());
			}
			this.list1 = new AVLTree<FinanceRecord>();
			this.list2 = new AVLTree<FinanceRecord>();
		}

		void createInvalidLists() {
			FinanceRecordBuilder builder1 = new FinanceRecordBuilder(new RecordValidator());
			FinanceRecordBuilder builder2 = new FinanceRecordBuilder(new RecordValidator());
			for (int i = 0; i < 10; i++) {
				FinanceRecord record = builder1.userID("U" + i).build();
				this.list1.insert(record);
				if (i < 5) {
					FinanceRecord record2 = builder2.userID("U" + i).build();
					this.list2.insert(record2);
				}
			}
		}

		void createLists() {
			RecordValidator validator = new RecordValidator();
			for (int i = 0; i < 10; i++) {
				FinanceRecord record = new FinanceRecordBuilder(validator)
						.userID("U000" + i)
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
						.creditScore(500)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.build();
				this.list1.insert(record);

				if (i < 5) {
					FinanceRecord record1 = new FinanceRecordBuilder(validator)
							.userID("U000" + i)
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
							.creditScore(500)
							.region(Region.ASIA)
							.savingsToIncomeRatio(2.0)
							.recordDate(LocalDate.of(2024, 1, 1))
							.validate()
							.build();
					this.list2.insert(record1);
				}
			}
		}

		@Test
		@DisplayName("Counts duplicates for valid records")
		void countsDuplicateRecords() {
			createLists();
			this.processor.setRecordsList(this.list1);
			this.processor.setStagedRecords(this.list2);
			try {
				this.processor.mergeStagedRecords();
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
			int expected = 5;
			int actual = this.processor.getStats().getDuplicateRecords();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Purging from the same list removes the whole list")
		void purgeRemovesEntireList() {
			createLists();
			this.processor.setStagedRecords(this.list1);
			this.processor.setRecordsList(this.list1);

			try {
				this.processor.purgeStagedRecords();
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
			int expected = 0;
			int actual = this.processor.getRecordsList().size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Purging removes only the records that are equal")
		void purgeRemovesEqualRecords() {
			createLists();
			this.processor.setStagedRecords(this.list2);
			this.processor.setRecordsList(this.list1);
			try {
				this.processor.purgeStagedRecords();
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
			int expected = 5;
			int actual = this.processor.getRecordsList().size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Purge maintains order")
		void purgeMaintainsOrder() {
			createLists();
			this.processor.setRecordsList(this.list1);
			AVLTree<FinanceRecord> middleRecords = new AVLTree<>();
			for (int i = 3; i <= 5; i++) {
				FinanceRecord record = new FinanceRecordBuilder(new RecordValidator())
						.userID("U000" + i)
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
						.creditScore(500)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.build();
				middleRecords.insert(record);
			}
			this.processor.setStagedRecords(middleRecords);
			try {
				this.processor.purgeStagedRecords();
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
			String[] expected = { "U0000", "U0001", "U0002", "U0006", "U0007", "U0008", "U0009" };
			int index = 0;
			for (FinanceRecord record : this.processor.getRecordsList()) {
				assertEquals(expected[index++], record.getUserID());
			}
		}
	}
}
