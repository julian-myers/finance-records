package Finance.util;

import Finance.model.FinanceEnum;
import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.structure.MUArray;

import java.util.Comparator;

public class Searcher implements FinanceConstants {

	private Searcher() {
		throw new UnsupportedOperationException("Utility class should not be instantiated.");
	}

	/**
	 * Binary search method that returns index or insertion point if no match is
	 * found.
	 * This will be used during file loading for duplication checks.
	 *
	 * @param records the records to search in
	 * @param field   the index of the field to search on
	 * @param target  the value to search for
	 * @return index of matching record or, if no match -(insertion point + 1).
	 */
	public static int binarySearchIndex(MUArray<FinanceRecord> records, int field, Object target) {
		if (records.isEmpty()) {
			return -1; // insertion point at 0.
		}

		FinanceRecord temp = new FinanceRecordBuilder()
				.setField(FinanceField.fromIndex(field), target)
				.build();
		Comparator<FinanceRecord> comparator = FinanceRecord.compareByField(field);
		int left = 0;
		int right = records.size() - 1;

		while (left <= right) {
			int mid = left + (right - left) / 2;
			int comparison = comparator.compare(records.get(mid), temp);
			if (comparison == 0) {
				return mid;
			} else if (comparison < 0) {
				left = mid + 1;
			} else {
				right = mid - 1;
			}
		}
		// return -(insertion point + 1)
		return -(left + 1);
	}

	/**
	 * Use binary search when records are already sorted by the same type as the
	 * target.
	 *
	 * <p>
	 * Time Complexity: O(log n + k) where, presumably k << n.
	 *
	 * <p>
	 * For all unique fields: O(log n)
	 *
	 * <p>
	 * For a subset of matches: O(log n + k) such that k << n.
	 *
	 * <p>
	 * Degenerate case: O(n) = linear search
	 *
	 * @param records the records to search through
	 * @param field   the integer representation of the field to search for (the
	 *                column index of the
	 *                csv)
	 * @param target  The item to search for.
	 * @return an MU Array of matching results.
	 */
	public static MUArray<FinanceRecord> binarySearchExact(
			MUArray<FinanceRecord> records, int field, Object target) {
		MUArray<FinanceRecord> results = new MUArray<>();
		if (records.size() == 0)
			return results;
		// making a dummy record since our comparators are for finance records.
		// makes me think that maybe it would be better to make this search
		// class be generic, but also may not be necessary.
		FinanceRecord temp = new FinanceRecordBuilder()
				.setField(FinanceField.fromIndex(field), target)
				.build();
		// find all indices whose values match the target
		int lowerBound = findLowerBound(records, field, target, temp, 0, records.size() - 1);
		int upperBound = findUpperBound(records, field, target, temp, 0, records.size() - 1);
		// -> (lowerBound, upperbound - 1) := interval of such indices
		for (int i = lowerBound; i < upperBound; i++) {
			results.add(records.get(i));
		}
		return results;
	}

	/**
	 * Binary search with conditions such that it finds the first element that is
	 * greater than or
	 * equal to the target The only reason to use greater than or equal to here is
	 * incase of no exact
	 * match. Otherwise it would just be the first index whose value is strictly
	 * equal to the target.
	 *
	 * <p>
	 * Time Complexity: O(log n)
	 *
	 * @param records MUArray of finance records
	 * @param field   the integer representation of the field to search for (the
	 *                column index of the
	 *                csv)
	 * @param target  the item to search for
	 * @param temp    a temporary instance of FinanceRecord where the field value
	 *                matches the target
	 *                value for comparison
	 * @param left    left/lower bound of the search window
	 * @param right   the right/upper bound of the search window
	 * @return the index of the first element whose value is greater than or equal
	 *         to the target.
	 */
	private static int findLowerBound(
			MUArray<FinanceRecord> records,
			int field,
			Object target,
			FinanceRecord temp,
			int left,
			int right) {
		// base case: no solutions
		// so it finds the closest one
		if (left > right) {
			return left;
		}
		int mid = left + (right - left) / 2;
		Comparator<FinanceRecord> comparator = FinanceRecord.compareByField(field);
		int comparison = comparator.compare(records.get(mid), temp);
		if (comparison >= 0) {
			return findLowerBound(records, field, target, temp, left, mid - 1);
		} else {
			return findLowerBound(records, field, target, temp, mid + 1, right);
		}
	}

