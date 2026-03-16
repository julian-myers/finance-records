package Finance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.MUArray;
import Finance.model.structure.OrderedMULinkedList;
import Finance.service.DataLoader;
import Finance.service.RecordStats;
import Finance.service.RecordValidator;
import Finance.util.Searcher;
import java.time.LocalDate;
import java.util.Comparator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

public class PerformanceTests {

	static class PerformanceMetrics {
		private long startTime;
		private long endTime;
		private String operation;
		private int dataSize;

		void startTimer() {
			System.gc();
			System.gc();
			startTime = System.nanoTime();
		}

		void stopTimer() {
			endTime = System.nanoTime();
			System.gc();
			System.gc();
		}

		double getEllapsedMilliseconds() {
			return (endTime - startTime) / 1000000.0;
		}

		void setOperation(String operation) {
			this.operation = operation;
		}

		void setDataSize(int dataSize) {
			this.dataSize = dataSize;
		}

		public String getSummary() {
			StringBuilder builder = new StringBuilder();
			builder.append("\n Performance Summary \n");
			if (operation != null) {
				builder.append(String.format(" Operation: %s%n", operation));
			}
			if (dataSize > 0) {
				builder.append(String.format(" Data Size: %,d records%n", dataSize));
			}
			builder.append(String.format(" Time : %4f ms%n", getEllapsedMilliseconds()));
			if (dataSize > 0) {
				builder.append(
						String.format(
								" Throughput: %,.0f records/ms%n", dataSize / getEllapsedMilliseconds()));
			}
			return builder.toString();
		}
	}

	@Nested
	@DisplayName("QuickSort and Search Method Performance Tests")
	class InnerPerformanceTests {

		private MUArray<FinanceRecord> smallSet = createSets(1000);
		private MUArray<FinanceRecord> mediumSet = createSets(10000);
		private MUArray<FinanceRecord> largeSet = createSets(100000);
		private PerformanceMetrics metrics;
		private static final String inflation_rates = "src/test/resources/inflation_rate.csv";
		private DataLoader loader;

