package Finance.model;

import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;

/**
 * Class that represents a year's worth of monthly infaltion rates.
 */
public class InflationData implements FinanceConstants, Comparable<InflationData> {

	private int year;
	private MUArray<Double> monthlyRates;

	/**
	 * Constructor
	 * 
	 * @param year
	 */
	public InflationData(int year) {
		this.year = year;
		this.monthlyRates = new MUArray<>(MAX_MONTH);
	}

	/**
	 * @return the integer representation of a year
	 */
	public int getYear() {
		return year;
	}

	/**
	 * @param month
	 * @return the inflation rate of the passed month.
	 */
	public Double getRate(int month) {
		return (month >= MIN_MONTH && month <= MAX_MONTH) ? monthlyRates.get(month - 1) : 0.0;
	}

	/**
	 * set the rate for the passed month.
	 * 
	 * @param month the month you want to set the rate for.
	 * @param rate  the inflation rate for that month.
	 */
	public void setRate(int month, double rate) {
		if (month >= MIN_MONTH && month <= MAX_MONTH) {
			monthlyRates.addAt(rate, month - 1);
		}
	}

	/**
	 * Compare other instances of inflation data to current by year.
	 * 
	 * @param other
	 * @return positive int if this instance's year is greater than other's
	 */
	@Override
	public int compareTo(InflationData other) {
		return Integer.compare(this.year, other.year);
	}
}
