package Finance.view;

public class MergeWindow extends Window {

	private String prompt;

	public MergeWindow(String prompt) {
		super("Merge");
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
