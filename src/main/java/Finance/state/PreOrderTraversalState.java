package Finance.state;

public class PreOrderTraversalState extends OutputStateBase {

	/**
	 * @param context
	 */
	public PreOrderTraversalState(Context context) {
		super(context);
	}

	/**
	 * @return the pre order traversal of the main avl tree to string.
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getRecordsList().preOrderTraversal().toString();
	}
}
