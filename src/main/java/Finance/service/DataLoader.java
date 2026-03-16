package Finance.service;

import Finance.model.EducationLevel;
import Finance.model.EmploymentStatus;
import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.InflationData;
import Finance.model.LoanType;
import Finance.model.Region;
import Finance.model.structure.AVLTree;
import Finance.model.structure.MUArray;
import Finance.model.structure.OrderedMULinkedList;
import Finance.util.CSV;
import Finance.util.FinanceConstants;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Responsible for loading FinanceRecord data from .csv file. */
public class DataLoader implements FinanceConstants {

	private String recordsFile;
	private final String inflationDataFile;
	private final OrderedMULinkedList<InflationData> inflationData;
	private final InflationCalculator calculator;
	private AVLTree<FinanceRecord> stagedRecords;
	private RecordStats stats;

	/**
	 * Constructor: sets the inflation data file, which is used to get the
	 * {@link OrderedMULinkedList}
	 * of inflation data, which is then used to create a new
	 * {@link InflationCalculator};
	 *
	 * @param inflationDataFile the csv containing the inflation data.
	 * @throws IOException if inflation data file is unable to be read.
	 */
	public DataLoader(String inflationDataFile, RecordStats stats) throws IOException {
		this.stats = stats;
		this.inflationDataFile = inflationDataFile;
		this.inflationData = loadInflationData();
		this.calculator = new InflationCalculator(this.inflationData);
		this.stagedRecords = new AVLTree<>();
	}

	/**
	 * Set the current file for which the loader should load from.
	 *
	 * @param recordsFile csv file whose rows are individual finance records.
	 */
	public void setRecordsFile(String recordsFile) {
		this.recordsFile = recordsFile;
	}

