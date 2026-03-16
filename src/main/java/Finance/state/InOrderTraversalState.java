package Finance.state;

public class InOrderTraversalState extends OutputStateBase {

	/**
	 * @param context
	 */
	public InOrderTraversalState(Context context) {
		super(context);
	}

	/**
	 * @return the in order traversal of the main avl tree to string.
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getRecordsList().inOrderTraversal().toString();
	}
}
