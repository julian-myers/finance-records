package Finance.service;

import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.structure.AVLTree;
import Finance.model.structure.MUArray;
import Finance.model.structure.MUHashTable;
import Finance.model.structure.OrderedMULinkedList;
import Finance.util.FinanceConstants;
import Finance.util.NoStagedRecordsException;
import java.io.IOException;
import java.util.Comparator;

/**
 * Wrapper class that does the Finance Record processing Handles loading,
 * validation, inflation
 * adjustments, and searching. Only saves valid records.
 *
 * <p>
 * this does most of the heavy lifting of the program.
 */
public class DataProcessor implements FinanceConstants {

	private RecordsStorage records;
	private final DataLoader loader;
	private DataMutator mutator;
	private final RecordStats stats;
	private final SearchService searchService;

	/**
	 * Constructor!
	 *
	 * @param inflationRatesPath the path to file containing the inflation data to
	 *                           initialize the
	 *                           DataLoader.
	 * @throws IOException if the passed file path cannot be read.
	 */
	public DataProcessor(String inflationRatesPath) throws IOException {
		this.stats = new RecordStats();
		this.loader = new DataLoader(inflationRatesPath, this.stats);
		this.searchService = new SearchService();
		this.records = new RecordsStorage();
		this.mutator = new DataMutator(records, stats);
	}

	public void initializeRecords() {
		this.records.setTree(this.loader.getStagedRecords().copy());
		this.records.precomputeTableSize();
		this.loader.getStagedRecords().clear();
		updateStats();
	}

	// ================ DataLoader methods ========================

	/** Set file to load the next set of records. */
	public void setFileToLoad(String file) {
		this.loader.setRecordsFile(file);
	}

	/**
	 * Load records, by staging them inside of {@link DataLoader}.
	 *
	 * @throws IOException if the set file is unable to be read.
	 */
	public void stageRecords() throws IOException {
		this.loader.loadRecords();
	}

	/**
	 * returns the {@link OrderedMULinkedList} of staged records.
	 *
	 * @return {@link OrderedMULinkedList} of staged records.
	 */
	public AVLTree<FinanceRecord> getStagedRecords() {
		return this.loader.getStagedRecords();
	}

	// ================ MURGE-PURGE =============================

	/**
	 * Merge the staged records stored in the DataLoader.
	 *
	 * @throws NoStagedRecordsException if the loader doesn't contain any staged
	 *                                  records.
	 */
	public void mergeStagedRecords() throws NoStagedRecordsException {
		mutator.mergeRecords(loader.getStagedRecords());
		loader.getStagedRecords().clear();
		updateStats();
	}

	/**
	 * Purge the staged records stored in the DataLoader.
	 *
	 * @throws NoStagedRecordsException if the loader hasn't staged any records.
	 */
	public void purgeStagedRecords() throws NoStagedRecordsException {
		mutator.purgeRecords(loader.getStagedRecords());
		loader.getStagedRecords().clear();
		updateStats();
	}

	public void updateStats() {
		this.stats.setRecordsInMemory(this.records.getRecords().size());
		this.stats.setFlaggedRecords(DataValidator.countFlaggedRecords(this.records.getRecords()));
	}

	// ==================== TEST HELPERS ===================================
	/**
	 * Set the stagedRecords field inside of the dataloader. ONLY FOR TESTS
	 *
	 * @param list {@link OrderedMULinkedList} containing instances
	 *             {@link FinanceRecord}.
	 */
	public void setStagedRecords(AVLTree<FinanceRecord> tree) {
		this.loader.setStagedRecords(tree);
	}

	/**
	 * Set the recordsList field. ONLY FOR TESTS
	 *
	 * @param list {@link OrderedMULinkedList} containing instances
	 *             {@link FinanceRecord}.
	 */
	public void setRecordsList(AVLTree<FinanceRecord> tree) {
		this.records.setTree(tree);
		this.stats.setTotalRecordsRead(tree.size());
	}

	// ================= Accessors =============================

	/** print line at end of results */
	public String getCountSummary() {
		return stats.toString();
	}

