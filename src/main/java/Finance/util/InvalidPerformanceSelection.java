package Finance.util;

public class InvalidPerformanceSelection extends Exception {
	public InvalidPerformanceSelection(String input) {
		super("Invalid input of " + input);
	}
}
