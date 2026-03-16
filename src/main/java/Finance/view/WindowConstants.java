package Finance.view;

public interface WindowConstants {
	static String CLEAR_SCREEN = "\033[H\033[2J";
	static String HIDE_CURSOR = "\033[?25l";
	static String SHOW_CURSOR = "\033[?25h";
	static String SAVE_CURSOR = "\033[s";
	static String HOME = "\033[H";
	static String MOVE_CURSOR = "\033[%d;%dH";
	static char TOP_LEFT = '┏';
	static char TOP_RIGHT = '┓';
	static char BOTTOM_LEFT = '┗';
	static char BOTTOM_RIGHT = '┛';
	static char VERTICAL = '┃';
	static char HORIZONTAL = '━';
	static int DEFAULT_HEIGHT = 40;
	static int DEFAULT_WIDTH = 80;
	static int DEFAULT_X = 1;
	static int DEFAULT_Y = 2;
}
