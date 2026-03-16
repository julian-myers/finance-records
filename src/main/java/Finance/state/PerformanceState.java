package Finance.state;

import Finance.model.FinanceRecord;
import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;
import Finance.util.InvalidPerformanceSelection;
import Finance.view.PerformanceWindow;
import Finance.view.Window;

/** Performance State */
public class PerformanceState extends StateMachine implements FinanceConstants {

	/** Possible events during performance state. */
	public enum Event implements SubEvent {
		GET_OPTION_SELECTION,
		OVERALL_SELECTED,
		BY_YEAR_SELECTED,
		DISPLAYED_RESULTS,
		COMPLETE,
		CANCEL,
	}

	/** Possible substates of the PerformanceState */
	private enum State implements SubState {
		OPTION_SELECTION,
		PERFORMANCE_SEARCH_OVERALL,
		PERFORMANCE_SEARCH_BY_YEAR,
		DISPLAYED_RESULTS,
		COMPLETE,
		INVALID,
	}

	private State currentState;
	private String choice;
	private MUArray<FinanceRecord> topPerformers;

	/**
	 * Constructor:
	 *
	 * @param context the class that wraps FinanceUI & DataProcessor into one for
	 *                persistance.
	 */
	public PerformanceState(Context context) {
		super(context);
	}

	/**
	 * Set the current state for which the machine is in upon initialization and
	 * display the menu for
	 * this machine.
	 */
	@Override
	public void onEnter() {
		this.currentState = State.OPTION_SELECTION;
		showWindow();
	}

	/**
	 * Map the current state to the appropraite next event in order to determine the
	 * control flow of
	 * the machine
	 *
	 * @return a switch statement using Java's pattern matching.
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case OPTION_SELECTION -> Event.GET_OPTION_SELECTION;
			case PERFORMANCE_SEARCH_OVERALL -> Event.OVERALL_SELECTED;
			case PERFORMANCE_SEARCH_BY_YEAR -> Event.BY_YEAR_SELECTED;
			case DISPLAYED_RESULTS -> Event.DISPLAYED_RESULTS;
			case COMPLETE -> Event.COMPLETE;
			case INVALID -> Event.CANCEL;
		};
	}

	/**
	 * Determine the process to execute given an event and set the appropriate next
	 * state.
	 *
	 * @param event member of the state machine's event enum
	 * @return a switch statement using Java's pattern matching where the cases are
	 *         mapped to a lambda
	 *         function.
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case GET_OPTION_SELECTION -> {
				handleOptionSelected();
				yield this;
			}
			case OVERALL_SELECTED -> {
				handleOverallSelection();
				yield this;
			}
			case BY_YEAR_SELECTED -> {
				handleByYearSelection();
				yield this;
			}
			case DISPLAYED_RESULTS -> {
				this.currentState = State.COMPLETE;
				yield this;
			}
			case COMPLETE -> {
				System.out.println("Returning to menu ...");
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				System.out.println("Invalid option. Returning to menu ...");
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
		};
	}

	/** Set conditions as we exit the state machine. */
	@Override
	public void onExit() {
		// this is currently not being used since we create a new
		// instance of the PerformanceState machine each time we enter it
		// from the menu. But if we wanted to just have one persistant isntance, if
		// for some reason it might be better, we null the fields to avoid potential
		// bugs from the fields already being populated.
		this.topPerformers = null;
		this.currentState = null;
		this.choice = null;
	}

	/** Determine if input is valid and whether it is by year or overall. */
	private void handleOptionSelected() {
		try {
			this.choice = getPerformanceSelection();
			context.getUI().pause();
			this.currentState = (choice.toLowerCase().equals("overall"))
					? State.PERFORMANCE_SEARCH_OVERALL
					: State.PERFORMANCE_SEARCH_BY_YEAR;
		} catch (InvalidPerformanceSelection e) {
			System.out.println(e.getMessage());
			context.getUI().pause();
			this.choice = null;
			this.currentState = State.INVALID;
		}
	}

