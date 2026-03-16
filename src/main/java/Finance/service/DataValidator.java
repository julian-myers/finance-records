package Finance.service;

import Finance.model.FinanceRecord;
import Finance.model.structure.AVLTree;
import java.util.Iterator;

/** Responsible for counting duplicates, invalid records, and flagged records */
public class DataValidator {

	/**
	 * Counts duplicate records in the array.
	 *
	 * <p>
	 * Time Complexity: O(n log n).
	 *
	 * @param allRecords
	 * @return the number of duplicates in passed MUArray.
	 */
	public static int countDuplicates(AVLTree<FinanceRecord> records) {
		if (records.size() <= 1) {
			return 0;
		}
		Iterator<FinanceRecord> iterator = records.iterator();
		int duplicates = 0;
		FinanceRecord previous = iterator.next();
		while (iterator.hasNext()) {
			FinanceRecord current = iterator.next();
			if (previous.equals(current))
				duplicates++;
			previous = current;
		}
		return duplicates;
	}

	/**
	 * Counts the number of invalid records in the array.
	 *
	 * <p>
	 * Time Complexity: O(n)
	 *
	 * @param allRecords
	 * @return the number of invalid records inside of the passed array.
	 */
	public static int countInvalidRecords(AVLTree<FinanceRecord> records) {
		int invalidCount = 0;
		for (FinanceRecord record : records) {
			if (!record.isValid()) {
				invalidCount++;
			}
		}
		return invalidCount;
	}

	/**
	 * Count the number of flagged records.
	 *
	 * <p>
	 * Time Complexity: O(n)
	 *
	 * @param records AVLTree of records
	 * @return the number of flagged records found.
	 */
	public static int countFlaggedRecords(AVLTree<FinanceRecord> records) {
		return (int) records.stream().filter(FinanceRecord::isFlagged).count();
	}
}
