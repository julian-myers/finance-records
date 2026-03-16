package Finance.util;

public class NoStagedRecordsException extends Exception {

	public NoStagedRecordsException() {
		super("Data loader currently does not have any staged records.");
	}

}
