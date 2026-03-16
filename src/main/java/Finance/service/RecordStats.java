package Finance.service;

public class RecordStats {

	private int totalRecordsRead;
	private int recordsInMemory;
	private int duplicateRecords;
	private int flaggedRecords;
	private int invalidRecords;

	/**
	 * Default Constructor that sets all fields to 0.
	 */
	public RecordStats() {
		this.totalRecordsRead = 0;
		this.recordsInMemory = 0;
		this.duplicateRecords = 0;
		this.flaggedRecords = 0;
		this.invalidRecords = 0;
	}

	/**
	 * @return number of records being stored in RecordsStorage.list;
	 */
	public int getRecordsInMemory() {
		return recordsInMemory;
	}

	/**
	 * @return number total number of duplicate records.
	 */
	public int getDuplicateRecords() {
		return duplicateRecords;
	}

	/**
	 * @return total number of records read.
	 */
	public int getTotalRecordsRead() {
		return totalRecordsRead;
	}

	/**
	 * @return number of invalid records read.
	 */
	public int getInvalidRecords() {
		return invalidRecords;
	}

	/**
	 * @return number of flagged records stored.
	 */
	public int getFlaggedRecords() {
		return flaggedRecords;
	}

	/**
	 * @param totalRecordsRead number of total records read.
	 */
	public void setTotalRecordsRead(int totalRecordsRead) {
		this.totalRecordsRead = totalRecordsRead;
	}

	/**
	 * @param recordsInMemory number of records being stored in RecordsStorage.list
	 */
	public void setRecordsInMemory(int recordsInMemory) {
		this.recordsInMemory = recordsInMemory;
	}

	/**
	 * @param duplicateRecords number of duplicate records read.
	 */
	public void setDuplicateRecords(int duplicateRecords) {
		this.duplicateRecords = duplicateRecords;
	}

	/**
	 * @param flaggedRecords number of flagged records read.
	 */
	public void setFlaggedRecords(int flaggedRecords) {
		this.flaggedRecords = flaggedRecords;
	}

	/**
	 * @param invalidRecords number of invalid records read.
	 */
	public void setInvalidRecords(int invalidRecords) {
		this.invalidRecords = invalidRecords;
	}

	/**
	 * Add to the count of records in memory instead of replacing.
	 * 
	 * @param count amount to add
	 */
	public void updateRecordsInMemory(int count) {
		this.recordsInMemory += count;
	}

	/**
	 * Add to the count of records in memory instead of replacing.
	 * 
	 * @param count amount to add
	 */
	public void updateTotalRecordsRead(int count) {
		this.totalRecordsRead += count;
	}

	/**
	 * Add to the count of records in memory instead of replacing.
	 * 
	 * @param count amount to add
	 */
	public void updateDuplicateRecords(int count) {
		this.duplicateRecords += count;
	}

	/**
	 * Add to the count of flagged records instead of replacing.
	 * 
	 * @param count amount to add
	 */
	public void updateFlaggedRecords(int count) {
		this.flaggedRecords += count;
	}

	/**
	 * Add to the count of invalid record instead of replacing.
	 * 
	 * @param count amount to add
	 */
	public void updateInvalidCount(int count) {
		this.invalidRecords += count;
	}

	/** print line at end of results */
	@Override
	public String toString() {
		return "Data lines read: "
				+ this.totalRecordsRead
				+ ";Records in memory: "
				+ this.recordsInMemory
				+ ";Invalid records: "
				+ this.invalidRecords
				+ ";Duplicate Records: "
				+ this.duplicateRecords
				+ ";Flagged Records: "
				+ this.flaggedRecords;
	}
}
