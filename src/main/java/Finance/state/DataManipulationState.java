package Finance.state;

import Finance.view.DataManipulationMenu;
import Finance.view.UIConstants;

/** Effectively the main menu of the program. */
public class DataManipulationState extends StateMachine implements UIConstants {

	/** Possible events that occur within the DataManipulationState machine. */
	public enum Event implements SubEvent {
		OUTPUT_SELECTED,
		FIND_SELECTED,
		SORT_SELECTED,
		PERFORMANCE_SELECTED,
		MERGE_SELECTED,
		PURGE_SELECTED,
		HASH_TABLE_SELECTED,
		PRE_SELCETED,
		IN_SELECTED,
		POST_SELECTED,
		QUIT_SELECTED,
		INVALID_INPUT,
	}

	/** Menu you options for the data manipulation state. */
	public enum DataManipulationOptions {
		OUTPUT('o'),
		SORT('s'),
		FIND('f'),
		PERFORMANCE('p'),
		MERGE('m'),
		PURGE('u'),
		PRE('e'),
		IN('i'),
		POST('t'),
		HASH_TABLE('h'),
		QUIT('q');

		private char option;

		DataManipulationOptions(char option) {
			this.option = option;
		}

		/**
		 * Map a char to its associate member of the enum.
		 *
		 * @throws IllegalArgumentException if there does not exist a matching char
		 *                                  option.
		 */
		public static DataManipulationOptions fromChar(char c) throws IllegalArgumentException {
			for (DataManipulationOptions opt : values()) {
				if (opt.option == c) {
					return opt;
				}
			}
			throw new IllegalArgumentException();
		}
	}

	/**
	 * Constructor
	 * 
	 * @param context the wrapper class the bundles an instance {@link FinanceUI}
	 *                and {@link DataProcessor}
	 *                to give each state access to each.
	 */
	public DataManipulationState(Context context) {
		super(context);
	}

	/**
	 * Show the data manipulation menu options upon initialization of state machine.
	 */
	@Override
	public void onEnter() {
		showDataManipulationMenu();
	}

	/**
	 * Map current state to appropriate next event.
	 * Here, state precedes event. I am not sure if it would be better to do it the
	 * other way around or not, or if it even matters at all.
	 * 
	 * @return Javas pattern matching that maps State to Event.
	 */
	@Override
	public SubEvent getNextEvent() {
		return switch (getMenuChoice()) {
			case OUTPUT -> Event.OUTPUT_SELECTED;
			case SORT -> Event.SORT_SELECTED;
			case FIND -> Event.FIND_SELECTED;
			case PERFORMANCE -> Event.PERFORMANCE_SELECTED;
			case MERGE -> Event.MERGE_SELECTED;
			case PURGE -> Event.PURGE_SELECTED;
			case PRE -> Event.PRE_SELCETED;
			case IN -> Event.IN_SELECTED;
			case POST -> Event.POST_SELECTED;
			case HASH_TABLE -> Event.HASH_TABLE_SELECTED;
			case QUIT -> Event.QUIT_SELECTED;
			default -> Event.INVALID_INPUT;
		};
	}

	/**
	 * Decide what process to execute in order to handle an event.
	 * Specifcally, which substate to instantiate here.
	 * 
	 * @return a mapping of Event to Substates.
	 */
	@Override
	public StateMachine handleEvent(SubEvent event) {
		return switch ((Event) event) {
			case OUTPUT_SELECTED -> new OutputState(context);
			case SORT_SELECTED -> new SortState(context);
			case FIND_SELECTED -> new FindState(context);
			case PERFORMANCE_SELECTED -> new PerformanceState(context);
			case MERGE_SELECTED -> new Merge(context);
			case PURGE_SELECTED -> new Purge(context);
			case HASH_TABLE_SELECTED -> new HashTableState(context);
			case PRE_SELCETED -> new PreOrderTraversalState(context);
			case IN_SELECTED -> new InOrderTraversalState(context);
			case POST_SELECTED -> new PostOrderTraversalState(context);
			case QUIT_SELECTED -> {
				yield null;
			}
			case INVALID_INPUT -> {
				context.getUI().clearScreen();
				context.getUI().displayError("Invalid Input. Please try again");
				context.getUI().pause();
				yield new DataManipulationState(context);
			}
		};
	}

	/**
	 * Unnecessary here.
	 */
	@Override
	public void onExit() {
		// maybe remove this from the super class then.
	}

	/**
	 * Read user's choice as char and check for invalid inputs.
	 *
	 * @return member of {@link DataManipulationOptions} decided by user input.
	 */
	private DataManipulationOptions getMenuChoice() {
		String invalidMessage = "Please enter a valid option: 'o', 's', 'f', 'p', 'm', 'u', 'r', 'h', 'e', 'i', 't', 'q'";
		while (true) {
			try {
				String input = context.getUI().getScanner().nextLine().toLowerCase();
				if (input.isEmpty()) {
					context.getUI().clearScreen();
					System.out.println(invalidMessage);
					context.getUI().pause();
					showDataManipulationMenu();
					continue;
				}
				char c = input.charAt(0);
				DataManipulationOptions option = DataManipulationOptions.fromChar(c);
				if (option != null) {
					return option;
				}
				context.getUI().clearScreen();
				System.out.println(invalidMessage);
				context.getUI().pause();
				context.getUI().clearScreen();
				showDataManipulationMenu();
			} catch (IllegalArgumentException | IndexOutOfBoundsException e) {
				context.getUI().clearScreen();
				System.out.println(invalidMessage);
				context.getUI().pause();
				context.getUI().clearScreen();
				showDataManipulationMenu();
			}
		}
	}

	/** Menu for data manipulation state */
	private void showDataManipulationMenu() {
		context.getUI().clearScreen();
		DataManipulationMenu menu = new DataManipulationMenu();
		menu.draw();
	}
}
