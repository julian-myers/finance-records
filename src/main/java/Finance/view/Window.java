package Finance.view;

public abstract class Window implements WindowConstants {

	protected Position position;
	protected Dimensions dimensions;
	protected String title;
	protected boolean visible;

	/**
	 * Create a new instance of a window.
	 * 
	 * @param row     initial row of the buffer
	 * @param column  initial column of the buffer
	 * @param height  height of the window
	 * @param width   width of the window
	 * @param title   title of the window
	 * @param visible probably unnecessary remove.
	 */
	public Window(int row, int column, int height, int width, String title, boolean visible) {
		this.position = new Position(row, column);
		this.dimensions = new Dimensions(height, width);
		this.title = title;
		this.visible = visible;
	}

	public Window(String title) {
		this.position = new Position(DEFAULT_X, DEFAULT_Y);
		this.dimensions = new Dimensions(DEFAULT_HEIGHT, DEFAULT_WIDTH);
		this.title = title;
	}

	/**
	 * Defines the boundaries of the window and draws using the unicode characters.
	 */
	public void drawWindow() {
		moveCursor(this.position);
		System.out.print(TOP_LEFT);
		if (this.title != null && !this.title.isEmpty()) {
			System.out.print(" " + this.title + " ");
			int remainingWidth = this.dimensions.getWidth() - this.title.length() - 4;
			System.out.print(String.valueOf(HORIZONTAL).repeat(Math.max(0, remainingWidth)));
		} else {
			System.out.print(String.valueOf(HORIZONTAL).repeat(this.dimensions.getWidth() - 2));
		}
		System.out.print(TOP_RIGHT);
		int row = this.position.getRow();
		int column = this.position.getColumn();
		int height = this.dimensions.getHeight();
		int width = this.dimensions.getWidth();
		for (int i = 1; i < this.dimensions.getHeight(); i++) {
			moveCursor(row + i, column);
			System.out.print(VERTICAL);
			moveCursor(row + i, column + width - 1);
			System.out.print(VERTICAL);
		}

		moveCursor(row + height - 1, column);
		System.out.print(BOTTOM_LEFT);
		System.out.print(String.valueOf(HORIZONTAL).repeat(width - 2));
		System.out.print(BOTTOM_RIGHT);
		System.out.flush();
	}

	/**
	 * To be defined inside classes that extend this.
	 */
	public abstract void drawContent();

	/**
	 * Draw the boundary of the window and then draw the content specific to the
	 * type of window.
	 */
	public void draw() {
		drawWindow();
		drawContent();
	}

	/**
	 * move the cursor to an absolute position on the buffer.
	 * 
	 * @param position position wraps row/column
	 */
	protected void moveCursor(Position position) {
		moveCursor(position.getRow(), position.getColumn());
	}

	/**
	 * move the cursor to an absolute position on the buffer.
	 * 
	 * @param row    the position of the cursor on the vertical axis.
	 * @param column the position of the cursor on the horizontal axis.
	 */
	protected void moveCursor(int row, int column) {
		System.out.print(String.format(MOVE_CURSOR, row, column));
	}

	/**
	 * Move cursor relative to the initial position of the window.
	 *
	 * @param row
	 * @param column
	 */
	protected void moveCursorRelative(int row, int column) {
		moveCursor(this.position.getRow() + row, this.position.getColumn() + column);
	}

	/**
	 * Draw a line at a position relative to the initial position of the window.
	 * 
	 * @param row    the vertical distance from the top left corner of the window.
	 * @param column the horizontal distance from the top left corner of the window.
	 * @param text   the string you wish to display
	 */
	protected void writeAt(int row, int column, String text) {
		moveCursorRelative(row, column);
		System.out.print(text);
	}

	/**
	 * Centers text to the center of the window.
	 * 
	 * @param text the text to center.
	 */
	protected String centerText(String text) {
		int padding = (this.dimensions.getWidth() - 2 - text.length()) / 2;
		return " ".repeat(Math.max(0, padding)) + text;
	}

	public boolean isVisible() {
		return this.visible;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
	}

	/**
	 * @return the title of the window set during instantiation.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * class to wrap x,y positions (i.e. column,row)
	 */
	private class Position {

		private int row;
		private int column;

		Position(int row, int column) {
			this.row = row;
			this.column = column;
		}

		public int getRow() {
			return this.row;
		}

		public int getColumn() {
			return this.column;
		}
	}

	private class Dimensions {
		private int height;
		private int width;

		Dimensions(int height, int width) {
			this.height = height;
			this.width = width;
		}

		public int getHeight() {
			return height;
		}

		public int getWidth() {
			return width;
		}
	}
}
