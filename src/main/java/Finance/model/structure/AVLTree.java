package Finance.model.structure;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Custom AVLTree implementation.
 *
 * The insipiration for the recursive insert, contains, remove, etc methods are
 * from the class book in the AVLTree section. However, this is a simpler (not
 * necessarily better) implementation in that it balances during insertion
 * rather than after or from a separate method call.
 *
 */
public class AVLTree<T extends Comparable<T>> implements Iterable<T>, FinanceCollection<T> {

	private static final int LEFT_HEAVY = -1;
	private static final int BALANCED = 0;
	private static final int RIGHT_HEAVY = 1;

	private class Node {

		T data;
		Node left;
		Node right;
		int height;

		Node(T data) {
			this.data = data;
			this.left = null;
			this.right = null;
			this.height = 1;
		}
	}

	private Node root;
	private int count;

	/**
	 * Default constructor. Sets root to null and count to 0.
	 */
	public AVLTree() {
		this.root = null;
		this.count = 0;
	}

	/**
	 * Constructor to pass in the root.
	 * 
	 * @param data data that will be stored inside of node and the initial root of
	 *             the tree.
	 */
	public AVLTree(T data) {
		this.root = new Node(data);
		this.count = 1;
	}

	/**
	 * Insert data into the tree.
	 *
	 * @param data the data to be inserted.
	 */
	public void insert(T data) {
		if (data == null) {
			return;
		}
		this.root = insertRecursiveHelper(this.root, data);
	}

	/**
	 * Recursive helper method for the insertion method.
	 * 
	 * @param node initial node is the root
	 * @param data the data to be inserted.
	 * @return Node a new node that is the new root
	 */
	private Node insertRecursiveHelper(Node node, T data) {
		if (node == null) {
			count++;
			return new Node(data);
		}
		int comparison = data.compareTo(node.data);
		if (comparison < 0) {
			node.left = insertRecursiveHelper(node.left, data);
		} else if (comparison > 0) {
			node.right = insertRecursiveHelper(node.right, data);
		} else {
			node.data = data;
			return node;
		}

		node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
		int balance = getBalance(node);
		if (balance > RIGHT_HEAVY && node.left != null && data.compareTo(node.left.data) < 0) {
			return rotateRight(node);
		}
		if (balance < LEFT_HEAVY && node.right != null && data.compareTo(node.right.data) > 0) {
			return rotateLeft(node);
		}
		if (balance > RIGHT_HEAVY && node.left != null && data.compareTo(node.left.data) > 0) {
			node.left = rotateLeft(node.left);
			return rotateRight(node);
		}
		if (balance < LEFT_HEAVY && node.right != null && data.compareTo(node.right.data) < 0) {
			node.right = rotateRight(node.right);
			return rotateLeft(node);
		}

		return node;
	}

	/**
	 * Remove a piece of data from the tree.
	 *
	 * @param data the data to be removed.
	 * @return true if the tree contains the data and is removed.
	 */
	public boolean remove(T data) {
		if (data == null || !contains(data)) {
			return false;
		}
		this.root = removeRecursiveHelper(this.root, data);
		return true;
	}

	/**
	 * Recursive helper method for the remove method
	 * 
	 * @param node
	 * @param data
	 */
	private Node removeRecursiveHelper(Node node, T data) {
		if (node == null) {
			return null;
		}

		int comparison = data.compareTo(node.data);

		if (comparison < 0) {
			node.left = removeRecursiveHelper(node.left, data);
		} else if (comparison > 0) {
			node.right = removeRecursiveHelper(node.right, data);
		} else {
			this.count--;

			if (node.left == null) {
				return node.right;
			} else if (node.right == null) {
				return node.left;
			}

			Node successor = findMin(node.right);
			node.data = successor.data;
			this.count++;
			node.right = removeRecursiveHelper(node.right, successor.data);
		}

		node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
		int balance = getBalance(node);
		if (balance > RIGHT_HEAVY && getBalance(node.left) >= BALANCED) {
			return rotateRight(node);
		}
		if (balance > RIGHT_HEAVY && getBalance(node.left) < BALANCED) {
			node.left = rotateLeft(node.left);
			return rotateRight(node);
		}
		if (balance < LEFT_HEAVY && getBalance(node.right) <= BALANCED) {
			return rotateLeft(node);
		}
		if (balance < LEFT_HEAVY && getBalance(node.right) > BALANCED) {
			node.right = rotateRight(node.right);
			return rotateLeft(node);
		}

		return node;
	}

	/**
	 * Find the minumum element of a subtree
	 * 
	 * @param node the root of the sub tree.
	 * @return the node which is the minimum of the subtree.
	 */
	private Node findMin(Node node) {
		while (node.left != null) {
			node = node.left;
		}
		return node;
	}

	/**
	 * Get the balance of a particular node in the tree.
	 * 
	 * @param node
	 * @return the balance of the tree.
	 */
	private int getBalance(Node node) {
		return (node == null) ? 0 : getHeight(node.left) - getHeight(node.right);
	}

