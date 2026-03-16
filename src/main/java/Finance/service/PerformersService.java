package Finance.service;

import java.time.LocalDate;
import java.util.Comparator;

import Finance.model.FinanceRecord;
import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;

/**
 * Determines the records that have the best currentSavings to currentIncome
 * ratio.
 */
public class PerformersService implements FinanceConstants {

	/** Comparator that orders by net worth */
	private static final Comparator<FinanceRecord> NET_WORTH_COMPARATOR = (record1, record2) -> {
		double difference1 = record1.getCurrentSavings() - record1.getCurrentDebt();
		double difference2 = record2.getCurrentSavings() - record2.getCurrentDebt();
		return Double.compare(difference2, difference1);
	};

	/**
	 * Returns of an MUArray of the top 5 performers overall in terms of difference
	 * in debt and
	 * savings
	 *
	 * <p>
	 * Overload 2: overall
	 *
	 * @return top 5 overall performers
	 */
	public static MUArray<FinanceRecord> getTopPerformers(MUArray<FinanceRecord> records) {
		if (records.size() == 0) {
			return new MUArray<>(); // avoid NPE
		}
		// copy incase we pass a reference.
		MUArray<FinanceRecord> sortedRecords = records.copy();
		sortedRecords.quickSort(NET_WORTH_COMPARATOR);
		int upperIndex = Math.min(NUMBER_OF_TOP_PERFORMERS, records.size());
		return sortedRecords.getSubArray(0, upperIndex - 1);
	}

	/**
	 * Returns an MUArray of the top performers by difference in savings and debt
	 *
	 * <p>
	 * overload 1: by year
	 *
	 * @param year the for which the top performers of will be returned
	 * @return top 5 performers by year
	 */
	public static MUArray<FinanceRecord> getTopPerformers(MUArray<FinanceRecord> records, int year) {
		MUArray<FinanceRecord> yearRecords = new MUArray<>();
		// I figure better to just do a linear search. Otherwise we would
		// might have to sort twice.
		// Also, since we are searching by year and not the full recordDate,
		// we have to implement it differently from the search methods in Searcher.
		for (FinanceRecord record : records) {
			LocalDate recordDate = record.getRecordDate();
			if (recordDate != null && recordDate.getYear() == year) {
				yearRecords.add(record);
			}
		}
		if (yearRecords.size() == 0) {
			System.out.println("No records found for year " + year);
			return new MUArray<>();
		}
		yearRecords.quickSort(NET_WORTH_COMPARATOR);
		int upperIndex = Math.min(5, yearRecords.size());
		return yearRecords.getSubArray(0, upperIndex - 1);
	}
}
