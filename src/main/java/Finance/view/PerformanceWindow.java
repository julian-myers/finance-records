package Finance.view;

public class PerformanceWindow extends Window {

	public PerformanceWindow() {
		super("Top Performers");
	}

	@Override
	public void drawContent() {
		int row = 2;
		int column = 2;
		moveCursorRelative(row + 1, column);
		System.out.print("Top performers!");
		moveCursorRelative(row + 2, column);
		System.out.print("Enter year to get top 5 performers in that year");
		moveCursorRelative(row + 3, column);
		System.out.print("\"overall\" to get the top 5 overall");
		moveCursorRelative(row + 5, column);
	}
}
