package Finance.state;

import Finance.util.FinanceConstants;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public abstract class OutputStateBase extends StateMachine implements FinanceConstants {

	/** set of possible events inside of the state. */
	public enum Event implements SubEvent {
		DISPLAY_OPTION_SELECTED,
		OUTPUT_TO_SCREEN,
		OUTPUT_TO_FILE,
		COMPLETED,
		CANCEL,
	}

	/** The sub states of the output state. */
	public enum State implements SubState {
		OPTION_SELECTION,
		WRITING_TO_SCREEN,
		WRITING_TO_FILE,
		COMPLETE,
	}

	protected State currentState;
	protected String optionSelection;

	/**
	 * Constructor
	 *
	 * @param context instance of the wrapper class {@link Context} to give state
	 *                access to ui and
	 *                processor.
	 */
	public OutputStateBase(Context context) {
		super(context);
	}

	/** Begin with the OPTION_SELECTION sub state. */
	@Override
	public void onEnter() {
		this.currentState = State.OPTION_SELECTION;
		this.optionSelection = getUserOption();
	}

	/** The current state determines which event to go to. */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case OPTION_SELECTION -> Event.DISPLAY_OPTION_SELECTED;
			case WRITING_TO_SCREEN -> Event.OUTPUT_TO_SCREEN;
			case WRITING_TO_FILE -> Event.OUTPUT_TO_FILE;
			case COMPLETE -> Event.COMPLETED;
			default -> Event.CANCEL;
		};
	}

	/** Handle events based on current state. */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case DISPLAY_OPTION_SELECTED -> {
				this.currentState = (this.optionSelection.isEmpty())
						? State.WRITING_TO_SCREEN
						: State.WRITING_TO_FILE;
				yield this;
			}
			case OUTPUT_TO_SCREEN -> {
				toScreen();
				this.currentState = State.COMPLETE;
				yield this;
			}
			case OUTPUT_TO_FILE -> {
				try {
					toFile(this.optionSelection);
					this.currentState = State.COMPLETE;
				} catch (IOException e) {
					System.out.println("Failed to save to " + this.optionSelection + " => " + e.getMessage());
					System.out.println("Please try again.");
					this.currentState = State.OPTION_SELECTION;
				}
				yield this;
			}
			case COMPLETED -> {
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				yield new DataManipulationState(context);
			}
		};
	}

	/** Not in use */
	@Override
	public void onExit() {
	}

	/**
	 * Get the data structure to print to screen or file. One of
	 * OrderedMULinkedList, MUArray,
	 * MUHashTable. Overridden in the corresponding sub class.
	 * 
	 * @return toString() method of the data structure.
	 */
	protected abstract String getOutputData();

	/**
	 * Write records to a file.
	 *
	 * @throws IOException if file is not readable/ doesn't exist.
	 */
	protected void toFile(String input) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(input))) {
			writer.write(getOutputData());
			writer.write(context.getProcessor().getCountSummary());
			System.out.println("Data saved to " + input);
			context.getUI().pause();
		}
	}

	/** Write the records to the screen instead of a file. */
	protected void toScreen() {
		System.out.println(RECORDS_CSV_HEADER);
		System.out.println(getOutputData());
		System.out.println(context.getProcessor().getCountSummary());
		context.getUI().pause();
	}

	/**
	 * @return string
	 */
	protected String getUserOption() {
		context.getUI().clearScreen();
		System.out.println(
				"Please enter the name of the file you wish to write out to (if none, the data will print"
						+ " to console): ");
		return context.getUI().getScanner().nextLine().trim();
	}
}
