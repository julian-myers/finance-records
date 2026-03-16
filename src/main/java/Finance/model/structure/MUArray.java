package Finance.model.structure;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** FinanceRecordArray */
public class MUArray<T> implements Iterable<T>, FinanceCollection<T> {

	private static final int DEFAULT_SIZE = 10;

	private int count;
	private T[] data;

	/** No arg constructor */
	public MUArray() {
		this(DEFAULT_SIZE);
	}

	/** multiple element constructor */
	@SafeVarargs
	public MUArray(T... elements) {
		this(elements.length);
		this.add(elements);
	}

	/**
	 * Initial size constructor
	 *
	 * @throws IllegalArgumentException
	 * @throws OutOfMemoryError
	 */
	@SuppressWarnings("unchecked")
	public MUArray(int initialSize) {
		this.count = 0;
		if (initialSize < 0) {
			throw new IllegalArgumentException("Negative capacity");
		}
		try {
			this.data = (T[]) new Object[initialSize];
		} catch (OutOfMemoryError e) {
			throw new OutOfMemoryError(
					"Cannot allocate MUArray of size" + initialSize + ": " + e.getMessage());
		}
	}

	/**
	 * Copy Constructor
	 *
	 * @throws OutOfMemoryError
	 */
	@SuppressWarnings("unchecked")
	public MUArray(MUArray<T> other) {
		try {
			this.data = (T[]) new Object[Math.max(1, other.data.length)];
		} catch (OutOfMemoryError e) {
			throw new OutOfMemoryError(
					"Cannot allocate MUArray of size" + other.data.length + ":" + e.getMessage());
		}
		this.count = other.count;
		System.arraycopy(other.data, 0, this.data, 0, other.count);
	}

	/**
	 * Creates a shallow copy of the fields, but a whole new container.
	 *
	 * <p>
	 * So the new MUArray itself has a separate reference while its fields are
	 * pointers to the
	 * original
	 *
	 * @return a copy of itself
	 */
	public MUArray<T> copy() {
		return new MUArray<T>(this);
	}

	/**
	 * @returns the number of non-null elements in the field data.
	 */
	@Override
	public int size() {
		if (this.data == null) {
			return 0;
		}

		return this.count;
	}

	/**
	 * wrapper to check that an index for access to the array is valid
	 *
	 * @throws IndexOutOfBoundsException
	 */
	private void checkBoundsForAccess(int index) {
		if (index < 0 || (index >= count && count > 0)) {
			throw new IndexOutOfBoundsException("index=" + index + ", size=" + count);
		}
	}

	/**
	 * wrapper to check that an index for insertion into the array is valid.
	 *
	 * @throws IndexOutOfBoundsException
	 */
	private void checkBoundsForInsertion(int index) {
		if (index < 0 || (index > count && count > 0)) {
			throw new IndexOutOfBoundsException("index=" + index + ", size=" + count);
		}
	}

	/**
	 * wrapper function to check if the capacity needs doubled or not and if it does
	 * then call
	 * doubleCapacity()
	 */
	private void ensureCapacity() {
		if (this.count == this.data.length) {
			doubleCapacity();
		}
	}

	/**
	 * .add() method
	 *
	 * <p>
	 * Adds a single element to MUArray at the end
	 *
	 * @param element generic type
	 */
	public void add(T element) {
		ensureCapacity();
		this.data[count++] = element;
	}

	/**
	 * Add multiple elements at once that are not in an existing instance of
	 * MUArray<T>.
	 *
	 * @param elements the elements to add.
	 *                 <p>
	 *                 <b>Example Usage </b>:
	 * 
	 *                 <pre>{@Code
	 * MUArray<String> array = new MUArray<>();
	 * array.add("cat", "dog", "horse");
	 * }</pre>
	 */
	@SafeVarargs
	public final void add(T... elements) {
		for (T element : elements) {
			add(element);
		}
	}

	/**
	 * Combine the current instance of MUArray with another instance. Overload to
	 * add another array to
	 * the end.
	 *
	 * @param other another instance of MUArray
	 * @pre two instances of MUArrays
	 * @post one instance of MUArray that is a combination of the two.
	 */
	public void add(MUArray<T> other) {
		for (T t : other) {
			this.add(t);
		}
	}

	/**
	 * Insert an element at a particular index
	 *
	 * @param element
	 * @param index
	 */
	public void addAt(T element, int index) {
		checkBoundsForInsertion(index);
		ensureCapacity();
		int rightLength = this.count - index;
		if (rightLength > 0) {
			System.arraycopy(this.data, index, this.data, index + 1, rightLength);
		}
		this.data[index] = element;
		this.count++;
	}