	/**
	 * Stage FinanceRecords from a csv file into an {@link OrderedMULinkedList} by
	 * order of userID into stagedRecords field and sets the recordsFile field to
	 * null.
	 *
	 * <p>
	 * Time Complexity: O(n)
	 *
	 * @throws IOException if fails to read file
	 */
	public void loadRecords() throws IOException {
		if (this.recordsFile.isEmpty() || this.recordsFile == null) {
			throw new IOException("File must be set before loading.");
		}
		try (BufferedReader reader = new BufferedReader(new FileReader(this.recordsFile))) {
			reader.readLine(); // skip header
			String line;
			int lineNumber = 0;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				MUArray<String> row = new MUArray<>(line.split(",", -1));
				FinanceRecord record = parseLine(row);
				if (!(record.isValid())) {
					stats.updateInvalidCount(1);
					System.out.println("Invalid record at line " + lineNumber);
				}
				stagedRecords.insert(record);
				stats.updateTotalRecordsRead(1);
			}
		}
		// doing this makes it easier to enforce the need to set a new file to load
		// before each call to this method.
		this.recordsFile = null;
	}

	/**
	 * Access the {@link AVLTree} of staged {@link FinanceRecord}s.
	 *
	 * @return {@link AVLTree} of instances of {@link FinanceRecord}.
	 */
	public AVLTree<FinanceRecord> getStagedRecords() {
		return stagedRecords;
	}

	/**
	 * Load the rates from the user passed csv file path.
	 *
	 * <p>
	 * TimeComplexity: O(n^2)
	 *
	 * @param csvFilePath
	 */
	private OrderedMULinkedList<InflationData> loadInflationData() throws IOException {
		// this is impure
		OrderedMULinkedList<InflationData> data = new OrderedMULinkedList<>();
		try (Stream<String> lines = Files.lines(Paths.get(this.inflationDataFile))) {
			lines
					.skip(1) // skip header
					.map(line -> line.split(",")) // split into columns
					.filter(
							columns -> columns.length >= MAX_MONTH + 1) // first column is year and last is average
					.map(this::parseInflationData) // this is what makes it impure (mapping String[] ->
					.forEach(
							data::insert); // OrderedMULinkedList<InflationData>) bad since Streams are monads.
		}
		return data;
	}

	/**
	 * Parse a line of inflation data and store as an instance of InflationData
	 *
	 * <p>
	 * Time Complexity: O(n) but n <= 13.
	 *
	 * @param columns
	 * @returns InflationData
	 */
	private InflationData parseInflationData(String[] columns) {
		int year = CSV.parseIntOrDefault(columns[0].trim(), 0);
		InflationData data = new InflationData(year);
		IntStream.rangeClosed(MIN_MONTH, MAX_MONTH)
				.forEach(
						month -> {
							double rate = CSV.parseDoubleOrZero(columns[month].trim());
							data.setRate(month, rate / ONE_HUNDRED_DOUBLE);
						});
		return data;
	}

	/**
	 * Parse a single line from a csv to populate the fields of and store as
	 * FinanceRecord.
	 *
	 * <p>
	 * If there are less columns than the immutable fields in {@link FinanceRecord},
	 * then this will return the default FinanceRecord which is invalid. This is to
	 * keep track of the number of records read from the file without calculating
	 * the currentDebt and currentSavings fields for records we already know are
	 * invalid before the builder builds it. Otherwise, the method returns a
	 * FinanceRecord that can either be valid or invalid. First the builder sets all
	 * of its fields from each column. Then, the builder will validate that each
	 * field is valid as determined by {@link RecordValidator}. If each field read
	 * in from the csv is valid, then it will set the flags and calculate the
	 * currentSavings/currentDebt fields.
	 *
	 * @param columns a row from a csv file containing finance records
	 * @return an instance of a FinanceRecord whose fields come from the csv row.
	 */
	private FinanceRecord parseLine(MUArray<String> columns) {
		// this is horrifying still. I can't figure out a cleaner way to do this.
		return (columns.size() < NUMBER_OF_COLUMNS)
				? new FinanceRecordBuilder()
						.build() // default record with invalid fields.
				: new FinanceRecordBuilder(new RecordValidator())
						.userID(columns.get(FinanceField.USER_ID.toIndex()).trim())
						.age(CSV.parseIntOrDefault(columns.get(FinanceField.AGE.toIndex()).trim(), 0))
						.gender(Gender.fromString(columns.get(FinanceField.GENDER.toIndex()).trim()))
						.educationLevel(
								EducationLevel.fromString(
										columns.get(FinanceField.EDUCATION_LEVEL.toIndex()).trim()))
						.employmentStatus(
								EmploymentStatus.fromString(
										columns.get(FinanceField.EMPLOYMENT_STATUS.toIndex()).trim()))
						.jobTitle(columns.get(FinanceField.JOB_TITLE.toIndex()).trim())
						.monthlyIncomeUSD(
								CSV.parseDoubleOrNaN(columns.get(FinanceField.MONTHLY_INCOME.toIndex()).trim()))
						.monthlyExpensesUSD(
								CSV.parseDoubleOrNaN(columns.get(FinanceField.MONTHLY_EXPENSES.toIndex()).trim()))
						.savingsUSD(CSV.parseDoubleOrNaN(columns.get(FinanceField.SAVINGS.toIndex()).trim()))
						.hasLoan(columns.get(FinanceField.HAS_LOAN.toIndex()).trim())
						.loanType(LoanType.fromString(columns.get(FinanceField.LOAN_TYPE.toIndex()).trim()))
						.loanAmount(
								CSV.parseDoubleOrNaN(columns.get(FinanceField.LOAN_AMOUNT.toIndex()).trim()))
						.loanTermMonths(
								CSV.parseIntOrDefault(
										columns.get(FinanceField.LOAN_TERM_MONTHS.toIndex()).trim(), 0))
						.monthlyEMIUSD(
								CSV.parseDoubleOrNaN(columns.get(FinanceField.MONTHLY_EMI.toIndex()).trim()))
						.loanInterestRatePct(
								CSV.parseDoubleOrNaN(columns.get(FinanceField.LOAN_INTEREST_RATE.toIndex()).trim()))
						.debtToIncomeRatio(
								CSV.parseDoubleOrNaN(
										columns.get(FinanceField.DEBT_TO_INCOME_RATIO.toIndex()).trim()))
						.creditScore(
								CSV.parseIntOrDefault(columns.get(FinanceField.CREDIT_SCORE.toIndex()).trim(), 0))
						.savingsToIncomeRatio(
								CSV.parseDoubleOrNaN(
										columns.get(FinanceField.SAVINGS_TO_INCOME_RATIO.toIndex()).trim()))
						.region(Region.fromString(columns.get(FinanceField.REGION.toIndex()).trim()))
						.recordDate(CSV.parseDate(columns.get(FinanceField.RECORD_DATE.toIndex()).trim()))
						.validate()
						.withInflationAdjustments(this.calculator)
						.withFlags()
						.build();
	}

	/**
	 * Get the {@link InflationCalculator} of the dataloader.
	 *
	 * @return {@link InflationCalculator}
	 */
	public InflationCalculator getCalculator() {
		return this.calculator;
	}

	/**
	 * Set the field stagedRecords. ONLY TO BE USED FOR TESTS.
	 *
	 * @param list {@link AVLTree}
	 */
	public void setStagedRecords(AVLTree<FinanceRecord> list) {
		this.stagedRecords = list;
	}
}
