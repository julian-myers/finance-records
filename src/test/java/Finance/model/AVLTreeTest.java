package Finance.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import Finance.model.structure.AVLTree;
import Finance.model.structure.MUArray;

public class AVLTreeTest {

	private AVLTree<Integer> tree;

	@BeforeEach
	void setup() {
		tree = new AVLTree<>();
	}

	@Nested
	@DisplayName("Basic Operations")
	class BasicOperationsTests {

		@Test
		@DisplayName("New tree should be empty")
		void testNewTreeIsEmpty() {
			assertTrue(tree.isEmpty());
			assertEquals(0, tree.size());
		}

		@Test
		@DisplayName("Insert single element")
		void testInsertSingleElement() {
			tree.insert(50);
			assertFalse(tree.isEmpty());
			assertEquals(1, tree.size());
			assertTrue(tree.contains(50));
		}

		@Test
		@DisplayName("Insert multiple elements")
		void testInsertMultipleElements() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);

			assertEquals(5, tree.size());
			assertTrue(tree.contains(50));
			assertTrue(tree.contains(30));
			assertTrue(tree.contains(70));
			assertTrue(tree.contains(20));
			assertTrue(tree.contains(40));
		}

		@Test
		@DisplayName("Insert null should be ignored")
		void testInsertNull() {
			tree.insert(null);
			assertTrue(tree.isEmpty());
			assertEquals(0, tree.size());
		}

		@Test
		@DisplayName("Insert duplicate updates value")
		void testInsertDuplicate() {
			tree.insert(50);
			tree.insert(50);
			assertEquals(1, tree.size());
			assertTrue(tree.contains(50));
		}

		@Test
		@DisplayName("Contains returns false for non-existent element")
		void testContainsNonExistent() {
			tree.insert(50);
			assertFalse(tree.contains(100));
		}

		@Test
		@DisplayName("Clear empties the tree")
		void testClear() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.clear();

			assertTrue(tree.isEmpty());
			assertEquals(0, tree.size());
		}
	}

	@Nested
	@DisplayName("Removal Tests")
	class RemovalTests {

		@Test
		@DisplayName("Remove from empty tree")
		void testRemoveFromEmptyTree() {
			assertFalse(tree.remove(50));
			assertEquals(0, tree.size());
		}

		@Test
		@DisplayName("Remove non-existent element")
		void testRemoveNonExistent() {
			tree.insert(50);
			assertFalse(tree.remove(100));
			assertEquals(1, tree.size());
		}

		@Test
		@DisplayName("Remove leaf node")
		void testRemoveLeaf() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			assertTrue(tree.remove(30));
			assertEquals(2, tree.size());
			assertFalse(tree.contains(30));
		}

		@Test
		@DisplayName("Remove node with one child")
		void testRemoveNodeWithOneChild() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(20);

			assertTrue(tree.remove(30));
			assertEquals(2, tree.size());
			assertTrue(tree.contains(50));
			assertTrue(tree.contains(20));
			assertFalse(tree.contains(30));
		}

		@Test
		@DisplayName("Remove node with two children")
		void testRemoveNodeWithTwoChildren() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);

			assertTrue(tree.remove(30));
			assertEquals(4, tree.size());
			assertFalse(tree.contains(30));
			assertTrue(tree.contains(50));
			assertTrue(tree.contains(70));
			assertTrue(tree.contains(20));
			assertTrue(tree.contains(40));
		}

		@Test
		@DisplayName("Remove root node")
		void testRemoveRoot() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			assertTrue(tree.remove(50));
			assertEquals(2, tree.size());
			assertFalse(tree.contains(50));
		}

		@Test
		@DisplayName("Remove all elements one by one")
		void testRemoveAllElements() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);

			assertTrue(tree.remove(20));
			assertEquals(4, tree.size());

			assertTrue(tree.remove(40));
			assertEquals(3, tree.size());

			assertTrue(tree.remove(30));
			assertEquals(2, tree.size());

			assertTrue(tree.remove(70));
			assertEquals(1, tree.size());

			assertTrue(tree.remove(50));
			assertEquals(0, tree.size());
			assertTrue(tree.isEmpty());
		}

		@Test
		@DisplayName("Count stays positive after multiple removals")
		void testCountStaysPositive() {
			// Insert elements
			for (int i = 1; i <= 20; i++) {
				tree.insert(i);
			}
			assertEquals(20, tree.size());

			for (int i = 5; i <= 15; i++) {
				tree.remove(i);
			}

			int remainingCount = tree.size();
			assertTrue(remainingCount > 0, "Count went negative!");
			assertEquals(9, remainingCount);
		}

		@Test
		@DisplayName("Remove null returns false")
		void testRemoveNull() {
			tree.insert(50);
			assertFalse(tree.remove(null));
			assertEquals(1, tree.size());
		}
	}

	@Nested
	@DisplayName("Traversal Tests")
	class TraversalTests {

		@Test
		@DisplayName("In-order traversal returns sorted array")
		void testInOrderTraversal() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);
			tree.insert(60);
			tree.insert(80);

			MUArray<Integer> result = tree.inOrderTraversal();
			assertEquals(7, result.size());

			assertEquals(20, result.get(0));
			assertEquals(30, result.get(1));
			assertEquals(40, result.get(2));
			assertEquals(50, result.get(3));
			assertEquals(60, result.get(4));
			assertEquals(70, result.get(5));
			assertEquals(80, result.get(6));
		}

		@Test
		@DisplayName("Pre-order traversal works correctly")
		void testPreOrderTraversal() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			MUArray<Integer> result = tree.preOrderTraversal();
			assertEquals(3, result.size());

			assertEquals(50, result.get(0));
			assertTrue(result.get(1) == 30 || result.get(1) == 70);
		}

		@Test
		@DisplayName("Post-order traversal works correctly")
		void testPostOrderTraversal() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			MUArray<Integer> result = tree.postOrderTraversal();
			assertEquals(3, result.size());

			assertEquals(50, result.get(2));
		}

		@Test
		@DisplayName("Traversal on empty tree returns empty array")
		void testTraversalOnEmptyTree() {
			MUArray<Integer> inOrder = tree.inOrderTraversal();
			MUArray<Integer> preOrder = tree.preOrderTraversal();
			MUArray<Integer> postOrder = tree.postOrderTraversal();

			assertTrue(inOrder.isEmpty());
			assertTrue(preOrder.isEmpty());
			assertTrue(postOrder.isEmpty());
		}

		@Test
		@DisplayName("Traversal after removals doesn't crash")
		void testTraversalAfterRemovals() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.remove(50);
			tree.remove(30);
			tree.remove(70);

			assertDoesNotThrow(() -> {
				MUArray<Integer> result = tree.inOrderTraversal();
				assertTrue(result.isEmpty());
			});
		}
	}

	@Nested
	@DisplayName("Iterator Tests")
	class IteratorTests {

		@Test
		@DisplayName("Iterator on empty tree")
		void testIteratorOnEmptyTree() {
			Iterator<Integer> it = tree.iterator();
			assertFalse(it.hasNext());
		}

		@Test
		@DisplayName("Iterator traverses in sorted order")
		void testIteratorSortedOrder() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);

			MUArray<Integer> result = new MUArray<>();
			for (Integer value : tree) {
				result.add(value);
			}

			assertEquals(5, result.size());
			// Should be sorted
			assertEquals(20, result.get(0));
			assertEquals(30, result.get(1));
			assertEquals(40, result.get(2));
			assertEquals(50, result.get(3));
			assertEquals(70, result.get(4));
		}

		@Test
		@DisplayName("Iterator.next() throws when no more elements")
		void testIteratorNextThrows() {
			tree.insert(50);
			Iterator<Integer> it = tree.iterator();

			assertTrue(it.hasNext());
			assertEquals(50, it.next());
			assertFalse(it.hasNext());

			assertThrows(NoSuchElementException.class, () -> it.next());
		}

		@Test
		@DisplayName("Iterator.remove() is unsupported")
		void testIteratorRemoveUnsupported() {
			tree.insert(50);
			Iterator<Integer> it = tree.iterator();
			it.next();

			assertThrows(UnsupportedOperationException.class, () -> it.remove());
		}

		@Test
		@DisplayName("Multiple iterators work independently")
		void testMultipleIterators() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			Iterator<Integer> it1 = tree.iterator();
			Iterator<Integer> it2 = tree.iterator();

			assertTrue(it1.hasNext());
			assertTrue(it2.hasNext());

			assertEquals(it1.next(), it2.next());
		}
	}

	@Nested
	@DisplayName("Get Method Tests")
	class GetMethodTests {

		@Test
		@DisplayName("Get element at valid index")
		void testGetValidIndex() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);
			tree.insert(20);
			tree.insert(40);

			// In-order: 20, 30, 40, 50, 70
			assertEquals(20, tree.get(0));
			assertEquals(30, tree.get(1));
			assertEquals(40, tree.get(2));
			assertEquals(50, tree.get(3));
			assertEquals(70, tree.get(4));
		}

		@Test
		@DisplayName("Get throws on negative index")
		void testGetNegativeIndex() {
			tree.insert(50);
			assertThrows(IndexOutOfBoundsException.class, () -> tree.get(-1));
		}

		@Test
		@DisplayName("Get throws on index >= size")
		void testGetIndexTooLarge() {
			tree.insert(50);
			assertThrows(IndexOutOfBoundsException.class, () -> tree.get(1));
		}

		@Test
		@DisplayName("Get on empty tree throws")
		void testGetOnEmptyTree() {
			assertThrows(IndexOutOfBoundsException.class, () -> tree.get(0));
		}
	}

	@Nested
	@DisplayName("Merge Tests")
	class MergeTests {

		@Test
		@DisplayName("Merge two non-empty trees")
		void testMergeTwoTrees() {
			tree.insert(50);
			tree.insert(30);
			tree.insert(70);

			AVLTree<Integer> other = new AVLTree<>();
			other.insert(40);
			other.insert(60);

			AVLTree<Integer> merged = tree.merge(other);

			assertEquals(5, merged.size());
			assertTrue(merged.contains(30));
			assertTrue(merged.contains(40));
			assertTrue(merged.contains(50));
			assertTrue(merged.contains(60));
			assertTrue(merged.contains(70));
		}

		@Test
		@DisplayName("Merge with empty tree")
		void testMergeWithEmptyTree() {
			tree.insert(50);
			AVLTree<Integer> other = new AVLTree<>();

			AVLTree<Integer> merged = tree.merge(other);
			assertEquals(1, merged.size());
			assertTrue(merged.contains(50));
		}

		@Test
		@DisplayName("Merge with null tree")
		void testMergeWithNull() {
			tree.insert(50);
			AVLTree<Integer> merged = tree.merge(null);

			assertEquals(1, merged.size());
			assertTrue(merged.contains(50));
		}

		@Test
		@DisplayName("Merge with duplicates updates values")
		void testMergeWithDuplicates() {
			tree.insert(50);
			tree.insert(30);

			AVLTree<Integer> other = new AVLTree<>();
			other.insert(50);
			other.insert(70);

			AVLTree<Integer> merged = tree.merge(other);

			assertEquals(3, merged.size());
			assertTrue(merged.contains(30));
			assertTrue(merged.contains(50));
			assertTrue(merged.contains(70));
		}

		@Test
		@DisplayName("Merge with filter")
		void testMergeWithFilter() {
			tree.insert(10);
			tree.insert(20);
			tree.insert(30);

			AVLTree<Integer> other = new AVLTree<>();
			other.insert(15);
			other.insert(25);
			other.insert(35);

			// Only merge even numbers
			AVLTree<Integer> merged = tree.merge(other, n -> n % 2 == 0);

			assertEquals(3, merged.size());
			assertTrue(merged.contains(10));
			assertTrue(merged.contains(20));
			assertTrue(merged.contains(30));
		}
	}
}