	/**
	 * Check if tree contains a particular element.
	 * 
	 * @param data the element to check
	 * @return true if element is contained within the tree.
	 */
	@Override
	public boolean contains(T data) {
		return containsRecursiveHelper(this.root, data);
	}

	/**
	 * Recursive helper for contains method
	 * 
	 * @param node
	 * @param data
	 * @return true if data is found within tree.
	 */
	private boolean containsRecursiveHelper(Node node, T data) {
		if (node == null) {
			return false;
		}
		int comparison = data.compareTo(node.data);
		if (comparison < 0) {
			return containsRecursiveHelper(node.left, data);
		} else if (comparison > 0) {
			return containsRecursiveHelper(node.right, data);
		} else {
			return true;
		}
	}

	/**
	 * Get a particular element of the tree by passing an index.
	 * 
	 * @param index
	 * @return an element of the tree.
	 */
	public T get(int index) {
		if (index < 0 || index >= count) {
			throw new IndexOutOfBoundsException("Index: " + index + " and size: " + count);
		}
		return getRecursiveHelper(this.root, new AtomicInteger(0), index);
	}

	/**
	 * Recursive helper for the get method
	 * 
	 * @param node
	 * @param currentIndex
	 * @param targetIndex
	 * @return element of the tree.
	 */
	private T getRecursiveHelper(Node node, AtomicInteger currentIndex, int targetIndex) {
		// the reason the currentIndex param is an atomic int is so that it gets stored
		// on the heap rather than the stack so that when we pass it into each recursive
		// method call it persists on the heap rather than being freed from the stack
		// once the call is complete.
		//
		// The solution to this problem was found at
		// https://towardsdev.com/how-recursive-methods-in-java-pass-variables-cb3c0cc63531
		// However, their solution was to use an array, but I chose to use an
		// AtomicInteger as I think its a little more clear than an array here,
		// and all we're doing is simulating a pass by reference in java.
		if (node == null) {
			return null;
		}

		T result = getRecursiveHelper(node.left, currentIndex, targetIndex);
		if (result != null) {
			return result;
		}

		if (currentIndex.get() == targetIndex) {
			return node.data;
		}

		currentIndex.incrementAndGet();
		return getRecursiveHelper(node.right, currentIndex, targetIndex);
	}

	/**
	 * @return the amount of elements in the tree.
	 */
	@Override
	public int size() {
		return this.count;
	}

	/**
	 * Check if the tree is empty or not
	 * 
	 * @return true if count > 0
	 */
	@Override
	public boolean isEmpty() {
		return this.count == 0;
	}

	/**
	 * Remove all elements from the tree.
	 */
	@Override
	public void clear() {
		this.root = null;
		this.count = 0;
	}

	/**
	 * Get the height of a particular node.
	 * 
	 * @param node
	 * @return the height of the passed node
	 */
	public int getHeight(Node node) {
		return (node == null) ? 0 : node.height;
	}

	/**
	 * Get the height of the tree
	 * 
	 * @return the height of the root node/ whole tree.
	 */
	public int height() {
		return getHeight(this.root);
	}

	/**
	 * Rotate a subtree once to the right
	 *
	 * @param y the intial root of the subtree
	 * @return the new root of the subtree.
	 */
	private Node rotateRight(Node y) {
		Node x = y.left;
		Node z = x.right;
		x.right = y;
		y.left = z;
		y.height = updateHeight(y);
		x.height = updateHeight(x);
		return x;
	}

	/**
	 * Rotate a subtree once to the left.
	 * 
	 * @param x the initial root of the subtree
	 * @return the new root of the tree.
	 */
	private Node rotateLeft(Node x) {
		Node y = x.right;
		Node z = y.left;
		y.left = x;
		x.right = z;
		x.height = updateHeight(x);
		y.height = updateHeight(y);
		return y;
	}

	/**
	 * update height the height of a node.
	 * 
	 * @param node
	 * @return the new height of the node.
	 */
	private int updateHeight(Node node) {
		return 1 + Math.max(getHeight(node.left), getHeight(node.right));
	}

	/**
	 * Merge two trees without any filter.
	 * 
	 * @param other another instance of AVLTree.
	 * @return this merged with the passed instance of other.
	 */
	public AVLTree<T> merge(AVLTree<T> other) {
		if (other == null || other.isEmpty()) {
			return this.copy();
		}

		if (this.isEmpty()) {
			return other.copy();
		}

		AVLTree<T> result = new AVLTree<>();
		MUArray<T> thisArray = this.inOrderTraversal();
		MUArray<T> otherArray = other.inOrderTraversal();

		int i = 0;
		int j = 0;

		while (i < thisArray.size() && j < otherArray.size()) {
			T thisElement = thisArray.get(i);
			T otherElement = otherArray.get(j);
			int comparison = thisElement.compareTo(otherElement);

			if (comparison < 0) {
				result.insert(thisElement);
				i++;
			} else if (comparison > 0) {
				result.insert(otherElement);
				j++;
			} else {
				// other since newer data
				result.insert(otherElement);
				i++;
				j++;
			}
		}

		// dump remainder of the larger tree into result.
		while (i < thisArray.size()) {
			result.insert(thisArray.get(i++));
		}
		while (j < otherArray.size()) {
			result.insert(otherArray.get(j++));
		}
		return result;
	}

