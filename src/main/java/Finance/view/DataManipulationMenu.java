package Finance.view;

import Finance.model.structure.MUArray;

public class DataManipulationMenu extends Window {

	private MUArray<String> options;

	public DataManipulationMenu() {
		super("Data Manipulation");
		this.options = new MUArray<>(
				"(o)utput",
				"(s)ort",
				"(f)ind",
				"(p)erformance",
				"(m)erge",
				"p(u)rge",
				"(r)ecords",
				"pr(e)",
				"(i)n",
				"pos(t)",
				"(h)ash table",
				"(q)uit");
	}

	@Override
	public void drawContent() {
		int startRow = 1;
		int column = 3;
		for (int i = 0; i < options.size(); i++) {
			writeAt(startRow + i, column, options.get(i));
		}

		String prompt = "Enter Choice: ";
		writeAt(startRow + options.size() + 1, column, prompt);
		moveCursorRelative(startRow + options.size() + 1, prompt.length() + column + 1);
	}
}