	/**
	 * Gets the MUArray of valid records
	 *
	 * @return {@link OrderedMULinkedList} containg the valid instances of
	 *         {@link FinanceRecord}
	 */
	public AVLTree<FinanceRecord> getRecordsList() {
		return this.records.getRecords();
	}

	/**
	 * get the set of records as an instance of {@link MUArray}.
	 *
	 * @return the set of records stored as {@link MUArray}.
	 */
	public MUArray<FinanceRecord> getRecordsArray() {
		return this.records.getArray();
	}

	/**
	 * get the set of records as an instance of {@link MUHashTable}.
	 *
	 * @return the set of records stored as {@link MUHashTable}.
	 */
	public MUHashTable<String, FinanceRecord> getHashTable() {
		return this.records.getTable();
	}

	/**
	 * @return an instance of {@link RecordStats} containing counts.
	 */
	public RecordStats getStats() {
		return stats;
	}

	/**
	 * Get the instance of RecordsStorage.
	 *
	 * @return the current instance of RecordsStorage
	 */
	public RecordsStorage getStoredRecords() {
		return this.records;
	}

	/**
	 * Check whether the search service's most recent search was partial.
	 *
	 * @return true if the most recent search was partial.
	 */
	public boolean wasPartialSearch() {
		return this.searchService.isPartialSearch();
	}

	// =========== SORT METHODS =========================

	/**
	 * Sort the finance record array by a specific field.
	 *
	 * <p>
	 * Overload 1: pass enum
	 *
	 * @param field integer representing the column of the csv file
	 * @pre MUArray<FinanceRecord> sorted/unsorted
	 * @post MUArray<FinanceRecord> sorted by passed field.
	 */
	public void sortByField(FinanceField field) {
		MUArray<FinanceRecord> array = this.records.getArray();
		Comparator<FinanceRecord> comparator = FinanceRecord.compareByField(field);
		array.quickSort(comparator);
		searchService.setSortField(field);
	}

	/**
	 * Sort the finance record array by a specific field.
	 *
	 * <p>
	 * Overload 2: pass index
	 *
	 * @param field enum representing the field
	 * @pre MUArray<FinanceRecord> sorted/unsorted
	 * @post MUArray<FinanceRecord> sorted by passed field.
	 */
	public void sortByField(int field) {
		sortByField(FinanceField.fromIndex(field));
	}

	// ================== SEARCH METHODS =======================

	/**
	 * Calls smart search from FinanceSearchService if the field is anything other
	 * than UserID.
	 * Otherwise, this uses the hashtable to find results.
	 *
	 * @param field  the field to search under.
	 * @param target
	 * @return An MUArray of matching results if any.
	 */
	public MUArray<FinanceRecord> smartSearch(int field, Object target) {
		if (field != FinanceField.USER_ID.toIndex()) {
			this.searchService.setRecords(this.records.getArray());
			return searchService.smartSearch(field, target);
		}
		MUArray<FinanceRecord> result = new MUArray<>();
		var table = getHashTable();
		FinanceRecord record = table.get((String) target);
		if (record != null) {
			result.add(record);
			return result;
		} else {
			searchService.setPartialSearch(true);
			return table.findPartialMatches((String) target);
		}
	}

	/**
	 * Determine whether or not the MUArray is sorted by the passed field.
	 *
	 * @param field
	 * @return true if the array is sorted by the passed field, else if false.
	 */
	public boolean isSortedBy(int field) {
		return searchService.isSortedBy(field);
	}

	// ================ PERFORMANCE METHODS ======================

	/**
	 * Get overall top performers Calls getTopPerformers from PerformersService
	 *
	 * @return sorted MUArray of top 5 performers overall.
	 * @see PerformersService
	 */
	public MUArray<FinanceRecord> getTopPerformers() {
		return PerformersService.getTopPerformers(this.records.getArray());
	}

	/**
	 * Get top performers from specific year. Calls getTopPerformers from
	 * PerformersService
	 *
	 * @param year
	 * @return sorted MUArray of top 5 performers by passed year.
	 * @see PerformersService
	 */
	public MUArray<FinanceRecord> getTopPerformers(int year) {
		return PerformersService.getTopPerformers(this.records.getArray(), year);
	}
}
