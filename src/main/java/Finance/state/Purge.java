package Finance.state;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import Finance.model.structure.MUArray;
import Finance.util.NoStagedRecordsException;
import Finance.view.PurgeWindow;

public class Purge extends StateMachine {

	/**
	 * All possible states of the purge state.
	 */
	public enum State implements
			SubState {
		GET_PURGE_LIST, PURGING, COMPLETE, INVALID,
	}

	/**
	 * Set of possible events within the Purge state.
	 */
	public enum Event implements SubEvent {
		PURGE_LIST_INPUTTED,
		PURGE_LIST_LOADED,
		COMPLETE,
		CANCEL
	}

	private State currentState;
	private String purgeListFile;

	/**
	 * Constructor
	 *
	 * @param context the wrapper class the bundles an instance {@link FinanceUI}
	 *                and {@link
	 *                DataProcessor} to give each state access to each.
	 */
	public Purge(Context context) {
		super(context);
	}

	/**
	 * Show window and set current sub state upon entering the current state.
	 */
	@Override
	public void onEnter() {
		context.getUI().clearScreen();
		this.currentState = State.GET_PURGE_LIST;
		showWindow();
	}

	/**
	 * Map current sub state to appropriate next event.
	 * 
	 * @return member of inner enum {@link Event}
	 */
	@Override
	public Event getNextEvent() {
		return switch (currentState) {
			case GET_PURGE_LIST -> Event.PURGE_LIST_INPUTTED;
			case PURGING -> Event.PURGE_LIST_LOADED;
			case COMPLETE -> Event.COMPLETE;
			case INVALID -> Event.CANCEL;
		};
	}

	/**
	 * Map event to procedure to determine the next substate/state
	 * 
	 * @param event
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case PURGE_LIST_INPUTTED -> {
				handlePurgeListInput();
				yield this;
			}
			case PURGE_LIST_LOADED -> {
				handlePurgeListLoaded();
				yield this;
			}
			case COMPLETE -> {
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				context.getUI().pause();
				System.out.println("Error purging records. Returning to menu...");
				yield new DataManipulationState(context);
			}
		};
	}

	/**
	 * Clean up process upon exiting the state.
	 */
	@Override
	public void onExit() {
		// not in use since we don't require persistance.
	}

	private void handlePurgeListInput() {
		try {
			getListOfRecordsToPurge();
			context.getProcessor().setFileToLoad(this.purgeListFile);
			context.getProcessor().stageRecords();
			this.currentState = State.PURGING;
		} catch (IllegalArgumentException e) {
			context.getUI().clearScreen();
			System.out.println("File cannot be null");
			context.getUI().pause();
			this.currentState = State.INVALID;
		} catch (FileNotFoundException e) {
			context.getUI().clearScreen();
			System.out.println("could not find file: " + e.getMessage());
			context.getUI().pause();
			this.currentState = State.INVALID;
		} catch (IOException e) {
			context.getUI().clearScreen();
			System.out.println("error loading file: " + this.purgeListFile + e.getMessage());
			context.getUI().pause();
			this.currentState = State.INVALID;
		}
	}

	private void handlePurgeListLoaded() {
		context.getUI().clearScreen();
		MUArray<String> frames = new MUArray<>(".", "..", "...");
		context.getUI().showLoadingAnimation("Purging ", frames, () -> {
			try {
				context.getProcessor().purgeStagedRecords();
				this.currentState = State.COMPLETE;
			} catch (NoStagedRecordsException e) {
				this.currentState = State.INVALID;
			}
		});
		context.getUI().pause();
	}

	/**
	 * @throws IllegalArgumentException if user input is empty.
	 * @throws FileNotFoundException    if file cannot be found or read.
	 */
	private void getListOfRecordsToPurge() throws IllegalArgumentException, FileNotFoundException {
		String fileName = context.getUI().getScanner().nextLine();
		File file = new File(fileName);
		if (fileName.isEmpty() || fileName.isBlank() || fileName == null) {
			throw new IllegalArgumentException();
		}
		if (!file.canRead() || !file.isFile()) {
			throw new FileNotFoundException();
		}
		this.purgeListFile = fileName;
	}

	/**
	 * Show purge window.
	 */
	private void showWindow() {
		PurgeWindow window = new PurgeWindow("Enter file containing records to purge");
		window.draw();
	}
}
