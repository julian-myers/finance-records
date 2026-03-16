package Finance.state;

import Finance.model.FinanceField;
import Finance.util.InvalidFieldSelectionException;
import Finance.view.SortWindow;
import Finance.view.UIConstants;

/** Determines that state of the Sorting option. */
public class SortState extends StateMachine implements UIConstants {

	/** Possible events of the SortState */
	public enum Event implements SubEvent {
		GET_FIELD,
		SORT,
		COMPLETED,
		CANCEL,
	}

	/** All possible substates of SortState */
	private enum State implements SubState {
		OPTION_SELECTION,
		SORTING,
		COMPLETED,
		INVALID,
	}

	private int fieldSelection;
	private State currentState;

	/**
	 * @param context
	 */
	public SortState(Context context) {
		super(context);
	}

	/** Set parameters as the program enters state */
	@Override
	public void onEnter() {
		this.currentState = State.OPTION_SELECTION;
		displaySortMenu();
	}

	/**
	 * Map current sub state to appropriate next event.
	 * 
	 * @return member of inner enum {@link Event}
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case OPTION_SELECTION -> Event.GET_FIELD;
			case SORTING -> Event.SORT;
			case COMPLETED -> Event.COMPLETED;
			case INVALID -> Event.CANCEL;
		};
	}

	/**
	 * Map event to actions and set the next sub state.
	 *
	 * @param event
	 * @return some instance that inherits of {@link StateMachine}
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case GET_FIELD -> {
				handleFieldSelection();
				yield this;
			}
			case SORT -> {
				context.getProcessor().sortByField(this.fieldSelection);
				this.currentState = State.COMPLETED;
				yield this;
			}
			case COMPLETED -> {
				System.out.println(
						"Records sorted by " + FinanceField.fromIndex(this.fieldSelection).toString());
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				System.out.println("No valid selection entered. Returning to menu...");
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
		};
	}

	/**
	 * Clean up process upon exiting the state.
	 */
	@Override
	public void onExit() {
		// not in use.
	}

	private void handleFieldSelection() {
		try {
			this.fieldSelection = getFieldIntChoice();
			context.getUI().clearScreen();
			System.out.println(
					"Sorting by " + FinanceField.fromIndex(this.fieldSelection).toString());
			context.getUI().pause();
			this.currentState = State.SORTING;
		} catch (InvalidFieldSelectionException e) {
			System.out.println(e.getMessage());
			System.out.println("Option must be a number between 0 and 22.");
			this.currentState = State.INVALID;
		}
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
			if (choiceInt >= 23 || choiceInt < 0)
				throw new InvalidFieldSelectionException(choiceInt);
			return choiceInt;
		} catch (NumberFormatException e) {
			throw new InvalidFieldSelectionException(choice);
		}
	}

	/** show the options for which fields you can sort by */
	public void displaySortMenu() {
		context.getUI().clearScreen();
		SortWindow sortWindow = new SortWindow("Select which column to sort by");
		sortWindow.draw();
	}
}
