package Finance.state;

import Finance.service.DataProcessor;
import Finance.util.FinanceConstants;
import Finance.util.NoStagedRecordsException;
import Finance.view.FinanceUI;
import Finance.view.InputDataWindow;
import Finance.view.UIConstants;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/** Initial state upon initialization of the program. */
public class InputDataState extends StateMachine implements UIConstants, FinanceConstants {

	/** All possible events of the InputDataState. */
	public enum Event implements SubEvent {
		START,
		LOAD_INFLATION_DATA,
		LOAD_RECORDS,
		MERGE_RECORDS,
		PROCESSING_COMPLETE,
		DONE_LOADING,
		CANCEL
	}

	/** Sub states of the InputDataState */
	public enum State implements SubState {
		LOAD_INFLATION,
		LOAD_RECORDS,
		MERGE_RECORDS,
		COMPLETE,
		INVALID,
	}

	private static final int MAX_RETRIES = 3;
	private State currentState;
	private int retries;
	private boolean hasLoadedARecord;

	/**
	 * Constructor
	 *
	 * @param context the wrapper class the bundles an instance {@link FinanceUI}
	 *                and {@link
	 *                DataProcessor} to give each state access to each.
	 */
	public InputDataState(Context context) {
		super(context);
		this.hasLoadedARecord = false;
	}

	/** controls the behavior while entering the state. */
	@Override
	public void onEnter() {
		showInputDialog("Enter path to inflation data file: ");
		this.currentState = State.LOAD_INFLATION;
		this.retries = 0;
	}

	/**
	 * Map current state to the appropriate next event.
	 *
	 * @return member of inner enum {@link Event}.
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (currentState) {
			case LOAD_INFLATION -> Event.LOAD_INFLATION_DATA;
			case LOAD_RECORDS -> Event.LOAD_RECORDS;
			case MERGE_RECORDS -> Event.MERGE_RECORDS;
			case COMPLETE -> Event.PROCESSING_COMPLETE;
			case INVALID -> Event.CANCEL;
		};
	}

	/**
	 * Map events to actions and set the next sub state.
	 *
	 * @param event object that gets casted to {@link Event}.
	 * @return an instance that inherits {@link StateMachine}. Either this
	 *         (InputDataState) or {@link
	 *         DataManipulationState}
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case START -> {
				yield this;
			}
			case LOAD_INFLATION_DATA -> {
				handleInflationDataInput();
				yield this;
			}
			case LOAD_RECORDS -> {
				handleRecordLoading();
				yield this;
			}
			case MERGE_RECORDS -> {
				handleRecordMerging();
				yield this;
			}
			case PROCESSING_COMPLETE -> {
				yield new DataManipulationState(context);
			}
			case CANCEL -> {
				context.getUI().showGoodByeMessage();
				yield null;
			}
			default -> this;
		};
	}

	/** Determines processes of exiting the state. */
	@Override
	public void onExit() {
	}

	/**
	 * Attempt to read inflation data file and check for validity.
	 */
	private void handleInflationDataInput() {
		String file = getInflationFile();
		boolean validInflationFile = peekInflationData(file);
		String message = (validInflationFile) ? "Using data from " + file : "File does contain valid data";
		this.currentState = (validInflationFile) ? State.LOAD_RECORDS : State.INVALID;
		context.getUI().clearScreen();
		System.out.println(message);
		context.getUI().pause();
		if (validInflationFile) {
			try {
				context.initializeProcessor(file);
			} catch (IOException e) {
				this.retries++;
				if (this.retries >= MAX_RETRIES) {
					context.getUI().clearScreen();
					context.getUI().displayError("Max retries reached. Exiting.");
					context.getUI().pause();
					this.currentState = State.INVALID;
				}
				context.getUI().clearScreen();
				context.getUI().displayError("Failed to load file: " + e.getMessage());
				context.getUI().pause();
				showInputDialog("Enter path to inflation data file: ");
			}
		} else {
			this.currentState = (this.retries >= MAX_RETRIES) ? State.INVALID : State.LOAD_INFLATION;
			this.retries++;
		}
	}

