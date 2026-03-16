package Finance.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import Finance.model.EmploymentStatus;
import Finance.model.FinanceRecord;
import Finance.model.FinanceRecordBuilder;
import Finance.model.Gender;
import Finance.model.structure.MUArray;
import Finance.util.Searcher;

@DisplayName("Searcher Tests")
class SearcherTest {

	@Nested
	@DisplayName("Binary Search Index Tests")
	class BinarySearchIndexTests {

		private MUArray<FinanceRecord> records;

		@BeforeEach
		void setUp() {
			records = new MUArray<>();
			for (int i = 0; i <= 10; i++) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.age(18 + i).userID("id_" + i).build();
				records.add(record);
			}
		}

		@Test
		@DisplayName("Returns correct index when element found")
		void testBinarySearchIndexFound() {
			int index = Searcher.binarySearchIndex(records, 1, 20);
			int expected = 2;
			assertEquals(expected, index);
			assertEquals(20, records.get(index).getAge());
		}

		@Test
		@DisplayName("Returns negative insertion point when not found")
		void testBinarySearchIndexNotFound() {
			int index = Searcher.binarySearchIndex(records, 1, 45);
			assertTrue(index < 0);
		}

		@Test
		@DisplayName("Returns -1 for empty array")
		void testBinarySearchIndexEmpty() {
			MUArray<FinanceRecord> empty = new MUArray<>();
			int index = Searcher.binarySearchIndex(empty, 1, 50);
			assertEquals(-1, index);
		}

		@Test
		@DisplayName("Finds first element")
		void testBinarySearchIndexFirst() {
			int index = Searcher.binarySearchIndex(records, 1, 10);
			int real_index = -(index + 1);
			assertEquals(0, real_index);
		}

		@Test
		@DisplayName("Finds last element")
		void testBinarySearchIndexLast() {
			records.add(new FinanceRecordBuilder().age(100).build());
			int index = Searcher.binarySearchIndex(records, 1, 100);
			int expected = 11;
			assertEquals(expected, index);
		}

		@Test
		@DisplayName("Returns insertion point at end")
		void testBinarySearchIndexInsertAtEnd() {
			int index = Searcher.binarySearchIndex(records, 1, 150);
			int insertionPoint = -(index + 1);
			int expected = 11;
			assertEquals(expected, insertionPoint);
		}

