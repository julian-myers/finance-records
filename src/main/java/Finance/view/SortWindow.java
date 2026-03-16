package Finance.view;

import Finance.model.structure.MUArray;

public class SortWindow extends Window {

	private static final MUArray<String> OPTIONS = new MUArray<>(
			"0. UserID",
			"1. Age",
			"2. Gender",
			"3. Education Level",
			"4. Employment Status",
			"5. Job Title",
			"6. Monthly Income",
			"7. Monthly Expenses",
			"8. Savings",
			"9. Has Loan",
			"10. Loan Type",
			"11. Loan Amount",
			"12. Loan Term (months)",
			"13. Monthy EMI",
			"14. Loan Interest Rate",
			"15. Debt to Income Ratio",
			"16. Credit Score",
			"17. Savings to Income Ratio",
			"18. Region",
			"19. Record Date",
			"20. Current Debt",
			"21. Current Savings",
			"22. Issue Flags");

	private String prompt;

	public SortWindow(String prompt) {
		super("Find");
		this.prompt = prompt;
	}

	@Override
	public void drawContent() {
		int row = 2;
		int column = 2;
		for (int i = 0; i < OPTIONS.size(); i++) {
			writeAt(row + i, column, OPTIONS.get(i));
		}
		writeAt(row + OPTIONS.size() + 2, column, this.prompt);
		moveCursorRelative(row + OPTIONS.size() + 3, column);
	}
}
