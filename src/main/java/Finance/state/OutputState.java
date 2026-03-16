package Finance.state;

/**
 * State for which user passes options to output the records stored in an
 * instance of MUArray.
 */
public class OutputState extends OutputStateBase {

	/**
	 * @param context
	 */
	public OutputState(Context context) {
		super(context);
	}

	/**
	 * @return toString() method for instance of
	 *         {@link Finance.model.structure.MUArray}
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getRecordsArray().toString();
	}
}