	private void handleRecordLoading() {
		showInputDialog("Enter path to finance records file: ");
		DataProcessor processor = context.getProcessor();
		String file = getInputFile();
		if (file == null || file.isBlank() || file.isEmpty()) {
			if (!hasLoadedARecord) {
				context.getUI().clearScreen();
				context.getUI().displayError("No valid records found....");
				context.getUI().pause();
				this.currentState = State.INVALID;
				return;
			}
			currentState = State.COMPLETE;
			return;
		}
		processor.setFileToLoad(file);
		context.getUI().clearScreen();
		context
				.getUI()
				.showLoadingAnimation(
						"Loading records ",
						BRAILLE_ANIMATION_FRAMES,
						() -> {
							try {
								processor.stageRecords();
							} catch (IOException e) {
								context.getUI().clearScreen();
								context.getUI().displayError("Failed to load file" + e.getMessage());
								context.getUI().pause();
							}
						});

		if (processor.getStagedRecords().isEmpty()) {
			context.getUI().clearScreen();
			context.getUI().displayError("No valid records found");
			context.getUI().pause();
			return;
		}
		currentState = State.MERGE_RECORDS;
		return;
	}

	private void handleRecordMerging() {
		if (context.getProcessor().getStagedRecords().isEmpty()) {
			context.getUI().clearScreen();
			System.out.println("No files loaded. Exiting...\n");
			currentState = State.INVALID;
			return;
		}
		context.getUI().clearScreen();
		context
				.getUI()
				.showLoadingAnimation(
						"Merging ",
						BRAILLE_ANIMATION_FRAMES,
						() -> {
							try {
								DataProcessor processor = context.getProcessor();
								// if this the first file, we can simply set the list instead of
								// running the merge algorithm.
								if (processor.getStoredRecords().getRecords().size() == 0) {
									processor.initializeRecords();
								} else {
									context.getProcessor().mergeStagedRecords();
									processor.getStoredRecords().precomputeTableSize();
								}
							} catch (NoStagedRecordsException e) {
								// this gets checked above so I believe that reaching this catch block is
								// impossible. We shall exit in this case because something has gone horribly
								// wrong, and I am unsure how else to handle this since we cannot yield from
								// the catch block. I have tried to put the try block outside of the
								// .showLoadingAnimation() method, but my jdtls LSP says that the exception is
								// unreachable.
								context.getUI().clearScreen();
								context.getUI().displayError("No Staged Records. Exiting...");
								context.getUI().pause();
								System.exit(1);
							}
						});
		this.hasLoadedARecord = true;
		System.out.println("Records merged successfully.");
		context.getUI().pause();
		currentState = State.LOAD_RECORDS;
	}

	/**
	 * Recieve and store the name of the file containing the inflation rate data.
	 */
	private String getInflationFile() {
		return context.getUI().getScanner().nextLine();
	}

	/**
	 * Get a file containing finance record data.
	 *
	 * @return string
	 */
	private String getInputFile() {
		return context.getUI().getScanner().nextLine().trim();
	}

	/**
	 * Reveal the window which prompts user for input.
	 *
	 * @param prompt the prompt which directs the user for an appropriate input.
	 */
	private void showInputDialog(String prompt) {
		context.getUI().clearScreen();
		InputDataWindow window = new InputDataWindow(prompt);
		window.draw();
	}

	/**
	 * Check the inflation rates csv actually contains inflation data before setting
	 * it as the
	 * inflation data file.
	 *
	 * @param file the file to check. should be a csv.
	 * @return true of the header of the file matches
	 *         FinanceConstants.INFLATION_DATA_HEADER.
	 * @see {@link FinanceConstants}
	 */
	private boolean peekInflationData(String file) {
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			String line = reader.readLine();
			return (line.equals(INFLATION_DATA_HEADER)) ? true : false;
		} catch (IOException e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public State currentState() {
		return this.currentState;
	}
}
