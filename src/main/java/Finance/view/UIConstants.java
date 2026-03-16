package Finance.view;

import Finance.model.structure.MUArray;

/**
 * Constants for the ui
 */
public interface UIConstants {
	static String CLEAR_SCREEN = "\033[H\033[2J";
	static String HIDE_CURSOR = "\033[?25l";
	static String SHOW_CURSOR = "\033[?25h";
	static String SAVE_CURSOR = "\033[s";
	static String HOME = "\033[H";
	static char TOP_LEFT = '┏';
	static char TOP_RIGHT = '┓';
	static char BOTTOM_LEFT = '┗';
	static char BOTTOM_RIGHT = '┛';
	static char VERTICAL = '┃';
	static char HORIZONTAL = '━';

	static String WELCOME_BANNER = """
			╔════════════════════════════════════════╗
			║               WELCOME TO               ║
			║              FINANCE v1.0              ║
			╚════════════════════════════════════════╝
				""";
	static String DATA_MANIPULATION_MENU = """
			╔════════════════════════════════════════╗
			║           Data Manipulation            ║
			║Select Option:                          ║
			║(o)utput                                ║
			║(s)ort                                  ║
			║(f)ind                                  ║
			║(p)erformance                           ║
			║(q)uit                                  ║
			╚════════════════════════════════════════╝
				""";
	static String GOOD_BYE_MESSAGE = """
			Goodbye! Thanks for using Finance
				""";
	static String COLUMN_OPTIONS = """
			╔════════════════════════════════════════╗
			║    Sorter: Choose which column to      ║
			║               sort by.                 ║
			║----------------------------------------║
			║Select Option:                          ║
			║0. UserID                               ║
			║1. Age                                  ║
			║2. Gender                               ║
			║3. Education Level                      ║
			║4. Employment Status                    ║
			║5. Job Title                            ║
			║6. Monthly Income                       ║
			║7. Monthly Expenses                     ║
			║8. Savings                              ║
			║9. Has Loan                             ║
			║10. Loan Type                           ║
			║11. Loan Amount                         ║
			║12. Loan Term (months)                  ║
			║13. Monthy EMI                          ║
			║14. Loan Interest Rate                  ║
			║15. Debt to Income Ratio                ║
			║16. Credit Score                        ║
			║17. Savings to Income Ratio             ║
			║18. Region                              ║
			║19. Record Date                         ║
			║20. Current Debt                        ║
			║21. Current Savings                     ║
			║22. Issue Flags                         ║
			╚════════════════════════════════════════╝
				""";

	static String COLUMN_OPTIONS_FIND = """
			╔════════════════════════════════════════╗
			║    Finder: Choose which column to      ║
			║               search in.               ║
			║----------------------------------------║
			║Select Option:                          ║
			║0. UserID                               ║
			║1. Age                                  ║
			║2. Gender                               ║
			║3. Education Level                      ║
			║4. Employment Status                    ║
			║5. Job Title                            ║
			║6. Monthly Income                       ║
			║7. Monthly Expenses                     ║
			║8. Savings                              ║
			║9. Has Loan                             ║
			║10. Loan Type                           ║
			║11. Loan Amount                         ║
			║12. Loan Term (months)                  ║
			║13. Monthy EMI                          ║
			║14. Loan Interest Rate                  ║
			║15. Debt to Income Ratio                ║
			║16. Credit Score                        ║
			║17. Savings to Income Ratio             ║
			║18. Region                              ║
			║19. Record Date                         ║
			║20. Current Debt                        ║
			║21. Current Savings                     ║
			║22. Issue Flags                         ║
			╚════════════════════════════════════════╝
				""";
	static String PERFORMANCE_BANNER = """
			╔════════════════════════════════════════╗
			║          Performance Analysis          ║
			╚════════════════════════════════════════╝
				""";
	// animations
	static MUArray<String> BRAILLE_ANIMATION_FRAMES = new MUArray<>("⠋", "⠙", "⠸", "⢰", "⣠", "⣄", "⡆", "⠇");
	static MUArray<String> SPINNER_ANIMATION_FRAMES = new MUArray<>("/", "-", "\\", "|");
}
