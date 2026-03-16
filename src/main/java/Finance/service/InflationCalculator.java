package Finance.service;

import Finance.model.InflationData;
import Finance.model.structure.OrderedMULinkedList;
import Finance.util.FinanceConstants;
import java.time.LocalDate;
import java.time.Period;
import java.util.NoSuchElementException;

/** Class for calculating the cumulative rates */
public class InflationCalculator implements FinanceConstants {
	private final OrderedMULinkedList<InflationData> yearlyData;
	private final LocalDate endDate;

	/**
	 * Constructor
	 *
	 * @param yearlyData {@link OrderedMULinkedList} containing instances of
	 *                   {@link InflationData}
	 */
	public InflationCalculator(OrderedMULinkedList<InflationData> yearlyData) {
		this.yearlyData = yearlyData;
		this.endDate = LocalDate.of(END_YEAR, MAX_MONTH, 1);
	}

	/**
	 * Find the data for a particular year
	 *
	 * @param year
	 * @return the inflation data for that year
	 * @throws NoSuchElementException if year is not found.
	 */
	private InflationData findYear(int year) {
		for (InflationData inflationData : yearlyData) {
			if (inflationData.getYear() == year) {
				return inflationData;
			}
		}
		throw new NoSuchElementException();
	}

	/**
	 * Calculate the cumulative factor of the inflation rates from the inital date
	 * to the last date in
	 * the csv file
	 * 
	 * @param startDate
	 * @return the cumulative factor
	 */
	public double calculateCumulativeFactor(LocalDate startDate) {
		return (startDate == null || (startDate.getYear() >= YEAR_2025))
				? DEFAULT_INFLATION_RATE
				: startDate
						.datesUntil(endDate.plusMonths(1), Period.ofMonths(1))
						.mapToDouble(this::getRateForDate)
						.map(rate -> 1.0 + rate)
						.reduce(1.0, (accumulator, factor) -> accumulator * factor);
	}

	/**
	 * Look up the particular inflation data for the passed date.
	 *
	 * @param date LocalDate
	 * @return 0.0 if no data. Else return the rate of inflation for the passed date
	 *         by its exact
	 *         month
	 */
	private double getRateForDate(LocalDate date) throws NoSuchElementException {
		int year = date.getYear();
		int month = date.getMonthValue();
		InflationData data = findYear(year);
		return (data != null) ? data.getRate(month) : 0.0;
	}

	/**
	 * adjust a value for inflation by passing the value and the date that value
	 * would have been
	 * recorded (i.e FinanceRecord.recordDate)
	 *
	 * @param amount
	 * @param startDate
	 * @return amount * cumulative factor
	 */
	public double adjustForInflation(double amount, LocalDate startDate) {
		return amount * calculateCumulativeFactor(startDate);
	}
}
