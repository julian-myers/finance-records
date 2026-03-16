package Finance.model;

import static org.junit.jupiter.api.Assertions.*;

import Finance.model.structure.MUArray;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("MUArray Test")
class MUArrayTest {

	@Nested
	@DisplayName("Constructor Tests")
	class ConstructorTests {

		@Test
		@DisplayName("Default Constructor creates empty array")
		void testDefaultConstructor() {
			MUArray<String> array = new MUArray<>();
			assertEquals(0, array.size());
			assertTrue(array.isEmpty());
		}

		@Test
		@DisplayName("Constructor with initial size creates empty array")
		void testConstructorWithInitialSize() {
			MUArray<Object> array = new MUArray<>(20);
			assertEquals(0, array.size());
			assertTrue(array.isEmpty());
		}

		@Test
		@DisplayName("Constructor with negative size throws exception")
		void testConstructorNegativeSize() {
			assertThrows(
					IllegalArgumentException.class,
					() -> {
						new MUArray<String>(-1);
					});
		}

		@Test
		@DisplayName("Constructor with varargs creates array with elements")
		void testConstructorWithVarargs() {
			MUArray<String> array = new MUArray<>("a", "b", "c");
			assertEquals(3, array.size());
			assertEquals("a", array.get(0));
			assertEquals("b", array.get(1));
			assertEquals("c", array.get(2));
		}

		@Test
		@DisplayName("Copy constructor creates independent copy")
		void testCopyConstructor() {
			MUArray<Integer> original = new MUArray<>();
			original.add(1, 2, 3);

			MUArray<Integer> copy = new MUArray<>(original);

			assertEquals(original.size(), copy.size());
			assertEquals(original.get(0), copy.get(0));

			copy.add(4);
			assertNotEquals(original.size(), copy.size());
		}

		@Test
		@DisplayName("Copy method creates independent copy")
		void testCopyMethod() {
			MUArray<String> original = new MUArray<>();
			original.add("test");

			MUArray<String> copy = original.copy();

			assertEquals(original.size(), copy.size());
			copy.add("new");
			assertNotEquals(original.size(), copy.size());
		}
	}

	@Nested
	@DisplayName("Add Operations Tests")
	class AddOperationsTest {

		private MUArray<Integer> array;

		@BeforeEach
		void createNewMUArray() {
			array = new MUArray<>();
		}

		@Test
		@DisplayName("Adding a single element increases size")
		void testAddSingleElement() {
			array.add(42);
			assertEquals(1, array.size());
			assertEquals(42, array.get(0));
		}

		@Test
		@DisplayName("Add multiple elements via varargs")
		void testAddMultipleElements() {
			array.add(1, 2, 3, 4, 5);
			assertEquals(5, array.size());
			assertEquals(3, array.get(2));
		}

		@Test
		@DisplayName("Add another MUArray combines arrays")
		void testAddMUArray() {
			MUArray<Integer> other = new MUArray<>();
			other.add(10, 20, 30);

			array.add(1, 2);
			array.add(other);

			assertEquals(5, array.size());
			assertEquals(30, array.get(4));
		}

		@Test
		@DisplayName("Add at specific index inserts correctly")
		void testAddAt() {
			array.add(1, 2, 4, 5);
			array.addAt(3, 2);

			assertEquals(5, array.size());
			assertEquals(3, array.get(2));
			assertEquals(4, array.get(3));
		}

		@Test
		@DisplayName("Add at beginning shifts elements")
		void testAddAtBeginning() {
			array.add(2, 3, 4);
			array.addAt(1, 0);

			assertEquals(4, array.size());
			assertEquals(1, array.get(0));
			assertEquals(2, array.get(1));
		}

		@Test
		@DisplayName("Add at end works correctly")
		void testAddAtEnd() {
			array.add(1, 2, 3);
			array.addAt(4, 3);

			assertEquals(4, array.size());
			assertEquals(4, array.get(3));
		}

