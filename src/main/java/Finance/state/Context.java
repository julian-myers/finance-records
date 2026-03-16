package Finance.state;

import java.io.IOException;

import Finance.service.DataProcessor;
import Finance.view.FinanceUI;

/**
 * Class to wrap ui and processing to give access to each state and make
 * persistance easier.
 */
public class Context {

	private final FinanceUI ui;
	private DataProcessor processor;

	/**
	 * Constructor:
	 *
	 * Context is responsible for bundling the UI components and the background
	 * processes into one type for persistance and ease of access.
	 *
	 * @param ui an instance of {@link FinanceUI}.
	 */
	public Context(FinanceUI ui) {
		this.ui = ui;
		this.processor = null;
	}

	/**
	 * Get the instance of {@link FinanceUI}.
	 * 
	 * @return the persistant instance of FinanceUI.
	 */
	public FinanceUI getUI() {
		return this.ui;
	}

	/**
	 * Get the instance of {@link DataProcessor}
	 * 
	 * @return a persistant instance of DataProcessor
	 */
	public DataProcessor getProcessor() {
		return this.processor;
	}

	/**
	 * The constructor for {@link Context} does not initialize the
	 * {@link DataProcessor}
	 * as the UI is started before the DataProcessor is able to be constructed.
	 * Once the UI recieves the inflation data file that the user inputs, only then
	 * can we initialize the {@link DataProcessor} which will persist throughout the
	 * program.
	 * 
	 * @param inflationDataFile the file containing the inflation data required to
	 *                          intialize the DataProcessor.
	 * @throws IOException if the file is unable to be read/ unavailable.
	 */
	public void initializeProcessor(String inflationDataFile) throws IOException {
		this.processor = new DataProcessor(inflationDataFile);
	}
}
