package Finance.util;

import java.time.LocalDate;

/** Constants that are shared by several files in the program */
public interface FinanceConstants {
	int MIN_AGE = 18;
	int MAX_AGE = 70;
	int MIN_CREDIT_SCORE = 300;
	int MAX_CREDIT_SCORE = 850;
	LocalDate MIN_RECORD_DATE = LocalDate.of(2019, 1, 1);
	int MIN_RECORD_YEAR = 2019;
	double MAX_INTEREST_RATE = 60.0;
	double SUS_STUDENT_SAVINGS_AMOUNT = 500000.0;
	double HIGH_MONTHLY_INCOME = 5000.0;
	double HIGH_SAVINGS_AGE_RATIO = 10000.0;
	double HIGH_SAVINGS_INCOME_RATIO = 100.0;
	int LOW_AGE_FOR_PHD = 23;
	double HIGH_DEBT_TO_INCOME_RATIO = 1.0;
	int MAX_MONTH = 12;
	int MIN_MONTH = 1;
	double DEFAULT_INFLATION_RATE = 1.0;
	int END_YEAR = 2024;
	int MAX_FIELD_INDEX = 22;
	int MIN_FIELD_INDEX = 0;
	int YEAR_2025 = 2025;
	int NUMBER_OF_TOP_PERFORMERS = 5;
	double ONE_HUNDRED_DOUBLE = 100.0;
	int DEFAULT_INT_FIELD_VALUE_ZERO = 0;
	double DEFAULT_DOUBLE_FIELD_VALUE_ZERO = 0.0;
	LocalDate DEFAULT_RECORD_DATE = LocalDate.of(2015, 1, 1);
	int NUMBER_OF_COLUMNS = 20;
	String INFLATION_DATA_PATH = "data/inflation_rate.csv";
	String INFLATION_DATA_HEADER = "Year,Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec,Ave";
	String RECORDS_CSV_HEADER = "user_id,age,gender,education_level,employment_status,job_title,"
			+ "monthly_income_usd,monthly_expenses_usd,savings_usd,has_loan,loan_type,loan_amount_usd,"
			+ "loan_term_months,monthly_emi_usd,loan_interest_rate_pct,debt_to_income_ratio,"
			+ "credit_score,savings_to_income_ratio,region,record_date";
}
