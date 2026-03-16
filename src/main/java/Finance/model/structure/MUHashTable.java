package Finance.model.structure;

import java.util.Iterator;
import java.util.Objects;
import java.util.function.Function;

public class MUHashTable<K extends Comparable<K>, V extends Comparable<V>>
		implements FinanceCollection<K> {

	/** Class to wrap the resizing schedule. */
	public class Schedule {
		// this is only public to test. I have read that it is not best practices to
		// test private members, which this would be if I did not want to test it, but I
		// want to test it so that it doesn't feel like a black box that I just have to
		// trust based on tests for the outer class. I am not sure what a better
		// alternative would be.

		private static final int DEFAULT_PRECOMPUTATION_COUNT = 10;
		private static final int INITIAL_SIZE = 13;
		private MUArray<Integer> validTableSizes;
		private int scheduleIndex;
		// Yes, I know these lambdas are strange. The only justification I have for this
		// is that I wanted to try currying, but this turned out to not be the correct
		// use case. However, their implementation in the generateNextSize() method
		// turned out to be quite nice in my opinion. I am also just trying to practice
		// some functional programming techniques.
		private static final Function<Integer, Integer> INDEX_TO_N = n -> n + 2;
		private static final Function<Integer, Integer> MULTIPLY_BY_SIX = n -> (6 * n);
		private static final Function<Integer, Integer> ADD_ONE = n -> n + 1;
		private static final Function<Integer, Integer> SUBTRACT_ONE = n -> n - 1;
		private static final Function<Integer, Integer> candidatePlusOne = INDEX_TO_N.andThen(MULTIPLY_BY_SIX)
				.andThen(ADD_ONE);
		private static final Function<Integer, Integer> candidateMinusOne = INDEX_TO_N.andThen(MULTIPLY_BY_SIX)
				.andThen(SUBTRACT_ONE);

		/** Default constructor. */
		public Schedule() {
			this(DEFAULT_PRECOMPUTATION_COUNT, MUHashTable.DEFAULT_MAX_LOAD_FACTOR);
		}

		/**
		 * Constructor for when the number of elements in the table are known so that
		 * the schedule may be precomputed before adding any elements.
		 * 
		 * @param numElements the number of key-value pairs that will stored in the
		 *                    HashTable.
		 */
		public Schedule(int numElements, double maxLoadFactor) {
			int requiredSize = computeScheduleSize(numElements, maxLoadFactor);
			this.validTableSizes = new MUArray<>(Math.max(5, requiredSize));
			this.scheduleIndex = 0;
			this.validTableSizes.add(INITIAL_SIZE);
			precomputeSchedule(Math.max(0, requiredSize - 1));
		}

		/**
		 * Check if an integer is prime.
		 *
		 * @param n a positive integer.
		 * @return true if n is prime else false.
		 */
		private static boolean isPrime(int n) {
			if (n < 2)
				return false;
			if (n % 2 == 0)
				return n == 2;
			if (n % 3 == 0)
				return n == 3;
			for (int i = 5; i <= Math.sqrt(n); i++) {
				if (n % i == 0 || n % (i + 2) == 0)
					return false;
			}
			return true;
		}

		/**
		 * Compute the size of the schedule array based on the number of elements and
		 * load factor.
		 * 
		 * @param numElements   the number of key value pairs to be stored in the hash
		 *                      table.
		 * @param maxLoadFactor the maximum load factor of the table.
		 * @return the size of the schedule array.
		 */
		private static int computeScheduleSize(int numElements, double maxLoadFactor) {
			if (numElements <= 0) {
				return 1;
			}

			int finalTableSize = (int) Math.ceil(numElements / maxLoadFactor);
			int index = 0;
			int currentSize = INITIAL_SIZE;

			while (currentSize < finalTableSize) {
				index++;
				currentSize = generateNextSize(index);
			}
			return index;
		}

		/**
		 * Precompute the schedule / valid table sizes upon initialization of the hash
		 * table instead of as needed.
		 * 
		 * @param n the size of the schedule array.
		 */
		private void precomputeSchedule(int n) {
			for (int i = 0; i < n; i++) {
				int size = generateNextSize(validTableSizes.size());
				validTableSizes.add(size);
			}
		}

		/**
		 * Generate a new prime number based off of an integer input n.
		 *
		 * <p>
		 * Maps the input n -> 6(n+2) then checks if 6(n+2) - 1 or 6(n+2) + 1 is prime,
		 * if not then
		 * it makes a recursive call with n + 1 until a prime number is found. The
		 * recursion here is
		 * necessary since the function 6(x) +/- 1 does not guarantee that its output is
		 * prime so we
		 * just increment and compute until there is one.
		 *
		 * <p>
		 * The reason we add two initially is because we want to track the index of the
		 * array holding
		 * the valid sizes, and the first element of the array is 13 at index 0. Notice
		 * that 6(2) + 1 =
		 * 13. So if we want our indices to map to the output in an arithmetical manner
		 * we add 2 to the
		 * input before computing 6x +/- 1.
		 *
		 * @param n integer used as input of a function that maps n -> prime number
		 *          (should be
		 *          scheduleIndex).
		 * @return a prime number (Passes tests for up to n = 10,000 assuming my
		 *         isPrime() method is
		 *         accurate).
		 */
		private static int generateNextSize(int n) {
			// I must admit that I am pretty proud of this
			int numPlusOne = candidatePlusOne.apply(n);
			int numMinusOne = candidateMinusOne.apply(n);
			if (isPrime(numPlusOne)) {
				return numPlusOne;
			}
			if (isPrime(numMinusOne)) {
				return numMinusOne;
			}
			return generateNextSize(n + 1);
		}

		/**
		 * Increment the schedule index and return the value at the new index.
		 *
		 * @return prime integer at scheduleIndex++
		 */
		public int increaseSize() {
			int nextIndex = this.scheduleIndex + 1;
			if (nextIndex >= validTableSizes.size()) {
				this.validTableSizes.add(generateNextSize(validTableSizes.size()));
			}
			this.scheduleIndex = nextIndex;
			return this.validTableSizes.get(this.scheduleIndex);
		}

		/**
		 * Decrement the schedule index and return the value at the new index or just
		 * return the current
		 * index is if scheduleIndex = 0;
		 *
		 * @return prime integer at scheduleIndex--
		 */
		public int decreaseSize() {
			return (this.scheduleIndex > 0)
					? this.validTableSizes.get(--this.scheduleIndex)
					: this.validTableSizes.get(this.scheduleIndex);
		}

		/**
		 * Get the current size the table is set to.
		 *
		 * @return prime integer
		 */
		public int currentSize() {
			return this.validTableSizes.get(this.scheduleIndex);
		}

		/**
		 * Return the current index of scheduler.
		 *
		 * @return 0 or positive integer indicate the current index in the list of
		 *         sizes.
		 */
		public int getScheduleIndex() {
			return scheduleIndex;
		}

		/** Reset the schedule index to zero. */
		public void reset() {
			this.scheduleIndex = 0;
		}

		/**
		 * Get the array containing the list of valid table sizes.
		 *
		 * @return {@link MUArray} of prime integers.
		 */
		public MUArray<Integer> getValidTableSizes() {
			return this.validTableSizes;
		}
	}

	private static final int DEFAULT_SIZE = 13;
	private static final double DEFAULT_MAX_LOAD_FACTOR = 0.90;
	private static final double DEFAULT_MIN_LOAD_FACTOR = 0.40;

	private MUArray<OrderedMULinkedList<KeyValue<K, V>>> buckets;
	private int tableSize;
	private int count;
	private final Schedule schedule;
	private final double maxLoadFactor;
	private final double minLoadFactor;

	/** Default constructor. */
	public MUHashTable() {
		this(DEFAULT_MAX_LOAD_FACTOR, DEFAULT_MIN_LOAD_FACTOR);
	}

	/**
	 * Constructor that lets one pass maximum load factor and minimum load factor
	 *
	 * @param maxLoadFactor The maximum load factor
	 * @param minLoadFactor the minumum load factor
	 */
	public MUHashTable(double maxLoadFactor, double minLoadFactor) {
		this.tableSize = DEFAULT_SIZE;
		this.buckets = new MUArray<OrderedMULinkedList<KeyValue<K, V>>>(DEFAULT_SIZE);
		this.count = 0;
		this.maxLoadFactor = maxLoadFactor;
		this.minLoadFactor = minLoadFactor;
		this.schedule = new Schedule();
		initializeBuckets();
	}

	/**
	 * Constructor where the number of key value pairs are already known with max
	 * and min load factors are passed as args.
	 * 
	 * @param maxLoadFactor maximum load factor
	 * @param minLoadFactor minimum load factor
	 * @param numElements   the number of key value pairs to be stored in the table.
	 */
	public MUHashTable(double maxLoadFactor, double minLoadFactor, int numElements) {
		this.tableSize = DEFAULT_SIZE;
		this.buckets = new MUArray<OrderedMULinkedList<KeyValue<K, V>>>(DEFAULT_SIZE);
		this.count = 0;
		this.maxLoadFactor = maxLoadFactor;
		this.minLoadFactor = minLoadFactor;
		this.schedule = new Schedule(numElements, maxLoadFactor);
		initializeBuckets();
	}

	/**
	 * Constuctor where the number of elements are already known.
	 * 
	 * @param numElements the number of key value pairs that will be stored in the
	 *                    table.
	 */
	public MUHashTable(int numElements) {
		this(DEFAULT_MAX_LOAD_FACTOR, DEFAULT_MIN_LOAD_FACTOR, numElements);
	}

	/**
	 * Add a new key,value pair to the HashTable.
	 *
	 * @param key
	 * @param value
	 */
	public void put(K key, V value) {
		if (key == null)
			return;

		if (!inLoadFactorBounds()) {
			rehash();
		}

		KeyValue<K, V> pair = new KeyValue<K, V>(key, value);
		int index = hash(key);
		OrderedMULinkedList<KeyValue<K, V>> bucket = buckets.get(index);
		if (bucket.contains(pair)) {
			bucket.remove(pair);
			bucket.insert(pair);
			return;
		}
		bucket.insert(new KeyValue<K, V>(key, value));
		count++;
	}

	/**
	 * Get a value by passing a key without removing it.
	 *
	 * @param key
	 * @return the value associated with the key or null if the table does not
	 *         contain the key value
	 *         pair.
	 */
	public V get(K key) {
		int index = hash(key);
		OrderedMULinkedList<KeyValue<K, V>> bucket = buckets.get(index);
		Iterator<KeyValue<K, V>> iterator = bucket.iterator();
		while (iterator.hasNext()) {
			KeyValue<K, V> pair = iterator.next();
			if (key.equals(pair.getKey())) {
				return pair.getValue();
			}
		}
		return null;
	}

	/**
	 * Get a value by passing a key and remove that key,value pair from the table.
	 *
	 * @param key
	 * @return the value associated with the key.
	 */
	public V remove(K key) {
		int index = hash(key);
		OrderedMULinkedList<KeyValue<K, V>> bucket = buckets.get(index);
		Iterator<KeyValue<K, V>> iterator = bucket.iterator();
		while (iterator.hasNext()) {
			KeyValue<K, V> pair = iterator.next();
			if (key.equals(pair.getKey())) {
				iterator.remove();
				count--;
				if (!inLoadFactorBounds()) {
					rehash();
				}
				return pair.getValue();
			}
		}
		return null;
	}

	/** Populate the buckets array (MUArray) with buckets (OrderedMULinkedLists). */
	private void initializeBuckets() {
		for (int i = 0; i < tableSize; i++) {
			buckets.add(new OrderedMULinkedList<KeyValue<K, V>>());
		}
	}

	/**
	 * Check if the ratio between count and tableSize is within the load factor
	 * bounds.
	 *
	 * @return true if ratio \in [minLoadFactor, maxLoadFactor]
	 */
	private boolean inLoadFactorBounds() {
		return aboveMinLoadFactor() && belowMaxLoadFactor();
	}

	/**
	 * check if the average bucket size is above the minimum load factor.
	 *
	 * @return true if ratio >= minLoadFactor
	 */
	private boolean aboveMinLoadFactor() {
		double ratio = (double) count / (double) tableSize;
		return ratio >= this.minLoadFactor;
	}

	/**
	 * check if the average bucket size is below the maximum load factor.
	 *
	 * @return true if ratio <= maxLoadFactor
	 */
	private boolean belowMaxLoadFactor() {
		double ratio = (double) count / (double) tableSize;
		return ratio <= this.maxLoadFactor;
	}

	/** Resize the table according to the scheduler. */
	private void rehash() {
		// determine whether table size should increase/decreased relative to min load
		// factor.
		tableSize = (this.aboveMinLoadFactor()) ? schedule.increaseSize() : schedule.decreaseSize();
		// var because line was too long.
		var temp = new MUArray<OrderedMULinkedList<KeyValue<K, V>>>(tableSize);
		for (int i = 0; i < tableSize; i++) {
			temp.add(new OrderedMULinkedList<KeyValue<K, V>>());
		}
		buckets.stream()
				.forEach(
						bucket -> {
							bucket.stream()
									.forEach(
											pair -> {
												temp.get(hash(pair.getKey())).insert(pair);
											});
						});
		this.buckets = temp;
	}

	/** Map key to a position on the table. */
	private int hash(K key) {
		return Math.abs(key.hashCode()) % tableSize;
	}

	/**
	 * @return the number of elements in the table.
	 */
	@Override
	public int size() {
		return this.count;
	}

	/**
	 * @return the minimum load factor
	 */
	public double getMinLoadFactor() {
		return this.minLoadFactor;
	}

	/**
	 * @return the maximum load factor.
	 */
	public double getMaxLoadFactor() {
		return this.maxLoadFactor;
	}

	/** ONLY FOR TESTING */
	public int getTableSize() {
		return this.tableSize;
	}

	/**
	 * Get the number of buckets.
	 *
	 * @return number of buckets.
	 */
	public int numberOfBuckets() {
		return this.buckets.size();
	}

	/**
	 * Check if the table contains a certain key.
	 *
	 * @param key
	 * @return true if key is in the tabl, else false.
	 */
	@Override
	public boolean contains(K key) {
		int index = hash(key);
		try {
			buckets.get(index);
			return true;
		} catch (IndexOutOfBoundsException e) {
			return false;
		}
	}

	/** Remove all elements of the current instance of table. */
	@Override
	public void clear() {
		this.buckets = new MUArray<>(DEFAULT_SIZE);
		this.count = 0;
		this.schedule.reset();
		initializeBuckets();
	}

	/**
	 * String representation of the Hash Table.
	 *
	 * @return formatted string the represents that layout of the table.
	 */
	@Override
	public String toString() {
		if (this.count == 0) {
			return "\n";
		}
		StringBuilder builder = new StringBuilder();
		buckets.stream()
				.forEach(
						bucket -> {
							if (!bucket.isEmpty()) {
								Iterator<KeyValue<K, V>> iterator = bucket.iterator();
								KeyValue<K, V> pair = iterator.next();
								builder.append(hash(pair.getKey())).append(": ").append("[").append(pair);
								while (iterator.hasNext()) {
									builder.append("\nOVERFLOW:").append(iterator.next());
								}
								builder.append("]").append("\n\n");
							}
						});
		return builder
				.append("\nBase Capacity: ")
				.append(this.tableSize)
				.append(", Total Capacity: ")
				.append(this.count)
				.append(", Minimum Load Factor: ")
				.append(this.minLoadFactor)
				.append(", Maximum Load Factor: ")
				.append(this.maxLoadFactor)
				.append("\n")
				.toString();
	}

	@Override
	public boolean isEmpty() {
		return this.count == 0;
	}

	/**
	 * Find a set of key value pairs whose key's contain the passed sub string.
	 * 
	 * @param subKey
	 * @return an MUArray of partially matching keyValue pairs whose keys contain
	 *         the subkey.
	 */
	public MUArray<V> findPartialMatches(String subKey) {
		MUArray<V> results = new MUArray<>();
		if (subKey == null || subKey.isEmpty()) {
			return results;
		}
		String lower = subKey.toLowerCase();
		buckets.stream().forEach(bucket -> {
			bucket.stream().forEach(pair -> {
				String keyString = pair.getKey().toString().toLowerCase();
				if (keyString.contains(lower)) {
					results.add(pair.getValue());
				}
			});
		});
		return results;
	}

	/** Wrap the key, value pairs in a class. */
	// lsp kept warning about hiding generic K hides K so thats why we are using
	// generic A,B.
	// it might not be necessary to enforce that B extends Comparable.
	private class KeyValue<A extends Comparable<A>, B extends Comparable<B>>
			implements Comparable<KeyValue<K, V>> {
		private K key;
		private V value;

		/**
		 * @param key
		 * @param value
		 */
		public KeyValue(K key, V value) {
			this.key = key;
			this.value = value;
		}

		/**
		 * @return Key
		 */
		public K getKey() {
			return key;
		}

		/**
		 * @return value
		 */
		public V getValue() {
			return value;
		}

		/**
		 * @return "{key} {value}"
		 */
		@Override
		public String toString() {
			return new StringBuilder().append(key).append(" ").append(value).toString();
		}

		/**
		 * Check for equality between two instances of KeyValue class.
		 *
		 * @param obj another instance of KeyValue.
		 * @return true if the keys are equal else false.
		 */
		@Override
		public boolean equals(Object obj) {
			// LSP gives an error if I check "obj instanceof KeyValue<K,V>"
			// saying "obj cannot be safely cast..."
			if (obj instanceof KeyValue) {
				@SuppressWarnings("unchecked")
				KeyValue<K, V> other = (KeyValue<K, V>) obj;
				return (Objects.equals(key, other.key));
			}
			return false;
		}

		/**
		 * Determine order of pairs. First compares keys and if they are equal then
		 * compares values.
		 *
		 * @param other Another instance of this.
		 * @return Integer > 0 if this is greater than other, 0 if they are equal,
		 *         integer < 0 if this
		 *         is less than other.
		 */
		@Override
		public int compareTo(KeyValue<K, V> other) {
			// I know its not useful to compare the values.
			return (key.compareTo(other.key) != 0)
					? key.compareTo(other.key)
					: value.compareTo(other.value);
		}
	}
}
