package Finance.state;

import Finance.service.DataProcessor;
import Finance.view.FinanceUI;

/**
 * State Machine template.
 *
 * <p>
 * Each class that extends this needs to have two inner enums which implement
 * SubEvent and SubState respectively.
 */
public abstract class StateMachine {
	protected final Context context;

	/**
	 * Constructor.
	 *
	 * @param context instance of {@link Context } that wraps an instance of
	 *                {@link FinanceUI} and
	 *                {@link DataProcessor} to give each state access.
	 */
	public StateMachine(Context context) {
		this.context = context;
	}

	/** Used to set substate/ execute actions upon initialization. */
	public abstract void onEnter();

	/** Used to set substate/ execute actions upon initialization. */
	// This does not get used at all. However, it will be used in the future
	// if we decide to implement some form of persistance in the future.
	// This will be used to save the substate upon exiting the current state
	// machine allowing us to switch between substates/states will retaining the
	// previous actions and parameters.
	public abstract void onExit();

	/**
	 * Each class the inherits from this will have two inner enums. State and Event.
	 * this will map an
	 * event to procedures and set next substate/state.
	 *
	 * @param event member of the inner enum.
	 */
	public abstract StateMachine handleEvent(SubEvent event);

	/** Used to determine the next event based on current substate. */
	public abstract SubEvent getNextEvent();
}
