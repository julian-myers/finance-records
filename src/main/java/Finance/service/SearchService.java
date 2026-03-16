package Finance.service;

import Finance.model.FinanceEnum;
import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;
import Finance.util.Searcher;

public class SearchService implements FinanceConstants {

	private MUArray<FinanceRecord> records;
	private FinanceField currentSortField;
	private boolean partialSearch = false;

	/**
	 * Default Constructor sets the fields records and currentSortField as null.
	 */
	public SearchService() {
		this.records = null;
		this.currentSortField = null;
	}

	/**
	 * Set the current sort field.
	 */
	public void setSortField(FinanceField field) {
		this.currentSortField = field;
	}

	/**
	 * checks if records are sort by a specific field.
	 * 
	 * @param field the field to check.
	 * @return true if records are sorted by passed field.
	 */
	public boolean isSortedBy(FinanceField field) {
		return currentSortField != null && currentSortField == field;
	}

	/**
	 * Checks if records are sorted by a specific field index
	 * 
	 * @param fieldIndex the integer representing the fields index
	 * @return true if the recordds are sorted by that field.
	 */
	public boolean isSortedBy(int fieldIndex) {
		return isSortedBy(FinanceField.fromIndex(fieldIndex));
	}

	/**
	 * Automatically selects the best search method based on whether or
	 * not records are sorted and what type of field is being searched.
	 *
	 * @param fieldIndex
	 * @param target     the value to search for.
	 * @return MUArray of matches.
	 */
	public MUArray<FinanceRecord> smartSearch(int field, Object target) {
		MUArray<FinanceRecord> results;

		if (this.isSortedBy(field)) {
			results = Searcher.binarySearchExact(this.records, field, target);
		} else {
			results = Searcher.linearSearchExact(this.records, field, target);
		}

		// if no results for the above and the field is string/enum.
		if (results.isEmpty() && isStringField(field)) {
			String targetString;

			// cast accordingly
			if (target instanceof String) {
				targetString = (String) target;
			} else if (target instanceof FinanceEnum<?>) {
				targetString = ((FinanceEnum<?>) target).toString();
			} else {
				targetString = target.toString();
			}
			results = Searcher.linearPartialSearch(this.records, field, targetString);
			this.partialSearch = true;
		}
		return results;
	}

	/**
	 * Performs an exact search
	 *
	 * @param fieldIndex the field to search in
	 * @param target     the value to search for
	 * @return MUArray of matching records
	 */
	public MUArray<FinanceRecord> exactSearch(int fieldIndex, Object target) {
		if (isSortedBy(fieldIndex)) {
			return Searcher.binarySearchExact(records, fieldIndex, target);
		} else {
			return Searcher.linearSearchExact(records, fieldIndex, target);
		}
	}

	/**
	 * Performs a partial string search
	 *
	 * @param fieldIndex   the field to search in
	 * @param searchString the substring to search for
	 * @return MUArray of matching records
	 */
	public MUArray<FinanceRecord> partialSearch(int fieldIndex, String searchString) {
		if (!isStringField(fieldIndex)) {
			throw new IllegalArgumentException("Partial search only works on string/enum fields");
		}
		return Searcher.linearPartialSearch(records, fieldIndex, searchString);
	}

	/**
	 * Check whether or not a field is a string or a FinanceEnum for the sake of
	 * determining whether
	 * to partial search or not.
	 */
	private static boolean isStringField(int field) {
		if (field > MAX_FIELD_INDEX || field < MIN_FIELD_INDEX) {
			throw new IllegalArgumentException(field + "is not a valid field index");
		}
		FinanceField financeField = FinanceField.fromIndex(field);
		switch (financeField) {
			case USER_ID:
			case GENDER:
			case EMPLOYMENT_STATUS:
			case EDUCATION_LEVEL:
			case JOB_TITLE:
			case LOAN_TYPE:
			case REGION:
				return true;
			default:
				return false;
		}
	}

	/**
	 * update the records being searched.
	 * 
	 * @param records new records
	 */
	public void setRecords(MUArray<FinanceRecord> records) {
		this.records = records;
	}

	/**
	 * get the current records being searched or to be searched..
	 *
	 * @return MUArray of records.
	 */
	public MUArray<FinanceRecord> getRecords() {
		return records;
	}

	/**
	 * Check to see if the most recent search performed was partial or not.
	 * 
	 * @return true if partial search was performed.
	 */
	public boolean isPartialSearch() {
		return this.partialSearch;
	}

	/**
	 * Set if the most recent search was partial.
	 * 
	 * @param partialSearch true or false
	 */
	public void setPartialSearch(boolean partialSearch) {
		this.partialSearch = partialSearch;
	}
}