		MUArray<FinanceRecord> createSets(int size) {
			try {
				this.loader = new DataLoader(inflation_rates, new RecordStats());
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
			MUArray<FinanceRecord> records = new MUArray<FinanceRecord>();
			RecordValidator validator = new RecordValidator();
			for (int i = 0; i < size; i++) {
				FinanceRecord record = new FinanceRecordBuilder(validator)
						.userID("U" + i)
						.age(20 + (i % 20))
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
						.creditScore(720)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.withInflationAdjustments(loader.getCalculator())
						.build();
				records.add(record);
			}
			return records;
		}

		@BeforeEach
		void setup() {
			metrics = new PerformanceMetrics();
		}

		@AfterEach
		void showResults() {
			System.out.println(metrics.getSummary());
		}

		@Test
		@Order(1)
		@DisplayName("Small dataset quick sort.")
		void testQuickSortOnSmallDataset() {
			metrics.startTimer();
			smallSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			metrics.stopTimer();
			metrics.setOperation("Small set QuickSort");
			metrics.setDataSize(smallSet.size());
			assertTrue(isSorted(this.smallSet, FinanceField.AGE));
		}

		@Test
		@Order(2)
		@DisplayName("Medium set quick sort")
		void testQuickSortOnMediumSet() {
			metrics.startTimer();
			mediumSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			metrics.stopTimer();
			metrics.setOperation("medium set QuickSort");
			metrics.setDataSize(mediumSet.size());
			assertTrue(isSorted(this.mediumSet, FinanceField.AGE));
		}

		@Test
		@Order(3)
		@DisplayName("large set quick sort")
		void testQuickSortOnLargeSet() {
			metrics.startTimer();
			largeSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			metrics.stopTimer();
			metrics.setOperation("large set QuickSort");
			metrics.setDataSize(largeSet.size());
			assertTrue(isSorted(this.largeSet, FinanceField.AGE));
		}

		@Test
		@Order(4)
		@DisplayName("small set binary search test")
		void smallSetBinarySearchTest() {
			smallSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			assertTrue(isSorted(smallSet, FinanceField.AGE));
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(smallSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("Binary search on small set");
			metrics.setDataSize(smallSet.size());
			assertTrue(results.size() > 0);
		}

		@Test
		@Order(5)
		@DisplayName("medium set binary search test")
		void mediumSetBinarySearchTest() {
			mediumSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			assertTrue(isSorted(mediumSet, FinanceField.AGE));
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(mediumSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("Binary search on medium set");
			metrics.setDataSize(mediumSet.size());
			assertTrue(results.size() > 0);
		}

		@Test
		@Order(6)
		@DisplayName("large set binary search test")
		void largeSetBinarySearchTest() {
			largeSet.quickSort(FinanceRecord.compareByField(FinanceField.AGE));
			assertTrue(isSorted(largeSet, FinanceField.AGE));
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(largeSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("Binary search on large set");
			metrics.setDataSize(largeSet.size());
			assertTrue(results.size() > 0);
		}

		@Test
		@Order(7)
		@DisplayName("small linear search test")
		void smallLinearSearchTest() {
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(smallSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("linear search on small set");
			metrics.setDataSize(smallSet.size());
			assertTrue(results.size() > 0);
		}

		@Test
		@Order(8)
		@DisplayName("medium linear search test")
		void mediumLinearSearchTest() {
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(mediumSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("linear search on medium set");
			metrics.setDataSize(mediumSet.size());
			assertTrue(results.size() > 0);
		}

		@Test
		@Order(9)
		@DisplayName("large linear search test")
		void largeLinearSearchTest() {
			metrics.startTimer();
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(largeSet, FinanceField.AGE.toIndex(), 20);
			metrics.stopTimer();
			metrics.setOperation("linear search on large set");
			metrics.setDataSize(largeSet.size());
			assertTrue(results.size() > 0);
		}
	}

	public boolean isSorted(MUArray<FinanceRecord> dataset, FinanceField field) {
		if (dataset.size() <= 1)
			return true;
		Comparator<FinanceRecord> comparator = FinanceRecord.compareByField(field);
		for (int i = 0; i < dataset.size() - 1; i++) {
			if (comparator.compare(dataset.get(i), dataset.get(i + 1)) > 0) {
				return false;
			}
		}
		return true;
	}

	@Nested
	@DisplayName("I/O Performance (linked list vs array for loading a set of sorted records)")
	class IOTests {

		private MUArray<FinanceRecord> recordsArray;
		private OrderedMULinkedList<FinanceRecord> recordsList;
		private static final String inflation_rates = "src/test/resources/inflation_rate.csv";
		private DataLoader loader;
		private PerformanceMetrics arrayMetrics;
		private PerformanceMetrics listMetrics;
		private MUArray<FinanceRecord> arrayToAdd;
		private OrderedMULinkedList<FinanceRecord> listToAdd;

		MUArray<FinanceRecord> createArray(int size) {
			try {
				this.loader = new DataLoader(inflation_rates, new RecordStats());
			} catch (Exception e) {
			}
			RecordValidator validator = new RecordValidator();
			MUArray<FinanceRecord> array = new MUArray<FinanceRecord>();
			for (int i = 0; i < size; i++) {
				FinanceRecord record = new FinanceRecordBuilder(validator)
						.userID("U" + i)
						.age(20 + (i % 20))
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
						.creditScore(720)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.withInflationAdjustments(loader.getCalculator())
						.build();
				array.add(record);
			}
			return array;
		}

		OrderedMULinkedList<FinanceRecord> createList(int size) {
			try {
				this.loader = new DataLoader(inflation_rates, new RecordStats());
			} catch (Exception e) {
			}
			OrderedMULinkedList<FinanceRecord> list = new OrderedMULinkedList<FinanceRecord>();
			for (int i = 0; i < size; i++) {
				FinanceRecord record = new FinanceRecordBuilder(new RecordValidator())
						.userID("U" + i)
						.age(20 + (i % 20))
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
						.creditScore(720)
						.region(Region.ASIA)
						.savingsToIncomeRatio(2.0)
						.recordDate(LocalDate.of(2024, 1, 1))
						.validate()
						.withInflationAdjustments(loader.getCalculator())
						.build();
				list.insert(record);
			}
			return list;
		}

		@BeforeEach
		void setup() {
			arrayMetrics = new PerformanceMetrics();
			listMetrics = new PerformanceMetrics();
			listToAdd = createList(250);
			arrayToAdd = createArray(250);
		}

		@AfterEach
		void showResults() {
			System.out.println(arrayMetrics.getSummary());
			System.out.println(listMetrics.getSummary());
		}

		@Test
		@DisplayName("small sets test")
		void compareArrayAndListForSmallSets() {
			int size = 1000;
			listMetrics.setDataSize(size);
			arrayMetrics.setDataSize(size);
			listMetrics.setOperation("Small set loading for list");
			listMetrics.startTimer();
			recordsList = createList(size);
			recordsList.merge(listToAdd, FinanceRecord::isValid);
			assertTrue(recordsList.isSorted());
			listMetrics.stopTimer();
			arrayMetrics.startTimer();
			recordsArray = createArray(size);
			recordsArray.add(arrayToAdd);
			recordsArray.quickSort(FinanceRecord.compareByField(FinanceField.USER_ID));
			assertTrue(isSorted(recordsArray, FinanceField.USER_ID));
			arrayMetrics.stopTimer();
			arrayMetrics.setOperation("Small set loading for array");
		}

		@Test
		@DisplayName("medium sets test")
		void compareArrayAndListForMediumSets() {
			int size = 10000;
			listMetrics.setDataSize(size);
			arrayMetrics.setDataSize(size);
			listMetrics.setOperation("medium set loading for list");
			listMetrics.startTimer();
			recordsList = createList(size);
			recordsList.merge(listToAdd, FinanceRecord::isValid);
			assertTrue(recordsList.isSorted());
			listMetrics.stopTimer();
			arrayMetrics.startTimer();
			recordsArray = createArray(size);
			recordsArray.add(arrayToAdd);
			recordsArray.quickSort(FinanceRecord.compareByField(FinanceField.USER_ID));
			assertTrue(isSorted(recordsArray, FinanceField.USER_ID));
			arrayMetrics.stopTimer();
			arrayMetrics.setOperation("medium set loading for array");
		}

		@Test
		@DisplayName("large sets test")
		void compareArrayAndListForLargeSets() {
			int size = 100000;
			listMetrics.setDataSize(size);
			arrayMetrics.setDataSize(size);
			listMetrics.setOperation("large set loading for list");
			listMetrics.startTimer();
			recordsList = createList(size);
			recordsList.merge(listToAdd, FinanceRecord::isValid);
			assertTrue(recordsList.isSorted());
			listMetrics.stopTimer();
			arrayMetrics.startTimer();
			recordsArray = createArray(size);
			recordsArray.add(arrayToAdd);
			recordsArray.quickSort(FinanceRecord.compareByField(FinanceField.USER_ID));
			assertTrue(isSorted(recordsArray, FinanceField.USER_ID));
			arrayMetrics.stopTimer();
			arrayMetrics.setOperation("large set loading for array");
		}
	}
}