		@Test
		@DisplayName("Add at invalid index throws exception")
		void testAddAtInvalidIndex() {
			array.add(1, 2);
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.addAt(99, 10);
					});
		}

		@Test
		@DisplayName("Add beyond initial capacity doubles capacity")
		void testCapacityDoubling() {
			for (int i = 0; i < 25; i++) {
				array.add(i);
			}
			assertEquals(25, array.size());
			assertEquals(24, array.get(24));
		}
	}

	@Nested
	@DisplayName("Remove Operations Tests")
	class RemoveOperationsTests {

		private MUArray<String> array;

		@BeforeEach
		void setUp() {
			array = new MUArray<>();
			array.add("a", "b", "c", "d", "e");
		}

		@Test
		@DisplayName("Remove at index removes element")
		void testRemoveAt() {
			array.removeAt(2);
			assertEquals(4, array.size());
			assertEquals("d", array.get(2));
		}

		@Test
		@DisplayName("Remove at first index")
		void testRemoveAtFirst() {
			array.removeAt(0);
			assertEquals(4, array.size());
			assertEquals("b", array.get(0));
		}

		@Test
		@DisplayName("Remove at last index")
		void testRemoveAtLast() {
			array.removeAt(4);
			assertEquals(4, array.size());
		}

		@Test
		@DisplayName("Remove at invalid index throws exception")
		void testRemoveAtInvalid() {
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.removeAt(10);
					});
		}

		@Test
		@DisplayName("Remove all occurrences of element")
		void testRemoveAllOccurrences() {
			array.add("b", "b");
			array.remove("b");

			assertEquals(4, array.size());
			assertNotEquals("b", array.get(0));
			assertNotEquals("b", array.get(1));
		}

		@Test
		@DisplayName("Remove non-existent element does nothing")
		void testRemoveNonExistent() {
			array.remove("z");
			assertEquals(5, array.size());
		}

		@Test
		@DisplayName("Remove null element")
		void testRemoveNull() {
			array.add((String) null);
			assertEquals(6, array.size());
			array.remove(null);
			assertEquals(5, array.size());
		}
	}

	@Nested
	@DisplayName("Access and Modify Tests")
	class AccessModifyTests {

		private MUArray<Integer> array;

		@BeforeEach
		void setUp() {
			array = new MUArray<>();
			array.add(10, 20, 30, 40, 50);
		}

		@Test
		@DisplayName("Get element at valid index")
		void testGet() {
			assertEquals(30, array.get(2));
		}

		@Test
		@DisplayName("Get element at invalid index throws exception")
		void testGetInvalid() {
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.get(10);
					});
		}

		@Test
		@DisplayName("Replace element at index")
		void testReplaceAt() {
			array.replaceAt(99, 2);
			assertEquals(99, array.get(2));
			assertEquals(5, array.size());
		}

		@Test
		@DisplayName("Replace at invalid index throws exception")
		void testReplaceAtInvalid() {
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.replaceAt(99, 10);
					});
		}
	}

	@Nested
	@DisplayName("Size and State Tests")
	class SizeStateTests {

		@Test
		@DisplayName("Size returns correct count")
		void testSize() {
			MUArray<Double> array = new MUArray<>();
			assertEquals(0, array.size());

			array.add(1.5);
			assertEquals(1, array.size());

			array.add(2.5, 3.5);
			assertEquals(3, array.size());
		}

		@Test
		@DisplayName("isEmpty returns true for empty array")
		void testIsEmpty() {
			MUArray<String> array = new MUArray<>();
			assertTrue(array.isEmpty());

			array.add("test");
			assertFalse(array.isEmpty());
		}

		@Test
		@DisplayName("isNonEmpty returns correct state")
		void testIsNonEmpty() {
			MUArray<String> array = new MUArray<>();
			assertFalse(array.isNonEmpty());

			array.add("test");
			assertTrue(array.isNonEmpty());
		}
	}

	@Nested
	@DisplayName("Iterator Tests")
	class IteratorTests {

		@Test
		@DisplayName("Iterator traverses all elements")
		void testIterator() {
			MUArray<Integer> array = new MUArray<>();
			array.add(1, 2, 3, 4, 5);

			int sum = 0;
			for (Integer value : array) {
				sum += value;
			}

			assertEquals(15, sum);
		}

		@Test
		@DisplayName("Iterator hasNext works correctly")
		void testIteratorHasNext() {
			MUArray<String> array = new MUArray<>();
			array.add("a", "b");

			Iterator<String> iterator = array.iterator();
			assertTrue(iterator.hasNext());
			iterator.next();
			assertTrue(iterator.hasNext());
			iterator.next();
			assertFalse(iterator.hasNext());
		}

		@Test
		@DisplayName("Iterator next throws when no more elements")
		void testIteratorNextThrows() {
			MUArray<Integer> array = new MUArray<>();
			array.add(1);

			Iterator<Integer> iterator = array.iterator();
			iterator.next();

			assertThrows(NoSuchElementException.class, iterator::next);
		}

		@Test
		@DisplayName("Iterator remove throws exception")
		void testIteratorRemoveThrows() {
			MUArray<String> array = new MUArray<>();
			array.add("test");

			Iterator<String> iterator = array.iterator();

			assertThrows(UnsupportedOperationException.class, iterator::remove);
		}

		@Test
		@DisplayName("Enhanced for loop works correctly")
		void testEnhancedForLoop() {
			MUArray<String> array = new MUArray<>();
			array.add("a", "b", "c");

			StringBuilder result = new StringBuilder();
			for (String s : array) {
				result.append(s);
			}

			assertEquals("abc", result.toString());
		}
	}

	@Nested
	@DisplayName("Sorting Tests")
	class SortingTests {

		@Test
		@DisplayName("QuickSort sorts integers ascending")
		void testQuickSortIntegers() {
			MUArray<Integer> array = new MUArray<>();
			array.add(5, 2, 8, 1, 9, 3);

			array.quickSort(Comparator.naturalOrder());

			assertEquals(1, array.get(0));
			assertEquals(2, array.get(1));
			assertEquals(9, array.get(5));
		}

		@Test
		@DisplayName("QuickSort sorts strings")
		void testQuickSortStrings() {
			MUArray<String> array = new MUArray<>();
			array.add("zebra", "apple", "mango", "banana");

			array.quickSort(Comparator.naturalOrder());

			assertEquals("apple", array.get(0));
			assertEquals("zebra", array.get(3));
		}

		@Test
		@DisplayName("QuickSort with reverse order")
		void testQuickSortReverse() {
			MUArray<Integer> array = new MUArray<>();
			array.add(1, 2, 3, 4, 5);

			array.quickSort(Comparator.reverseOrder());

			assertEquals(5, array.get(0));
			assertEquals(1, array.get(4));
		}

		@Test
		@DisplayName("QuickSort handles already sorted array")
		void testQuickSortAlreadySorted() {
			MUArray<Integer> array = new MUArray<>();
			array.add(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

			array.quickSort(Comparator.naturalOrder());

			for (int i = 0; i < 10; i++) {
				assertEquals(i + 1, array.get(i));
			}
		}

		@Test
		@DisplayName("QuickSort handles single element")
		void testQuickSortSingleElement() {
			MUArray<Integer> array = new MUArray<>();
			array.add(42);

			array.quickSort(Comparator.naturalOrder());

			assertEquals(1, array.size());
			assertEquals(42, array.get(0));
		}

		@Test
		@DisplayName("QuickSort handles empty array")
		void testQuickSortEmpty() {
			MUArray<Integer> array = new MUArray<>();
			assertDoesNotThrow(() -> array.quickSort(Comparator.naturalOrder()));
		}

		@Test
		@DisplayName("Swap exchanges elements correctly")
		void testSwap() {
			MUArray<String> array = new MUArray<>();
			array.add("a", "b", "c");

			array.swap(0, 2);

			assertEquals("c", array.get(0));
			assertEquals("a", array.get(2));
		}
	}

	@Nested
	@DisplayName("Remove Duplicates Tests")
	class RemoveDuplicatesTests {

		@Test
		@DisplayName("Remove duplicates keeps unique elements")
		void testRemoveDuplicates() {
			MUArray<Integer> array = new MUArray<>();
			array.add(1, 2, 2, 3, 3, 3, 4);

			array.removeDuplicates();

			assertEquals(4, array.size());
			assertEquals(1, array.get(0));
			assertEquals(2, array.get(1));
			assertEquals(3, array.get(2));
			assertEquals(4, array.get(3));
		}

		@Test
		@DisplayName("Remove duplicates with no duplicates")
		void testRemoveDuplicatesNone() {
			MUArray<String> array = new MUArray<>();
			array.add("a", "b", "c");

			array.removeDuplicates();

			assertEquals(3, array.size());
		}

		@Test
		@DisplayName("Remove duplicates with all duplicates")
		void testRemoveDuplicatesAll() {
			MUArray<Integer> array = new MUArray<>();
			array.add(5, 5, 5, 5);

			array.removeDuplicates();

			assertEquals(1, array.size());
			assertEquals(5, array.get(0));
		}

		@Test
		@DisplayName("Remove duplicates handles null values")
		void testRemoveDuplicatesWithNull() {
			MUArray<String> array = new MUArray<>();
			array.add("a", null, "b", null, "c");

			array.removeDuplicates();

			assertEquals(4, array.size());
		}
	}

	@Nested
	@DisplayName("SubArray Tests")
	class SubArrayTests {

		private MUArray<Integer> array;

		@BeforeEach
		void setUp() {
			array = new MUArray<>();
			array.add(10, 20, 30, 40, 50, 60, 70);
		}

		@Test
		@DisplayName("Get subarray with valid range")
		void testGetSubArray() {
			MUArray<Integer> sub = array.getSubArray(2, 4);

			assertEquals(3, sub.size());
			assertEquals(30, sub.get(0));
			assertEquals(40, sub.get(1));
			assertEquals(50, sub.get(2));
		}

		@Test
		@DisplayName("Get subarray single element")
		void testGetSubArraySingle() {
			MUArray<Integer> sub = array.getSubArray(3, 3);

			assertEquals(1, sub.size());
			assertEquals(40, sub.get(0));
		}

		@Test
		@DisplayName("Get subarray from beginning")
		void testGetSubArrayFromStart() {
			MUArray<Integer> sub = array.getSubArray(0, 2);

			assertEquals(3, sub.size());
			assertEquals(10, sub.get(0));
		}

		@Test
		@DisplayName("Get subarray to end")
		void testGetSubArrayToEnd() {
			MUArray<Integer> sub = array.getSubArray(5, 6);

			assertEquals(2, sub.size());
			assertEquals(70, sub.get(1));
		}

		@Test
		@DisplayName("Get subarray with invalid range throws exception")
		void testGetSubArrayInvalidRange() {
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.getSubArray(5, 2);
					});
		}

		@Test
		@DisplayName("Get subarray with out of bounds throws exception")
		void testGetSubArrayOutOfBounds() {
			assertThrows(
					IndexOutOfBoundsException.class,
					() -> {
						array.getSubArray(0, 10);
					});
		}
	}

	@Nested
	@DisplayName("ToString Tests")
	class ToStringTests {

		@Test
		@DisplayName("ToString returns elements in reverse order")
		void testToString() {
			MUArray<String> array = new MUArray<>();
			array.add("first", "second", "third");

			String result = array.toString();

			assertTrue(result.contains("third"));
			assertTrue(result.contains("second"));
			assertTrue(result.contains("first"));
			assertTrue(result.indexOf("third") < result.indexOf("second"));
		}

		@Test
		@DisplayName("ToString for empty array")
		void testToStringEmpty() {
			MUArray<Integer> array = new MUArray<>();
			assertEquals("", array.toString());
		}

		@Test
		@DisplayName("ToString for single element")
		void testToStringSingle() {
			MUArray<String> array = new MUArray<>();
			array.add("only");

			assertEquals("only", array.toString());
		}
	}

	@Nested
	@DisplayName("Edge Cases and Integration Tests")
	class EdgeCaseTests {

		@Test
		@DisplayName("Null values can be stored and retrieved")
		void testNullValues() {
			MUArray<String> array = new MUArray<>();
			array.add("a", null, "b");

			assertEquals(3, array.size());
			assertNull(array.get(1));
		}

		@Test
		@DisplayName("Large array operations")
		void testLargeArray() {
			MUArray<Integer> array = new MUArray<>();

			for (int i = 0; i < 1000; i++) {
				array.add(i);
			}

			assertEquals(1000, array.size());
			assertEquals(500, array.get(500));
		}

		@Test
		@DisplayName("Complex operations sequence")
		void testComplexSequence() {
			MUArray<Integer> array = new MUArray<>();

			array.add(1, 2, 3);
			array.addAt(4, 1);
			array.removeAt(2);
			array.replaceAt(99, 0);

			assertEquals(3, array.size());
			assertEquals(99, array.get(0));
			assertEquals(4, array.get(1));
		}

		@Test
		@DisplayName("Copy independence after modifications")
		void testCopyIndependence() {
			MUArray<String> original = new MUArray<>();
			original.add("a", "b", "c");

			MUArray<String> copy = original.copy();

			original.removeAt(0);
			copy.add("d");

			assertEquals(2, original.size());
			assertEquals(4, copy.size());
		}
	}
}