	/**
	 * Binary search with conditions such that it finds the first element that is
	 * strictly greater
	 * than the target rather than the target itself.
	 *
	 * <p>
	 * Time Complexity: O(log n)
	 *
	 * @param records MUArray of finance records
	 * @param field   the integer representation of the field to search for (the
	 *                column index of the
	 *                csv)
	 * @param target  the item to search for
	 * @param temp    a temporary instance of FinanceRecord where the field value
	 *                matches the target
	 *                value for comparison
	 * @param left    left/lower bound of the search window
	 * @param right   the right/upper bound of the search window
	 * @return the index of the first element whose value is greater than the
	 *         target.
	 */
	private static int findUpperBound(
			MUArray<FinanceRecord> records,
			int field,
			Object target,
			FinanceRecord temp,
			int left,
			int right) {
		// base case: no solutions
		// so it finds the closest one
		if (left > right) {
			return left;
		}
		int mid = left + (right - left) / 2;
		Comparator<FinanceRecord> comparator = FinanceRecord.compareByField(field);
		int comparison = comparator.compare(records.get(mid), temp);
		if (comparison > 0) {
			return findUpperBound(records, field, target, temp, left, mid - 1);
		} else {
			return findUpperBound(records, field, target, temp, mid + 1, right);
		}
	}

	/**
	 * Linearly search for all occurences of target an store in an MUArray.
	 *
	 * <p>
	 * Time Complexity: O(n)
	 *
	 * @param records the records to search through
	 * @param field   the integer representation of the field to search for (the
	 *                column index of the
	 *                csv)
	 * @param target  the item to search for
	 * @return an MUArray of matching results
	 */
	public static MUArray<FinanceRecord> linearSearchExact(
			MUArray<FinanceRecord> records, int field, Object target) {
		MUArray<FinanceRecord> results = new MUArray<>();
		for (FinanceRecord record : records) {
			Object fieldValue = record.getFieldByInt(field);
			boolean matches = (target == null) ? (fieldValue == null) : target.equals(fieldValue);

			if (matches) {
				results.add(record);
			}
		}
		return results;
	}

	/**
	 * Performs linear search for fing partial substrings.
	 *
	 * <p>
	 * Time Complexity: O(n)
	 *
	 * @param records      array to search in
	 * @param fieldIndex   String/enum field index to search in
	 * @param searchString the user passed search query
	 * @return MUArray of records whose specified field contains the substring.
	 */
	public static MUArray<FinanceRecord> linearPartialSearch(
			MUArray<FinanceRecord> records, int fieldIndex, String searchString) {
		MUArray<FinanceRecord> results = new MUArray<>();
		// avoid NPE
		if (searchString == null || searchString.isEmpty()) {
			return results;
		}
		String searchLower = searchString.toLowerCase();
		for (FinanceRecord record : records) {
			Object fieldValue = record.getFieldByInt(fieldIndex);
			// if it is one of the fields that are stored as a string
			if (fieldValue instanceof String) {
				String valueString = ((String) fieldValue).toLowerCase();
				if (valueString.contains(searchLower)) {
					results.add(record);
				}
			}
			// if it is one of the enums, then convert to string then check.
			if (fieldValue instanceof FinanceEnum<?>) {
				String valueString = ((FinanceEnum<?>) fieldValue).toString().toLowerCase();
				if (valueString.contains(searchLower)) {
					results.add(record);
				}
			}
		}
		return results;
	}
}
