package Finance.state;

/**
 * State for which user passes options to output the records stored in an
 * instance of MUHashTable
 *
 * <p>
 * Subclass of OutputStateBase
 */
public class HashTableState extends OutputStateBase {

	/**
	 * @param context
	 */
	public HashTableState(Context context) {
		super(context);
	}

	/**
	 * @return toString() method for instance of
	 *         {@link Finance.model.structure.MUHashTable}
	 *         containing records
	 */
	@Override
	protected String getOutputData() {
		return context.getProcessor().getHashTable().toString();
	}
}