	/** If overall is inputted, get and display results to screen. */
	private void handleOverallSelection() {
		this.topPerformers = context.getProcessor().getTopPerformers();
		context.getUI().clearScreen();
		displayTopPerformersWindow();
		context.getUI().pause();
		this.currentState = State.DISPLAYED_RESULTS;
	}

	/** If by year is inputted, get and display results to screen. */
	private void handleByYearSelection() {
		try {
			this.topPerformers = context.getProcessor().getTopPerformers(Integer.parseInt(this.choice));
			context.getUI().clearScreen();
			displayTopPerformersWindow(Integer.parseInt(this.choice));
			context.getUI().pause();
			this.currentState = State.DISPLAYED_RESULTS;
		} catch (NumberFormatException e) {
			System.out.println("Invalid year selected. " + e.getMessage());
			this.currentState = State.INVALID;
		}
	}

	/**
	 * Recieves user input via scanner and checks if valid input. If valid just
	 * return the input.
	 *
	 * @return String input either "overall" or a valid String of contain a year.
	 * @throws InvalidPerformanceSelection if input is not an integer and not equal
	 *                                     to "overall" or if
	 *                                     input is integer and not between 2018 &
	 *                                     2026 exclusive.
	 */
	private String getPerformanceSelection() throws InvalidPerformanceSelection {
		String input = context.getUI().getScanner().nextLine().toLowerCase();
		if (!(input.equals("overall") || isInt(input))) {
			throw new InvalidPerformanceSelection(input);
		}
		if (isInt(input)
				&& (Integer.parseInt(input) < MIN_RECORD_YEAR || Integer.parseInt(input) > YEAR_2025)) {
			throw new InvalidPerformanceSelection(input);
		}
		return input;
	}

	/**
	 * Use regex to determine if string is an integer.
	 *
	 * @param string the string to check if is an integer.
	 * @return true if is a pure integer (e.g. "20" or "2192043") but false if
	 *         otherwise (e.g. 20.1,
	 *         20one, etc. )
	 */
	private boolean isInt(String string) {
		return string.matches("-?\\d+");
	}

	/**
	 * Show the top performers by year
	 *
	 * @param year
	 */
	public void displayTopPerformers(int year) {
		System.out.println("Top Performers in " + year);
		topPerformersView();
	}

	private void displayTopPerformersWindow(int year) {
		Window window = new Window("Top Performers for " + year) {
			@Override
			public void drawContent() {
				int row = 2;
				int column = 2;
				writeAt(row, column, topPerformersView());
			}
		};
		window.draw();
	}

	private void displayTopPerformersWindow() {
		Window window = new Window("Top Performers Overall") {
			@Override
			public void drawContent() {
				int row = 2;
				int column = 2;
				writeAt(row, column, topPerformersView());
			}
		};
		window.draw();
	}

	/** Show the overall top performers. */
	public void displayTopPerformers() {
		System.out.println(" Top Performers Overall");
		topPerformersView();
	}

	/** Nicely formatted table of the top performers. */
	private String topPerformersView() {
		StringBuilder builder = new StringBuilder();
		int counter = 0;
		for (FinanceRecord record : this.topPerformers) {
			counter++;
			double netWorth = record.getCurrentSavings() - record.getCurrentDebt();
			String formattedNetWorth = String.format("%.2f", netWorth);
			builder.append("\n   " + counter + ".   | " + record.getUserID() + " | $" + formattedNetWorth);
		}
		String data = builder.toString();
		return new StringBuilder()
				.append(" Rank | User   | NetWorth")
				.append("\n   ----------------------------")
				.append(data)
				.toString();
	}

	/** Show the window/prompt. */
	public void showWindow() {
		context.getUI().clearScreen();
		PerformanceWindow window = new PerformanceWindow();
		window.draw();
	}
}
