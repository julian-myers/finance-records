package Finance.state;

public class PostOrderTraversalState extends OutputStateBase {

	/**
	 * @param context
	 */
	public PostOrderTraversalState(Context context) {
		super(context);
	}

	/**
	 * @return the post order traversal of the main avl tree to string.
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getRecordsList().postOrderTraversal().toString();
	}
}
