package Finance.model.structure;

/**
 * FinanceCollection interface
 *
 * Used to group the custom collection types implemented in this program.
 *
 */
public interface FinanceCollection<T> {
	public boolean isEmpty();

	public int size();

	public void clear();

	public boolean contains(T element);
}
