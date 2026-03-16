package Finance.model.structure;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** Custom implementation of an ordered single linked list. */
public class OrderedMULinkedList<T extends Comparable<T>>
		implements Iterable<T>, FinanceCollection<T> {

	/** Represents the elements in the linked list. */
	private class Node {
		T data;
		Node next;

		/**
		 * @param data
		 */
		Node(T data) {
			this.data = data;
			this.next = null;
		}
	}

	private Node head;
	private Node tail;
	private int count;

	/** No arg constructor. Creates an empty linked list. */
	public OrderedMULinkedList() {
		this.head = null;
		this.tail = this.head;
		this.count = 0;
	}

	/**
	 * Initialize with a head. Head.next will be null.
	 *
	 * @param head the object to be the head of the linked list.
	 */
	public OrderedMULinkedList(T head) {
		this.head = new Node(head);
		this.tail = this.head;
		this.count++;
	}

	/**
	 * Add a node to the linked list.
	 *
	 * @param data the object to add.
	 */
	public void insert(T data) {
		Node node = new Node(data);
		// check for the trivial cases (list is null, data < head, or data > tail)
		if (head == null) {
			head = node;
			tail = node;
			count++;
			return;
		}

		if (data.compareTo(head.data) < 0) {
			node.next = head;
			head = node;
			count++;
			return;
		}

		if (data.compareTo(tail.data) >= 0) {
			tail.next = node;
			tail = node;
			count++;
			return;
		}
		// start at head and find the first node whose data is less than the new data we
		// are inserting. If no such node is found then eventually we will find a
		// node whose pointer is null (i.e. the tail) so we make that the current node
		// and set its pointer to the new node.
		Node current = head;
		while (current.next != null && current.next.data.compareTo(data) < 0) {
			current = current.next;
		}
		// now we insert inbetween the current node and the current node's pointer by
		// setting the new node's pointer to the current node's pointer and replacing
		// the current node's pointer with the new node. If the new node is the new tail
		// then its pointer will be null just like the current node's is before we
		// replace it with the new node.
		node.next = current.next;
		current.next = node;
		count++;
	}

	/**
	 * Merge another instance of OrderedMULinkedList<T> into this instance. Note
	 * that the types must
	 * match.
	 *
	 * <p>
	 * If this instance is empty than we simply call the .filteredCopy as it is much
	 * faster (O(n))
	 * than looping through other since the insert method itself is O(n) so that
	 * will result in O(n^2)
	 * which is certainly not ideal since we are effectively just copying.
	 *
	 * @param other  another instance of OrderedMULinkedList with the same data
	 *               type.
	 * @param filter instance of Predicate<T>.. specifically a lambda that returns a
	 *               boolean in this
	 *               case.
	 */
	public int merge(OrderedMULinkedList<T> other, Predicate<T> filter) {
		// NOTE: this is not as bad as it looks. perhaps cleaner way to do it then?
		// lots of if statements.
		int duplicateCount = 0;

		// NOTE: better to throw exception perhaps ?
		if (other.isEmpty()) {
			return 0;
		}

		// no need to run the rest of the algorithm if this is empty.
		if (this.isEmpty()) {
			OrderedMULinkedList<T> copied = (filter == null) ? other.copy() : other.filteredCopy(filter);
			this.head = copied.head;
			this.tail = copied.tail;
			this.count = copied.count;
			return 0;
		}

		// create temporary nodes so we can shuffle things around later.
		Node newHead = null;
		Node newTail = null;
		int newCount = 0;
		Iterator<T> thisIterator = this.iterator();
		Iterator<T> otherIterator = other.iterator();

		// move to next if next is not null else it will be null and we end.
		T thisData = (thisIterator.hasNext()) ? thisIterator.next() : null;
		T otherData = (otherIterator.hasNext()) ? otherIterator.next() : null;
		while (thisData != null && otherData != null) {
			// if filter exists, test if otherData matches predicate.
			if (filter != null && !filter.test(otherData)) {
				otherData = (otherIterator.hasNext()) ? otherIterator.next() : null;
				continue;
			}
			T dataToAdd = null;

			// determine whether to add thisData or otherData or if they are equal,
			// replace thisData with otherData since otherData is the newer data.
			int comparison = thisData.compareTo(otherData);
			if (comparison < 0) {
				dataToAdd = thisData;
				thisData = (thisIterator.hasNext()) ? thisIterator.next() : null;
			} else if (comparison > 0) {
				dataToAdd = otherData;
				otherData = (otherIterator.hasNext()) ? otherIterator.next() : null;
			} else {
				// if they are equal, increment both iterators, and add to duplicate count.
				dataToAdd = otherData;
				duplicateCount++;
				thisData = (thisIterator.hasNext()) ? thisIterator.next() : null;
				otherData = (otherIterator.hasNext()) ? otherIterator.next() : null;
			}
			// link the new nodes
			Node newNode = new Node(dataToAdd);
			if (newHead == null) {
				newHead = newNode;
				newTail = newNode;
			} else {
				newTail.next = newNode;
				newTail = newNode;
			}
			newCount++;
		}
		// add remainder if this instance contains more nodes than other.
		while (thisData != null) {
			Node newNode = new Node(thisData);
			if (newHead == null) {
				newHead = newNode;
				newTail = newNode;
			} else {
				newTail.next = newNode;
				newTail = newNode;
			}
			newCount++;
			thisData = (thisIterator.hasNext()) ? thisIterator.next() : null;
		}
		// add remainder if this instance contains less nodes than other.
		while (otherData != null) {
			if (filter == null || filter.test(otherData)) {
				Node newNode = new Node(otherData);
				if (newHead == null) {
					newHead = newNode;
					newTail = newNode;
				} else {
					newTail.next = newNode;
					newTail = newNode;
				}
				newCount++;
			}
			otherData = otherIterator.hasNext() ? otherIterator.next() : null;
		}
		// replace this instance's head and count.
		this.head = newHead;
		this.tail = newTail;
		this.count = newCount;
		return duplicateCount;
	}

	/**
	 * Retrieves the head's data without removing it from the list.
	 *
	 * @return the data of the head or null if empty.
	 */
	public T peek() {
		return (count > 0) ? this.head.data : null;
	}

	/**
	 * Remove and return's the head of the list.
	 *
	 * @return the data of the head.
	 * @throws NoSuchElementException if the head is null or the list is empty.
	 */
	public T remove() {
		if (count == 0) {
			throw new NoSuchElementException();
		}
		// store head's data in temp to return later and set the new head as the old
		// head's pointer.
		T temp = head.data;
		this.head = head.next;
		if (this.head == null) {
			this.tail = null;
		}
		count--;
		return temp;
	}

	/**
	 * Remove a particular element
	 *
	 * @return true if element is in the list, otherwise false.
	 */
	public boolean remove(T element) {
		if (head == null)
			return false;
		int headComparison = head.data.compareTo(element);
		if (headComparison > 0)
			return false;
		Node dummy = new Node(null);
		dummy.next = head;
		Node current = dummy;
		Node next = dummy.next;
		while (next != null && next.data.compareTo(element) < 0) {
			current = next;
			next = next.next;
		}

		if (next != null && next.data.compareTo(element) == 0) {
			current.next = next.next;
			count--;
			head = dummy.next;

			if (next == tail) {
				tail = (current == dummy) ? null : current;
			}
			return true;
		}

		return false;
	}

	/**
	 * Remove and return the head of the list
	 *
	 * @return the data of the head (can be null if list is empty).
	 */
	public T poll() {
		try {
			return remove();
		} catch (NoSuchElementException e) {
			return null;
		}
	}

	/**
	 * Check if the linked list has any nodes.
	 *
	 * @return true when count is = 0, else false.
	 */
	@Override
	public boolean isEmpty() {
		return this.count == 0;
	}

	/**
	 * Return the size of the list (i.e. the number of elements/nodes)
	 *
	 * @return an integer value for the size of the linked list.
	 */
	@Override
	public int size() {
		return this.count;
	}

	/** Clear the nodes from the linked and start with a fresh one. */
	@Override
	public void clear() {
		head = null;
		tail = null;
		count = 0;
	}

	/**
	 * Returns our custom MULinkedList iterator.
	 *
	 * @return Iterator.
	 */
	@Override
	public Iterator<T> iterator() {
		return new MULinkedListIterator();
	}

	/** Private iterator class to implement the iterable interface. */
	private class MULinkedListIterator implements Iterator<T> {
		private Node current = head;
		private Node last = null;
		private boolean canRemove = false;

		/**
		 * Check if current is null since this implies that current.next is also null.
		 * This is similar
		 * to how the jdk's linked list iteration works.
		 *
		 * @return false if current is null to indicate we are done.
		 */
		@Override
		public boolean hasNext() {
			return current != null;
		}

		/**
		 * Increment the index by one.
		 *
		 * @return next element in list.
		 * @throws NoSuchElementException if hasNext() is false.
		 */
		@Override
		public T next() {
			if (!hasNext()) {
				throw new NoSuchElementException("No more elements in linked list.");
			}
			last = current;
			T data = current.data; // get the current's data before incrementing
			current = current.next; // increment current to it's next
			this.canRemove = true;
			return data; // output the original current's data.
		}

		/**
		 * Remove the next element in the iterator.
		 *
		 * @throws IllegalStateException if called before calling .next().
		 */
		@Override
		public void remove() {
			// found a use case in the remove method of MUHashTable<K, V> !
			if (!canRemove) {
				throw new IllegalStateException("next() must be called before remove");
			}

			if (last == head) {
				head = head.next;
				if (head == null) {
					tail = null;
				}
				count--;
				this.canRemove = false;
				last = null;
				return;
			}
			Node temp = head;
			while (temp != null && temp.next != last) {
				temp = temp.next;
			}

			if (temp != null) {
				temp.next = last.next;
				if (last == tail) {
					tail = temp;
				}
				count--;
			}
			this.canRemove = false;
			last = null;
		}
	}

	/**
	 * Represent the linked list as a string separating each node's data by the "\n"
	 * escape key.
	 *
	 * @return the data of the node separated by a new line.
	 */
	@Override
	public String toString() {
		return StreamSupport.stream(spliterator(), false)
				.map(String::valueOf)
				.collect(Collectors.joining("\n"));
	}

	/**
	 * creates a shallow copy of the current instance
	 *
	 * @return a copy of the current instance.
	 */
	public OrderedMULinkedList<T> copy() {
		OrderedMULinkedList<T> newList = new OrderedMULinkedList<>();
		if (this.isEmpty()) {
			return newList;
		}
		Node current = this.head;
		Node newTail = null;
		while (current != null) {
			Node newNode = new Node(current.data);
			if (newList.head == null) {
				newList.head = newNode;
				newTail = newNode;
			} else {
				newTail.next = newNode;
				newTail = newNode;
			}
			newList.count++;
			current = current.next;
		}
		newList.tail = newTail;
		return newList;
	}

	/**
	 * Creates a copy of the current instance with a filter on which nodes are
	 * copied.
	 *
	 * @param filter Predicate<T> a lambda that returns a bool. (Specifically for
	 *               this program we will
	 *               pass FinanceRecord::isValid())
	 * @return copy of this instance containing only the data satisfying the filter.
	 */
	public OrderedMULinkedList<T> filteredCopy(Predicate<T> filter) {
		OrderedMULinkedList<T> newList = new OrderedMULinkedList<>();
		if (this.isEmpty() || filter == null) {
			return this.copy();
		}
		Node current = this.head;
		Node newTail = null;
		while (current != null) {
			// this shares the same logic as the merge function.
			if (filter.test(current.data)) {
				Node newNode = new Node(current.data);
				if (newList.head == null) {
					newList.head = newNode;
					newTail = newNode;
				} else {
					newTail.next = newNode;
					newTail = newNode;
				}
				newList.count++;
			}
			current = current.next;
		}
		newList.tail = newTail;
		return newList;
	}

	/** Check if the list is sorted. **FOR TESTING** */
	public boolean isSorted() {
		if (head == null || head.next == null) {
			return true;
		}

		Node current = head;
		while (current.next != null) {
			if (current.data.compareTo(current.next.data) > 0) {
				return false;
			}
			current = current.next;
		}
		return true;
	}

	/**
	 * Return a stream over the elements of the list.
	 *
	 * @return instance of {@link Stream}
	 */
	public Stream<T> stream() {
		// implementing the iterable interface gives spliterator() for free.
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
}
