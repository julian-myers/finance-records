package Finance.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import Finance.model.structure.MUHashTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class MUHashTableTests {

	boolean isPrime(int n) {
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

	@Nested
	@DisplayName("Constructor Tests")
	class ConstructorTests {

		@Test
		@DisplayName("Default size is 13")
		void defaultConstructorSizeIsThirteen() {
			MUHashTable<String, Integer> table = new MUHashTable<String, Integer>();
			int expected = 13;
			int actual = table.getTableSize();
			assertEquals(expected, actual);
		}
	}

	@Nested
	@DisplayName("Scheduler Tests")
	class SchedulerTests {

		private MUHashTable<String, Integer>.Schedule scheduler;

		@BeforeEach
		void setup() {
			var table = new MUHashTable<String, Integer>();
			this.scheduler = table.new Schedule();
		}

		@Test
		@DisplayName("initial size is thirteen")
		void initialSizeIsThirteen() {
			int expected = 13;
			int actual = this.scheduler.currentSize();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("increaseSize() increments schedule number")
		void increasesSetsIncrement() {
			scheduler.increaseSize();
			int expected = 1;
			int actual = scheduler.getScheduleIndex();
			assertEquals(expected, actual);
			scheduler.increaseSize();
			int nextExpected = 2;
			int nextActual = scheduler.getScheduleIndex();
			assertEquals(nextExpected, nextActual);
		}

		@Test
		@DisplayName("Increase beyond initial size increases size of the array ")
		void increasePastInitialSizesArraySize() {
			int initialSize = 1;
			assertEquals(initialSize, scheduler.getValidTableSizes().size());
			for (int i = 0; i < 6; i++) {
				scheduler.increaseSize();
			}
			int expected = 7;
			int actual = scheduler.getValidTableSizes().size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("additions to the table sizes array are prime")
		void newValidTableSizeIsPrime() {
			for (int n = 0; n < 100_000; n++) {
				scheduler.increaseSize();
			}
			for (int size : scheduler.getValidTableSizes()) {
				assertTrue(isPrime(size));
			}
		}

		@Test
		@DisplayName("DecreaseSize returns the previous table size")
		void decreaseReturnsPreviousTableSize() {
			int currentIndex = scheduler.getScheduleIndex();
			int expected = 13;
			int actual = scheduler.getValidTableSizes().get(currentIndex);
			assertEquals(expected, actual);
			actual = scheduler.increaseSize();
			expected = 19;
			assertEquals(expected, actual);
			expected = 13;
			actual = scheduler.decreaseSize();
			assertEquals(expected, actual);
		}
	}

	@Nested
	@DisplayName("Put tests")
	class PutTests {

		private MUHashTable<String, Integer> table;

		@BeforeEach
		void createNewTable() {
			this.table = new MUHashTable<String, Integer>();
		}

		@Test
		@DisplayName("Put into empty hash table")
		void putIntoEmptyHashTable() {
			table.put("one", 1);
			assertTrue(table.size() > 0);
		}

		@Test
		@DisplayName("scheduler increases capacity")
		void schedulerIncreasesCapacity() {
			int expected = 13;
			assertEquals(expected, table.getTableSize());
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			table.put("five", 5);
			table.put("six", 6);
			table.put("seven", 7);
			table.put("eight", 8);
			table.put("nine", 9);
			table.put("ten", 10);
			table.put("eleven", 11);
			table.put("twelve", 12);
			table.put("thirteen", 13);
			expected = 19;
			int actual = table.getTableSize();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Duplicate key value pairs don't increase size")
		void duplicateKeyValuesDoNotIncreaseSize() {
			table.put("one", 1);
			table.put("one", 1);
			int expected = 1;
			int actual = table.size();
			assertEquals(expected, actual);
		}
	}

	@Nested
	@DisplayName("Get method tests")
	class GetMethodTests {

		private MUHashTable<String, Integer> table;

		@BeforeEach
		void setup() {
			table = new MUHashTable<String, Integer>();
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			table.put("five", 5);
			table.put("six", 6);
			table.put("seven", 7);
			table.put("eight", 8);
			table.put("nine", 9);
			table.put("ten", 10);
			table.put("eleven", 11);
			table.put("twelve", 12);
			table.put("thirteen", 13);
			table.put("fourteen", 14);
			table.put("fifteen", 15);
		}

		@Test
		@DisplayName("Get method returns correct value")
		void getReturnsAssociatedValue() {
			int expected = 9;
			int actual = table.get("nine");
			assertEquals(expected, actual);
			expected = 3;
			actual = table.get("three");
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Get method retains size")
		void getRetainsSize() {
			int expected = 15;
			assertEquals(1, table.get("one"));
			int actual = table.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Get returns null if key value pair is not in table")
		void getReturnsNull() {
			assertNull(table.get("julian"));
		}
	}

	@Nested
	@DisplayName("Remove method tests")
	class RemoveMethodTests {

		private MUHashTable<String, Integer> table;

		@BeforeEach
		void setup() {
			table = new MUHashTable<String, Integer>();
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			table.put("five", 5);
			table.put("six", 6);
			table.put("seven", 7);
			table.put("eight", 8);
			table.put("nine", 9);
			table.put("ten", 10);
			table.put("eleven", 11);
			table.put("twelve", 12);
			table.put("thirteen", 13);
			table.put("fourteen", 14);
			table.put("fifteen", 15);
		}

		@Test
		@DisplayName("Remove method returns value")
		void removeReturnsValue() {
			int expected = 2;
			int actual = table.remove("two");
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Remove decreases size")
		void removeDecreasesSize() {
			assertEquals(15, table.size());
			table.remove("two");
			int expected = 14;
			int actual = table.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Removing a key not in the table returns null")
		void removeReturnsNull() {
			assertNull(table.remove("julian"));
		}

		@Test
		@DisplayName("Returning null retains size")
		void returningNullRetainsSize() {
			int expected = 15;
			assertEquals(expected, table.size());
			table.remove("julian");
			int actual = table.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("Removed pair is no longer in table")
		void removeActuallyRemovesFromTable() {
			table.remove("one");
			assertNull(table.get("one"));
			assertNull(table.remove("one"));
		}
	}

	@Nested
	@DisplayName("To string method tests")
	class toStringMethodTests {

		private MUHashTable<String, Integer> table;

		@BeforeEach
		void setup() {
			table = new MUHashTable<String, Integer>();
		}

		@Test
		@DisplayName("empty table to string")
		void emptyTableToString() {
			System.out.println(table);
		}

		@Test
		@DisplayName("Non empty table to string")
		void nonEmptyToString() {
			table.put("one", 1);
			assertNotNull(table.toString());
			System.out.println(table);
		}

		@Test
		@DisplayName("toString has correct format")
		void toStringHasCorrectFormat() {
			table.put("one", 1);
			String expected = "7: [one 1]\n\n"
					+ "\nBase Capacity: 13, Total Capacity: 1, Minimum Load Factor: 0.4, Maximum Load"
					+ " Factor: 0.9\n";
			assertEquals(expected, table.toString());
			System.out.println(table);
		}

		@Test
		@DisplayName("Overflow indicates overflow")
		void tableContainingOverflowToString() {
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			table.put("five", 5);
			table.put("six", 6);
			table.put("seven", 7);
			table.put("eight", 8);
			table.put("nine", 9);
			table.put("ten", 10);
			table.put("eleven", 11);
			table.put("twelve", 12);
			table.put("thirteen", 13);
			table.put("fourteen", 14);
			table.put("fifteen", 15);

			assertTrue(table.toString().contains("OVERFLOW"));
			System.out.println(table.toString() + "\n" + table.getTableSize());
		}
	}

	@Nested
	@DisplayName(".clear() method tests.")
	class ClearMethodsTests {

		private MUHashTable<String, Integer> table;

		@BeforeEach
		void setup() {
			table = new MUHashTable<>();
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			table.put("five", 5);
			table.put("six", 6);
			table.put("seven", 7);
			table.put("eight", 8);
			table.put("nine", 9);
			table.put("ten", 10);
			table.put("eleven", 11);
			table.put("twelve", 12);
			table.put("thirteen", 13);
			table.put("fourteen", 14);
			table.put("fifteen", 15);
		}

		@Test
		@DisplayName("clear() sets size to 0")
		void clearSetsSizeToZero() {
			assertTrue(table.size() > 0);
			table.clear();
			int expected = 0;
			int actual = table.size();
			assertEquals(expected, actual);
		}

		@Test
		@DisplayName("get after clear returns null")
		void clearSetsCapacityToThirteen() {
			int expected = 1;
			assertEquals(expected, table.get("one"));
			table.clear();
			assertNull(table.get("one"));
		}
	}

	@Nested
	@DisplayName("findPartialMatch() tests")
	class PartialMatchTests {

		@Test
		void partialMatch() {
			MUHashTable<String, Integer> table = new MUHashTable<>();
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			var results = table.findPartialMatches("t");
			int expected = 2;
			int actual = results.size();
			assertEquals(expected, actual);
		}

		@Test
		void partialMatchTwo() {
			MUHashTable<String, Integer> table = new MUHashTable<>();
			table.put("one", 1);
			table.put("two", 2);
			table.put("three", 3);
			table.put("four", 4);
			var results = table.findPartialMatches("f");
			int expected = 1;
			int actual = results.size();
			assertEquals(expected, actual);
		}
	}
}
