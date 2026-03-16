// homework 8 source modified from homework 7
// Finance v2.0
package Finance;

import Finance.state.Context;
import Finance.state.InputDataState;
import Finance.state.StateMachine;
import Finance.state.SubEvent;
import Finance.view.FinanceUI;
import Finance.view.UIConstants;
import java.util.Scanner;

public class Finance implements UIConstants {

	private Context context;

	/** Finance constructor. */
	public Finance() {
	}

	/** The main loops for the program */
	public void run() {
		Scanner scanner = new Scanner(System.in);
		FinanceUI ui = new FinanceUI(scanner);
		this.context = new Context(ui);
		StateMachine currentState = new InputDataState(this.context);
		currentState.onEnter();
		while (currentState != null) {
			SubEvent event = currentState.getNextEvent();
			StateMachine nextState = currentState.handleEvent(event);
			if (nextState != currentState) {
				currentState.onExit();
				currentState = nextState;
				if (currentState != null) {
					currentState.onEnter();
				}
			}
		}
		scanner.close();
	}

	/** Main function. */
	public static void main(String[] args) {
		Finance finance = new Finance();
		finance.run();
	}
}
