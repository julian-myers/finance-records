package Finance.view;

public class PurgeWindow extends Window {

	private String prompt;

	public PurgeWindow(String prompt) {
		super("Purge");
		this.prompt = prompt;
	}

	@Override
	public void drawContent() {
		int row = 1;
		int column = 1;
		writeAt(row, column, this.prompt);
		moveCursorRelative(row + 1, column);
		System.out.print("⇒");
		moveCursorRelative(row + 1, column + 2);
	}
}