	/**
	 * Replace an element at an index
	 *
	 * @param element the replacement
	 * @param index   the index of replacement
	 */
	public void replaceAt(T element, int index) {
		checkBoundsForAccess(index);
		this.data[index] = element;
	}

	/**
	 * Remove and element at a particular index
	 *
	 * @param index
	 */
	public void removeAt(int index) {
		checkBoundsForAccess(index);
		int right = count - index - 1;
		if (right > 0) {
			System.arraycopy(data, index + 1, data, index, right);
		}
		data[--count] = null;
	}

	/**
	 * Remove all occurences of the param target from the MUArray
	 *
	 * @param target generic typed element to be removed
	 */
	public void remove(T target) {
		int safe = 0;
		for (int i = 0; i < count; i++) {
			T element = data[i];
			boolean equals = (target == null) ? (element == null) : (target.equals(element));

			if (!equals) {
				data[safe++] = element;
			}
		}
		for (int i = safe; i < count; i++) {
			data[i] = null;
		}
		count = safe;
	}

	/**
	 * gets the element stored at the passed index
	 *
	 * @param index
	 * @return record at index
	 */
	public T get(int index) {
		checkBoundsForAccess(index);
		T value = (T) data[index];
		return value;
	}

	/**
	 * Doubles the memory allocation of the array field data.
	 *
	 * @pre this.data.length = x
	 * @post this.data.length = 2x
	 * @throws OutOfMemoryError
	 */
	@SuppressWarnings("unchecked")
	private void doubleCapacity() {
		try {
			T[] doubledArray = (T[]) new Object[Math.max(1, this.count * 2)];
			System.arraycopy(this.data, 0, doubledArray, 0, this.count);
			this.data = doubledArray;
		} catch (OutOfMemoryError e) {
			throw new OutOfMemoryError(
					"Cannot allocate enough memory to double data capacity" + e.getMessage());
		}
	}

	/**
	 * Prints the elements in reverse order
	 *
	 * @return the elements of the MUArray, but in reverse.
	 */
	@Override
	public String toString() {
		StringBuilder stringBuilder = new StringBuilder();
		for (int i = count - 1; i >= 0; i--) {
			stringBuilder.append(data[i].toString());
			if (i > 0)
				stringBuilder.append("\n");
		}
		return stringBuilder.toString();
	}

	/**
	 * Returns an iterator over elements of generic type T
	 *
	 * @return an Iterator
	 */
	@Override
	public Iterator<T> iterator() {
		return new MUArrayIterator();
	}

	/**
	 * Inner class that makes our MUArray iterable so as to not break the
	 * encapsulation for certain
	 * cases while iterating over an MUArray.
	 */
	private class MUArrayIterator implements Iterator<T> {
		private int currentIndex = 0;

		/**
		 * check that the current index is not the last element
		 *
		 * @return false if currentIndex = count
		 */
		@Override
		public boolean hasNext() {
			return currentIndex < count;
		}

		/**
		 * Increment the index by 1
		 *
		 * @return element of generic type T
		 * @throws NoSuchElementException
		 */
		@Override
		public T next() {
			if (!hasNext()) {
				throw new NoSuchElementException("No more elements in the MUArray");
			}
			return (T) data[currentIndex++];
		}

		/**
		 * There is already a remove method so this is not needed.
		 *
		 * @throws UnsupportedOperationException
		 */
		@Override
		public void remove() {
			throw new UnsupportedOperationException("Remove not supported");
		}
	}

	/**
	 * Check whether or not the MUArray is empty method for readability
	 *
	 * @return true is size = 0, else true.
	 */
	@Override
	public boolean isEmpty() {
		return this.count == 0;
	}

	/**
	 * check if non-empty method for readability
	 *
	 * @return true if non empty and false if empty.
	 */
	public boolean isNonEmpty() {
		return this.count > 0;
	}

	/**
	 * Calls the static method sort from the private inner class QuickSort which is
	 * a recursive
	 * implementation of the quick sort algorithm.
	 *
	 * @param comparator used to determine order since MUArrays are of generic type
	 * @pre MUArray of comparable objects
	 * @post a sorted MUArray ordered by the comparator.
	 */
	public void quickSort(Comparator<T> comparator) {
		QuickSort.sort(this, 0, this.count - 1, comparator);
	}

	/**
	 * swap the values of array.get(index1) and array.get(index2)
	 *
	 * @param index1 The index of one element
	 * @param index2 the index of the other element
	 */
	public void swap(int index1, int index2) {
		T element = this.get(index1);
		this.replaceAt(this.get(index2), index1);
		this.replaceAt(element, index2);
	}

