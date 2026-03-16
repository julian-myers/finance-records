package Finance.service;

import Finance.model.FinanceRecord;
import Finance.model.structure.AVLTree;
import Finance.util.NoStagedRecordsException;

public class DataMutator {

	private RecordsStorage records;
	private RecordStats stats;

	/**
	 * Constructor
	 * 
	 * @param records instance of RecordsStorage
	 * @param stats   instance of RecordStats
	 */
	public DataMutator(RecordsStorage records, RecordStats stats) {
		this.records = records;
		this.stats = stats;
	}

	/**
	 * Merge the records in staged into the root list of records.
	 * 
	 * <p>
	 * TimeComplexity: O(n+m + k log k)
	 *
	 * @param staged records to add to the root AVLTree in
	 *               RecordsStorage
	 */
	public void mergeRecords(AVLTree<FinanceRecord> staged) throws NoStagedRecordsException {
		if (staged.isEmpty()) {
			throw new NoStagedRecordsException();
		}

		int beforeSize = this.records.getRecords().size();
		int validStagedCount = (int) staged.stream().filter(FinanceRecord::isValid).count();

		AVLTree<FinanceRecord> mergedTree = this.records.getRecords().merge(staged, FinanceRecord::isValid);

		int expectedSize = beforeSize + validStagedCount;
		int actualSize = mergedTree.size();
		int duplicates = expectedSize - actualSize;

		this.records.setTree(mergedTree);
		stats.updateDuplicateRecords(duplicates);
		records.setArrayNeedsRebuild();
		records.setTableNeedsRebuild();
	}

	/**
	 * Remove a set of records that match set of staged records passed as an arg.
	 * 
	 * <p>
	 * Time Complexity: O(n log m).
	 * where n is the size of the staged records to purge and m is the size of the
	 * main tree.
	 * 
	 * @param staged records to remove from the root OrderedMULinkedList of records.
	 *
	 */
	public void purgeRecords(AVLTree<FinanceRecord> staged) throws NoStagedRecordsException {
		if (staged.isEmpty()) {
			throw new NoStagedRecordsException();
		}
		AVLTree<FinanceRecord> main = this.records.getRecords();
		staged.stream().forEach(record -> main.remove(record));
		this.records.setTableNeedsRebuild();
		this.records.setArrayNeedsRebuild();
	}
}