		@Test
		@DisplayName("Returns insertion point at beginning")
		void testBinarySearchIndexInsertAtStart() {
			int index = Searcher.binarySearchIndex(records, 1, 5);
			int insertionPoint = -(index + 1);
			assertEquals(0, insertionPoint);
		}
	}

	@Nested
	@DisplayName("Binary Search Exact Tests")
	class BinarySearchExactTests {

		private MUArray<FinanceRecord> records;

		@BeforeEach
		void setup() {
			records = new MUArray<FinanceRecord>();
			for (int i = 0; i < 10; i++) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.age(i + 18).build();
				records.add(record);
			}
		}

		@Test
		@DisplayName("Finds single matching record")
		void testBinarySearchSingle() {
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(records, 1, 20);
			assertEquals(1, results.size());
			assertEquals(20, results.get(0).getAge());
		}

		@Test
		@DisplayName("Finds multiple matching records")
		void testBinarySearchMultiple() {
			records.add(new FinanceRecordBuilder().age(21).build());
			records.add(new FinanceRecordBuilder().age(21).build());
			records.quickSort(FinanceRecord.compareByField(1));
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(records, 1, 21);
			assertEquals(3, results.size());
		}

		@Test
		@DisplayName("Returns empty array when no match")
		void testBinarySearchNoMatch() {
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(records, 1, 35);
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Returns empty array for empty input")
		void testBinarySearchEmptyInput() {
			MUArray<FinanceRecord> empty = new MUArray<>();
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(empty, 1, 30);
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Finds first element")
		void testBinarySearchFirst() {
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(records, 1, 20);
			assertEquals(1, results.size());
			assertEquals(20, results.get(0).getAge());
		}

		@Test
		@DisplayName("Finds last element")
		void testBinarySearchLast() {
			records.add(new FinanceRecordBuilder().age(50).build());
			MUArray<FinanceRecord> results = Searcher.binarySearchExact(records, 1, 50);
			assertEquals(1, results.size());
			assertEquals(50, results.get(0).getAge());
		}

		@Test
		@DisplayName("Searches by string field")
		void testBinarySearchString() {
			MUArray<FinanceRecord> sortedRecords = new MUArray<>();
			String[] jobs = { "Accountant", "Doctor", "Engineer", "Teacher" };
			for (String job : jobs) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.jobTitle(job).build();
				sortedRecords.add(record);
			}

			MUArray<FinanceRecord> results = Searcher.binarySearchExact(sortedRecords, 5,
					"Doctor");
			assertEquals(1, results.size());
			assertEquals("Doctor", results.get(0).getJobTitle());
		}

		@Test
		@DisplayName("Searches by enum field")
		void testBinarySearchEnum() {
			MUArray<FinanceRecord> sortedRecords = new MUArray<>();
			Gender[] genders = { Gender.MALE, Gender.MALE, Gender.FEMALE, Gender.OTHER };
			for (Gender gender : genders) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.gender(gender).build();
				sortedRecords.add(record);
			}

			MUArray<FinanceRecord> results = Searcher.binarySearchExact(sortedRecords, 2,
					Gender.MALE);
			assertEquals(2, results.size());
		}

	}

	@Nested
	@DisplayName("Linear Search Exact Tests")
	class LinearSearchExactTests {

		private MUArray<FinanceRecord> records;

		@BeforeEach
		void setUp() {
			records = new MUArray<>();
			// Unsorted records
			int[] ages = { 50, 30, 20, 30, 40, 30, 25 };
			for (int age : ages) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.age(age).build();
				records.add(record);
			}
		}

		@Test
		@DisplayName("Finds all matching records")
		void testLinearSearchMultiple() {
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(records, 1, 30);
			assertEquals(3, results.size());
			for (FinanceRecord record : results) {
				assertEquals(30, record.getAge());
			}
		}

		@Test
		@DisplayName("Finds single matching record")
		void testLinearSearchSingle() {
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(records, 1, 50);
			assertEquals(1, results.size());
			assertEquals(50, results.get(0).getAge());
		}

		@Test
		@DisplayName("Returns empty array when no match")
		void testLinearSearchNoMatch() {
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(records, 1, 100);
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Works with unsorted data")
		void testLinearSearchUnsorted() {
			MUArray<FinanceRecord> results = Searcher.linearSearchExact(records, 1, 20);
			assertEquals(1, results.size());
			assertEquals(20, results.get(0).getAge());
		}
	}

	@Nested
	@DisplayName("Linear Partial Search Tests")
	class LinearPartialSearchTests {

		private MUArray<FinanceRecord> records;

		@BeforeEach
		void setUp() {
			records = new MUArray<>();
			String[] jobs = {
					"Software Engineer", "Data Analyst", "Engineer", "Manager", "SoftwareDeveloper"
			};
			for (String job : jobs) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.jobTitle(job).build();
				records.add(record);
			}
		}

		@Test
		@DisplayName("Finds partial matches in unsorted array")
		void testLinearPartialSearch() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "engineer");
			assertEquals(2, results.size());
		}

		@Test
		@DisplayName("Case insensitive search")
		void testLinearPartialSearchCaseInsensitive() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "SOFTWARE");
			assertEquals(2, results.size());
		}

		@Test
		@DisplayName("Returns empty for no matches")
		void testLinearPartialSearchNoMatch() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "doctor");
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Returns empty for empty search string")
		void testLinearPartialSearchEmptyString() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "");
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Returns empty for null search string")
		void testLinearPartialSearchNullString() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, null);
			assertTrue(results.isEmpty());
		}

		@Test
		@DisplayName("Searches enum fields")
		void testLinearPartialSearchEnum() {
			MUArray<FinanceRecord> enumRecords = new MUArray<>();
			EmploymentStatus[] statuses = {
					EmploymentStatus.EMPLOYED, EmploymentStatus.SELF_EMPLOYED,
					EmploymentStatus.UNEMPLOYED
			};
			for (EmploymentStatus status : statuses) {
				FinanceRecordBuilder builder = new FinanceRecordBuilder();
				FinanceRecord record = builder.employmentStatus(status).build();
				enumRecords.add(record);
			}

			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(enumRecords, 4,
					"employ");
			assertEquals(3, results.size());
		}

		@Test
		@DisplayName("Finds single character matches")
		void testLinearPartialSearchSingleChar() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "e");
			assertTrue(results.size() >= 3);
		}

		@Test
		@DisplayName("Finds exact full string match")
		void testLinearPartialSearchExactMatch() {
			MUArray<FinanceRecord> results = Searcher.linearPartialSearch(records, 5, "Manager");
			assertEquals(1, results.size());
			assertEquals("Manager", results.get(0).getJobTitle());
		}
	}
}
