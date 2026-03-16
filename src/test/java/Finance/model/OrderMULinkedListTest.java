package Finance.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import Finance.model.structure.OrderedMULinkedList;
import java.util.NoSuchElementException;
import java.util.Iterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Ordered MU Linked List Testing")
public class OrderMULinkedListTest {

	@Nested
	@DisplayName("Constructor Tests")
	class ConstructorTests {

		@Test
		@DisplayName("Default Constructor Creates Empty LinkedList")
		void defaultConstructorTest() {
			OrderedMULinkedList<Integer> linkedList = new OrderedMULinkedList<>();
			assertEquals(0, linkedList.size());
			assertTrue(linkedList.isEmpty());
		}
	}

	@Nested
	@DisplayName("Insertion Tests")
	class InsertionTests {

		private OrderedMULinkedList<Integer> intList;

		@BeforeEach
		void createNewList() {
			intList = new OrderedMULinkedList<Integer>();
		}

		@Test
		@DisplayName("Test insertion on empty list")
		void insertToEmptyList() {
			Integer one = 1;
			intList.insert(one);
			int expected = 1;
			int actual = intList.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Test insertion on non empty list")
		void insertToNonemptyList() {
			Integer one = 1;
			Integer two = 2;
			intList.insert(one);
			intList.insert(two);
			int expected = 2;
			int actual = intList.size();
			assertEquals(expected, actual);
		}
	}

	@Nested
	@DisplayName("Remove/peek/poll tests")
	class RemoveAndPollTests {

		private OrderedMULinkedList<Integer> list;

		@BeforeEach
		void setup() {
			list = new OrderedMULinkedList<Integer>();
		}

		@Test
		@DisplayName("Peek returns head without removing")
		void peekReturnsHead() {
			list.insert(1);
			list.insert(2);
			list.insert(3);
			int expectedInt = 1;
			int expectedSize = 3;
			assertEquals(expectedInt, list.peek());
			assertEquals(expectedSize, list.size());
		}

		@Test
		@DisplayName("Peek in empty list is null")
		void peekOnEmptyReturnsNull() {
			assertNull(list.peek());
		}

		@Test
		@DisplayName("Remove returns and removes head")
		void removeReturnsAndRemovesFromList() {
			list.insert(1);
			list.insert(2);
			list.insert(3);

			int expectedInt = 1;
			int expectedSize = 2;
			int expectedNewHead = 2;
			assertEquals(expectedInt, list.remove());
			assertEquals(expectedSize, list.size());
			assertEquals(expectedNewHead, list.peek());
		}

		@Test
		@DisplayName("Remove from empty list throws exception")
		void emptyRemoveThrowsException() {
			assertThrows(NoSuchElementException.class, list::remove);
		}

		@Test
		@DisplayName("Poll in empty returns null")
		void pollOnEmptyReturnsNull() {
			assertNull(list.poll());
		}

		@Test
		@DisplayName("Poll returns and removes")
		void pollReturnsAndRemoves() {
			list.insert(1);
			list.insert(2);
			list.insert(3);

			int expectedInt = 1;
			int expectedSize = 2;
			int expectedNewHead = 2;
			assertEquals(expectedInt, list.poll());
			assertEquals(expectedSize, list.size());
			assertEquals(expectedNewHead, list.peek());
		}

		@Test
		@DisplayName("Clear make list empty")
		void clearMakesEmptyList() {
			list.insert(1);
			list.insert(2);
			list.insert(3);
			int expectedSize = 3;
			assertEquals(expectedSize, list.size());
			list.clear();
			int newExpectedSize = 0;
			assertEquals(newExpectedSize, list.size());
			assertNull(list.peek());
		}

		@Test
		@DisplayName("Remove specific element returns boolean")
		void removeSpecifiedElementReturnsBoolean() {
			list.insert(1);
			list.insert(2);
			list.insert(3);
			list.insert(1);
			assertTrue(list.remove(1));
			assertTrue(list.remove(2));
		}

		@Test
		@DisplayName("Remove specific element reduces size")
		void removeSpecifiedElementHasAccurateSize() {
			list.insert(1);
			list.insert(2);
			list.insert(3);
			list.remove(1);
			int expected = 2;
			int actual = list.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Remove specific element retains order")
		void removeSpecifiedElementKeepsOrder() {
			list.insert(1);
			list.insert(2);
			list.insert(3);
			list.insert(4);
			assertTrue(list.remove(2));
			Iterator<Integer> iterator = list.iterator();
			int i = 0;
			int[] expected = { 1, 3, 4 };
			while (iterator.hasNext()) {
				int actual = iterator.next();
				assertEquals(expected[i], actual);
				i++;
			}
		}
	}

