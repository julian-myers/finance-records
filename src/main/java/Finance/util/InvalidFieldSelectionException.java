package Finance.util;

public class InvalidFieldSelectionException extends Exception {
	public InvalidFieldSelectionException(int selection) {
		super("Invalid selection of " + selection);
	}

	public InvalidFieldSelectionException(String choice) {
		super("Invalid Selection of " + choice);
	}
}
