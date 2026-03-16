package Finance.state;

import Finance.util.NoStagedRecordsException;
import Finance.view.MergeWindow;
import java.io.IOException;

public class Merge extends StateMachine {

	/** All possible event of the merge state. */
	public enum Event implements SubEvent {
		LOAD_RECORDS_FILE,
		MERGE_RECORDS,
		MERGE_COMPLETE,
		CANCEL,
	}

	/** All possible substates of the Merge state. */
	private enum State implements SubState {
		LOAD_RECORDS,
		MERGING,
		FINISHED_MERGING,
		INVALID,
	}

	private State currentState;
	private String fileName;

	/**
	 * Constructor
	 *
	 * @param context the wrapper class the bundles an instance {@link FinanceUI}
	 *                and {@link
	 *                DataProcessor} to give each state access to each.
	 */
	public Merge(Context context) {
		super(context);
	}

	/**
	 * Sets the state and shows the appropriate window upon initialization of the
	 * state.
	 */
	@Override
	public void onEnter() {
		context.getUI().clearScreen();
		showWindow();
		this.currentState = State.LOAD_RECORDS;
	}

	/**
	 * Map current state to the appropriate next event.
	 *
	 * @return a member of the inner enum {@link Event}
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case LOAD_RECORDS -> Event.LOAD_RECORDS_FILE;
			case MERGING -> Event.MERGE_RECORDS;
			case FINISHED_MERGING -> Event.MERGE_COMPLETE;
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
			case LOAD_RECORDS_FILE -> {
				handleRecordLoading();
				yield this;
			}
			case MERGE_RECORDS -> {
				mergeRecords();
				yield this;
			}
			case MERGE_COMPLETE -> {
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				yield new DataManipulationState(context);
			}
		};
	}

	/** Clean up process upon exitting the state. */
	@Override
	public void onExit() {
		// not needed since we don't require any persistance yet.
	}

	private void handleRecordLoading() {
		try {
			getNewRecordsFile();
			context.getProcessor().setFileToLoad(this.fileName);
			context.getProcessor().stageRecords();
			int numRecords = context.getProcessor().getStagedRecords().size();
			context.getUI().clearScreen();
			System.out.println("Successfully loaded " + numRecords + " from " + this.fileName);
			context.getUI().pause();
			this.currentState = State.MERGING;
		} catch (IllegalArgumentException e) {
			System.out.println("File name cannot be blank." + e.getMessage());
			context.getUI().pause();
			this.currentState = State.INVALID;
		} catch (IOException e) {
			System.out.println("Failed to load records from file " + this.fileName);
			context.getUI().pause();
			this.currentState = State.INVALID;
		}
	}

	private void mergeRecords() {
		if (context.getProcessor().getStagedRecords().isEmpty()) {
			System.out.println("No records loaded...");
			this.currentState = State.INVALID;
		}
		try {
			context.getProcessor().mergeStagedRecords();
			context.getUI().clearScreen();
			System.out.println("Merged records Successfully");
			context.getUI().pause();
			this.currentState = State.FINISHED_MERGING;
		} catch (NoStagedRecordsException e) {
			System.out.println("Error merging records." + e.getMessage());
			this.currentState = State.INVALID;
		}
	}

	/**
	 * take and store name of file containing the csv of records that the user
	 * wishes to add.
	 *
	 * @throws IllegalArgumentException if input is blank.
	 */
	private void getNewRecordsFile() {
		String fileName = context.getUI().getScanner().nextLine().trim();
		if (fileName.isEmpty() || fileName == null || fileName.isBlank()) {
			throw new IllegalArgumentException();
		}
		this.fileName = fileName;
	}

	/** Display the appropriate dialog to user */
	private void showWindow() {
		MergeWindow window = new MergeWindow("Enter name of file with new records");
		window.draw();
	}
}