	/**
	 * <h> QuickSort
	 *
	 * <p>
	 * Recursive implementation of the quick sort algorithm based off of the one
	 * shown in Section
	 * 8.9 of "Data Structures and Algorithms: Abstraction and Design Using Java"
	 * third edition by
	 * Koffman and Wolfgang.
	 *
	 * <p>
	 * The main difference in implementation here is that, rather than the method
	 * extending the
	 * comparable interface, a comparator is passed as an arg which is a little more
	 * flexible and
	 * helpful for this case.
	 */
	private static class QuickSort {
		/**
		 * Recursively sorts an MUArray according to passed comparator.
		 *
		 * @param array      an instance of MUArray
		 * @param first      the index of the lower bound
		 * @param last       the index of the upper bound
		 * @param comparator the comparator that determines order, since MUArrays are
		 *                   generic.
		 */
		public static <T> void sort(MUArray<T> array, int first, int last, Comparator<T> comparator) {
			if (first < last) {
				int pivotIndex = partition(array, first, last, comparator);
				sort(array, first, pivotIndex - 1, comparator);
				sort(array, pivotIndex + 1, last, comparator);
			}
		}

		/**
		 * partitioning algorithm used in the quick sort method
		 *
		 * @param array an instance of the MUArray<T> to be partitioned.
		 * @param first first index
		 * @param last  last index
		 * @return the index of the pivot value for sorting
		 */
		private static <T> int partition(
				MUArray<T> array, int first, int last, Comparator<T> comparator) {
			// if the array, by chance, is already sorted, the original partition algorithm
			// would go into infinite recursion and cause a stack overflow. So this will
			// unsort it enough to prevent that if we use the middle element as the pivot
			// instead of the first.
			int mid = first + (last - first) / 2;
			array.swap(first, mid);
			T pivot = array.get(first);
			int up = first;
			int down = last;
			do {
				while ((up < last) && (comparator.compare(pivot, array.get(up)) >= 0)) {
					up++;
				}
				while (down > first && comparator.compare(pivot, array.get(down)) < 0) {
					down--;
				}
				if (up < down) {
					array.swap(up, down);
				}
			} while (up < down);
			array.swap(first, down);
			return down;
		}
	}

	/**
	 * Removes all duplicates from an the current instance of MUArray using the
	 * "two-pointer
	 * technique".
	 *
	 * @pre an MUArray where each element may have a duplicate
	 * @post an MUArray where each element is unique.
	 */
	public void removeDuplicates() {
		int writeIndex = 0;

		for (int readIndex = 0; readIndex < count; readIndex++) {
			T current = (T) data[readIndex];
			boolean isDuplicate = false;

			for (int checkIndex = 0; checkIndex < writeIndex; checkIndex++) {
				T existing = (T) data[checkIndex];
				boolean equals = (current == null) ? (existing == null) : current.equals(existing);

				if (equals) {
					isDuplicate = true;
					break;
				}
			}

			if (!isDuplicate) {
				if (writeIndex != readIndex) {
					data[writeIndex] = data[readIndex];
				}
				writeIndex++;
			}
		}

		for (int i = writeIndex; i < count; i++) {
			data[i] = null;
		}

		count = writeIndex;
	}

	/**
	 * Get a sub array of the MUArray
	 *
	 * @param from inclusive lower bound
	 * @param to   inclusive upper bound
	 * @return a subset of the MUArray
	 * @throws IndexOutOfBoundsException
	 */
	public MUArray<T> getSubArray(int from, int to) {
		if (from < 0 || to >= count || from > to) {
			throw new IndexOutOfBoundsException(
					"Invalid range: from " + from + " to " + to + " size = " + count);
		}
		int size = to - from + 1;
		MUArray<T> subArray = new MUArray<>(size);
		for (int i = from; i <= to; i++) {
			subArray.add(data[i]);
		}
		return subArray;
	}

	/**
	 * Get a stream of the the elements of the array.
	 * 
	 * @return instance of {@link Stream}
	 */
	public Stream<T> stream() {
		return StreamSupport.stream(spliterator(), false);
	}

	/**
	 * Check if an object is an element in the array.
	 * 
	 * @return true if it is the array else false.
	 */
	public boolean contains(T object) {
		return stream().anyMatch(e -> e.equals(object));
	}

	/**
	 * Remove all elements from the array and return to default capacity.
	 */
	@Override
	public void clear() {
		clear(DEFAULT_SIZE);
	}

	/**
	 * Remove all elements from the array and return to specified capacity.
	 *
	 * @param size the capacity the cleared array should have.
	 */
	@SuppressWarnings("unchecked")
	public void clear(int size) {
		this.data = (T[]) new Object[size];
		this.count = 0;
	}
}