	@Nested
	@DisplayName("Merge Tests")
	class MergeTests {

		@Test
		@DisplayName("Merge duplicates returns number of duplicates")
		void testMergeReturnsDuplicateCounts() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<Integer>();
			list1.insert(1);
			list1.insert(2);
			list1.insert(3);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<Integer>();
			list2.insert(1);
			list2.insert(2);
			list2.insert(3);
			int actual = list1.merge(list2, null);
			int expected = 3;
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Merge two non-empty lists without filter")
		void testMergeBasic() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			list1.insert(1);
			list1.insert(5);
			list1.insert(9);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			list2.insert(2);
			list2.insert(4);
			list2.insert(6);
			int duplicates = list1.merge(list2, null);
			assertEquals(0, duplicates);
			assertEquals(6, list1.size());
			assertTrue(list1.isSorted());
			Integer[] expected = { 1, 2, 4, 5, 6, 9 };
			int i = 0;
			for (Integer val : list1) {
				assertEquals(expected[i++], val);
			}
		}

		@Test
		@DisplayName("Merge with duplicates")
		void testMergeWithDuplicates() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			list1.insert(1);
			list1.insert(3);
			list1.insert(5);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			list2.insert(3);
			list2.insert(5);
			list2.insert(7);
			int duplicates = list1.merge(list2, null);
			assertEquals(2, duplicates, "should have 2 duplicats");
			assertEquals(4, list1.size(), "duplicates should be replaced");
			assertTrue(list1.isSorted());
			Integer[] expected = { 1, 3, 5, 7 };
			int i = 0;
			for (Integer val : list1) {
				assertEquals(expected[i++], val);
			}
		}

		@Test
		@DisplayName("Merge empty list into non-empty")
		void testMergeEmptyIntoNonEmpty() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			list1.insert(1);
			list1.insert(2);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			int duplicates = list1.merge(list2, null);
			assertEquals(0, duplicates);
			assertEquals(2, list1.size());
			assertTrue(list1.isSorted());
		}

		@Test
		@DisplayName("Merge into empty list")
		void testMergeIntoEmpty() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			list2.insert(1);
			list2.insert(2);
			list2.insert(3);
			int duplicates = list1.merge(list2, null);
			assertEquals(0, duplicates);
			assertEquals(3, list1.size());
			assertTrue(list1.isSorted());
			Integer[] expected = { 1, 2, 3 };
			int i = 0;
			for (Integer val : list1) {
				assertEquals(expected[i++], val);
			}
		}

		@Test
		@DisplayName("Merge with filter - keep only even numbers")
		void testMergeWithFilter() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			list1.insert(1);
			list1.insert(3);
			list1.insert(5);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			list2.insert(2);
			list2.insert(4);
			list2.insert(6);
			list2.insert(7);
			// how nice is this!! only merge even numbers.
			int duplicates = list1.merge(list2, n -> n % 2 == 0);
			assertEquals(0, duplicates);
			assertEquals(6, list1.size(), "Should have original 3 + 3 even numbers");
			assertTrue(list1.isSorted());
			Integer[] expected = { 1, 2, 3, 4, 5, 6 };
			int i = 0;
			for (Integer val : list1) {
				assertEquals(expected[i++], val);
			}
		}

		@Test
		@DisplayName("Merge with filter - filter all elements")
		void testMergeWithFilterAll() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			list1.insert(1);
			list1.insert(2);
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			list2.insert(3);
			list2.insert(4);
			int duplicates = list1.merge(list2, n -> false);
			assertEquals(0, duplicates);
			assertEquals(2, list1.size(), "Should only have original elements");
		}

		@Test
		@DisplayName("Merge large lists")
		void testMergeLargeLists() {
			OrderedMULinkedList<Integer> list1 = new OrderedMULinkedList<>();
			OrderedMULinkedList<Integer> list2 = new OrderedMULinkedList<>();
			for (int i = 0; i < 1000; i += 2) {
				list1.insert(i);
			}
			for (int i = 1; i < 1000; i += 2) {
				list2.insert(i);
			}
			list1.merge(list2, null);
			assertEquals(1000, list1.size());
			assertTrue(list1.isSorted());
		}
	}
}
