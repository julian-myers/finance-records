package Finance.state;

import Finance.model.FinanceField;
import Finance.model.FinanceRecord;
import Finance.model.structure.MUArray;
import Finance.util.CSV;
import Finance.util.FinanceConstants;
import Finance.util.InvalidFieldSelectionException;
import Finance.view.FindWindow;
import Finance.view.UIConstants;

/** State which the user searches for certain data within the records. */
public class FindState extends StateMachine implements UIConstants, FinanceConstants {

	/** Possible events that can occur while in the FindState */
	public enum Event implements SubEvent {
		GET_FIELD,
		GET_SEARCH_VALUE,
		EXECUTE_SEARCH,
		DISPLAY_RESULTS,
		COMPLETE,
		CANCEL
	}

	/** Possible substates of the FindState. */
	private enum State {
		GET_FIELD_CHOICE,
		GET_SEARCH_VALUE,
		EXECUTE,
		DISPLAY,
		DONE,
		INVALID,
	}

	private State currentState;
	private FinanceField searchField;
	private Object searchTarget;
	private MUArray<FinanceRecord> results;

	/**
	 * Constructor
	 *
	 * @param context the wrapper class the bundles an instance {@link FinanceUI}
	 *                and {@link
	 *                DataProcessor} to give each state access to each.
	 */
	public FindState(Context context) {
		super(context);
		this.currentState = State.GET_FIELD_CHOICE;
	}

	/** Inititalizes the Find state machine when entered. */
	@Override
	public void onEnter() {
		showFindMenu("Enter choice: ");
	}

	/**
	 * Determine the appropriate next event based on current sub state.
	 *
	 * @return {@link Event} the next event to be processed.
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case GET_FIELD_CHOICE -> Event.GET_FIELD;
			case GET_SEARCH_VALUE -> Event.GET_SEARCH_VALUE;
			case EXECUTE -> Event.EXECUTE_SEARCH;
			case DISPLAY -> Event.DISPLAY_RESULTS;
			case DONE -> Event.COMPLETE;
			case INVALID -> Event.CANCEL;
		};
	}

	/**
	 * Execute appropriate actions and determine the next state given an event.
	 *
	 * @param event ({@link Object}) that gets casted to {@link Event}.
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case GET_FIELD -> {
				handleFieldInput();
				yield this;
			}
			case GET_SEARCH_VALUE -> {
				handleSearchValueInput();
				yield this;
			}
			case EXECUTE_SEARCH -> {
				this.results = context.getProcessor().smartSearch(this.searchField.toIndex(), this.searchTarget);
				this.currentState = State.DISPLAY;
				yield this;
			}
			case DISPLAY_RESULTS -> {
				displayResults();
				yield this;
			}
			case COMPLETE -> {
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				System.out.println("No valid choice detected. Returning to menu...");
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
		};
	}

	/** Clean up the state as we exit. */
	@Override
	public void onExit() {
		// not needed since we create new instances.
	}

	/**
	 * Handles user's search field choice and determines validity and decides which
	 * state to set.
	 */
	private void handleFieldInput() {
		try {
			int choice = getFieldIntChoice();
			this.searchField = FinanceField.fromIndex(choice);
			this.currentState = State.GET_SEARCH_VALUE;
		} catch (InvalidFieldSelectionException e) {
			context.getUI().clearScreen();
			System.out.println(e.getMessage());
			System.out.println("Choice must be between 0 and 22");
			this.currentState = State.INVALID;
		}
	}

	/** Parse the search value entered by user */
	private void handleSearchValueInput() {
		showFindMenu("Enter search: ");
		String searchString = context.getUI().getStringInput();
		this.searchTarget = CSV.parseValueForField(this.searchField.toIndex(), searchString);
		this.currentState = State.EXECUTE;
	}

	/** Show the search results to the user, whether empty or successful. */
	private void displayResults() {
		context.getUI().clearScreen();
		if (this.results.isEmpty()) {
			showNoMatchMessage(this.searchField.ordinal(), this.searchTarget.toString());
			context.getUI().pause();
			this.currentState = State.DONE;
			return;
		}
		for (FinanceRecord record : this.results) {
			System.out.println(record);
		}
		String message = (context.getProcessor().wasPartialSearch())
				? "\nFound " + results.size() + " partial match(es) for " + "\"" + this.searchTarget + "\""
				: "\nFound " + results.size() + " record(s) for " + this.searchTarget;
		System.out.println(message);
		context.getUI().pause();
		this.currentState = State.DONE;
	}

	/**
	 * Use to get the field
	 *
	 * @throws InvalidFieldSelectionException if either not an Integer input or, if
	 *                                        it is an Integer,
	 *                                        but not in [0-22].
	 */
	private int getFieldIntChoice() throws InvalidFieldSelectionException {
		String choice = context.getUI().getScanner().nextLine();
		try {
			int choiceInt = Integer.parseInt(choice);
			if (choiceInt > MAX_FIELD_INDEX || choiceInt < MIN_FIELD_INDEX)
				throw new InvalidFieldSelectionException(choiceInt);
			return choiceInt;
		} catch (NumberFormatException e) {
			throw new InvalidFieldSelectionException(choice);
		}
	}

	/** Display the find menu options and prompt */
	private void showFindMenu(String prompt) {
		context.getUI().clearScreen();
		FindWindow findWindow = new FindWindow(prompt);
		findWindow.draw();
	}

	/** Show the message when no matches found */
	public void showNoMatchMessage(int field, String value) {
		System.out.println(
				"No mathces found for" + FinanceField.fromIndex(field).toString() + " = " + value);
	}
}
