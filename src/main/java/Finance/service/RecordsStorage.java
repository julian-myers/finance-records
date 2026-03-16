package Finance.service;

import Finance.model.FinanceRecord;
import Finance.model.structure.MUArray;
import Finance.model.structure.MUHashTable;
import Finance.model.structure.AVLTree;

public class RecordsStorage {

	private AVLTree<FinanceRecord> tree;
	private MUArray<FinanceRecord> array;
	private MUHashTable<String, FinanceRecord> table;

	private boolean tableNeedsRebuild = true;
	private boolean arrayNeedsRebuild = true;

	/**
	 * Default constructor
	 */
	public RecordsStorage() {
		this.tree = new AVLTree<>();
		this.array = new MUArray<>();
		this.table = new MUHashTable<>();
	}

	/**
	 * @param list set the AVLTree of records.
	 */
	public void setTree(AVLTree<FinanceRecord> tree) {
		this.tree = tree;
	}

	/**
	 * Simply return the list of records.
	 * 
	 * @return instance of OrderedMULinkedList containing the records in memory.
	 */
	public AVLTree<FinanceRecord> getRecords() {
		return this.tree;
	}

	/**
	 * Refresh the elements of the recordsArray with the elements of the
	 * recordsList.
	 *
	 * This is to lazily load the MUArray of records.
	 */
	private void rebuildRecordsArray() {
		this.array.clear();
		for (FinanceRecord financeRecord : tree) {
			this.array.add(financeRecord);
		}
		this.arrayNeedsRebuild = false;
	}

	/**
	 * Refresh the hash table with values in the records list.
	 * This is so that we can lazily load the HashTable.
	 */
	private void rebuildHashTable() {
		MUHashTable<String, FinanceRecord> newTable = new MUHashTable<>(this.tree.size());
		tree.stream().forEach(record -> {
			String key = record.getUserID();
			newTable.put(key, record);
		});
		this.table = newTable;
		this.tableNeedsRebuild = false;
	}

	/**
	 * If array is not up to date, then update it and return it or just return it if
	 * is already up to date.
	 * 
	 * @return update instance of MUArray containing records.
	 */
	public MUArray<FinanceRecord> getArray() {
		if (this.arrayNeedsRebuild) {
			rebuildRecordsArray();
		}
		return this.array;
	}

	/**
	 * If table is not up to date, then update it and return it or just return it if
	 * it up to date.
	 * 
	 * @return updated instance MUHashTable containing records.
	 */
	public MUHashTable<String, FinanceRecord> getTable() {
		if (this.tableNeedsRebuild) {
			rebuildHashTable();
		}
		return this.table;
	}

	/**
	 * Update the boolean flag to track if array needs update before accessed.
	 */
	public void setArrayNeedsRebuild() {
		this.arrayNeedsRebuild = true;
	}

	/**
	 * Update the boolean flag to track if table needs update before accessed.
	 */
	public void setTableNeedsRebuild() {
		this.tableNeedsRebuild = true;
	}

	/**
	 * Precompute the size of the table as well as its schedule so that when we
	 * lazily load the table later, it won't take as long.
	 */
	public void precomputeTableSize() {
		this.table = new MUHashTable<>(this.tree.size());
	}
}
