package Finance.state;

/**
 * State for which user passes options to output records stored in
 * OrderedMULinkedList.
 */
public class Records extends OutputStateBase {

	/**
	 * @param context
	 */
	public Records(Context context) {
		super(context);
	}

	/**
	 * @return toString() method for instance of
	 *         {@link Finance.model.structure.OrderedMULinkedList}
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getRecordsList().toString();
	}
}