	/**
	 * Merge with a filter.
	 *
	 * @param other  another instance of AVLTree
	 * @param filter predicate that that determines which elements to include in the
	 *               merge.
	 */
	public AVLTree<T> merge(AVLTree<T> other, Predicate<T> filter) {
		if (filter == null) {
			return merge(other);
		}

		AVLTree<T> result = new AVLTree<>();
		for (T element : this) {
			if (filter.test(element)) {
				result.insert(element);
			}
		}
		if (other != null) {
			for (T element : other) {
				if (filter.test(element)) {
					result.insert(element);
				}
			}
		}
		return result;
	}

	public AVLTree<T> copy() {
		AVLTree<T> newTree = new AVLTree<>();
		for (T element : this) {
			newTree.insert(element);
		}
		return newTree;
	}

	public AVLTree<T> filteredCopy(Predicate<T> filter) {
		AVLTree<T> newTree = new AVLTree<>();
		if (filter == null) {
			return this.copy();
		}
		for (T element : this) {
			if (filter.test(element)) {
				newTree.insert(element);
			}
		}
		return newTree;
	}

	/**
	 * Return the inorder traversal of the avl tree in the form of an MUArray
	 *
	 * @return MUArray<T>
	 */
	public MUArray<T> inOrderTraversal() {
		System.out.println(this.count);
		MUArray<T> array = new MUArray<>(this.count);
		inOrderTraverse(this.root, array);
		return array;
	}

	/**
	 * Recursive helper to the inOrderTraversal method
	 * 
	 * @param node
	 * @param array the array to store the traversal in.
	 */
	private void inOrderTraverse(Node node, MUArray<T> array) {
		if (node == null) {
			return;
		}
		inOrderTraverse(node.left, array);
		array.add(node.data);
		inOrderTraverse(node.right, array);
	}

	/**
	 * Wrapper for the preorder traversal
	 * 
	 * @return MUArray<T> of the traversal sequence.
	 */
	public MUArray<T> preOrderTraversal() {
		MUArray<T> result = new MUArray<>(this.count);
		preOrderRecursiveHelper(this.root, result);
		return result;
	}

	/**
	 * Recursive helper method for the preorder traversal.
	 * 
	 * @param node
	 * @param result the array to store the traversal sequence in.
	 */
	private void preOrderRecursiveHelper(Node node, MUArray<T> result) {
		if (node == null) {
			return;
		}
		result.add(node.data);
		preOrderRecursiveHelper(node.left, result);
		preOrderRecursiveHelper(node.right, result);
	}

	/**
	 * Wrapper for the post order traversal
	 * 
	 * @return MUArray<T> of the traversal sequence.
	 */
	public MUArray<T> postOrderTraversal() {
		MUArray<T> result = new MUArray<>(this.count);
		postOrderRecursiveHelper(this.root, result);
		return result;
	}

	/**
	 * Recursive helper method for the post order traversal.
	 * 
	 * @param node
	 * @param result the array to store the traversal sequence in.
	 */
	private void postOrderRecursiveHelper(Node node, MUArray<T> result) {
		if (node == null) {
			return;
		}
		postOrderRecursiveHelper(node.left, result);
		postOrderRecursiveHelper(node.right, result);
		result.add(node.data);
	}

	/**
	 * Get an iterator for the current instance of AVLTree
	 * 
	 * @return Iterator<T> that iterates through this instance of AVLTree
	 */
	@Override
	public Iterator<T> iterator() {
		return new AVLTreeIterator();
	}

	/**
	 * Private iterator class in order to implement the iterable interface
	 */
	private class AVLTreeIterator implements Iterator<T> {

		private MUArray<T> elements;
		private int currentIndex;

		AVLTreeIterator() {
			this.elements = inOrderTraversal();
			this.currentIndex = 0;
		}

		@Override
		public boolean hasNext() {
			return currentIndex < elements.size();
		}

		@Override
		public T next() {
			if (!hasNext()) {
				throw new NoSuchElementException("No more elements in tree.");
			}
			return elements.get(currentIndex++);
		}

		@Override
		public void remove() {
			throw new UnsupportedOperationException("Remove currently not supported");
		}
	}

	/**
	 * Get a stream of the data inside of the current instance of AVLTree
	 * 
	 * @return Stream<T>
	 */
	public Stream<T> stream() {
		return StreamSupport.stream(spliterator(), false);
	}
}
