package Finance.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class UserIDComparatorTest {

	@Test
	void compareToReturnsNegative1() {
		FinanceRecordBuilder builder1 = new FinanceRecordBuilder();
		FinanceRecordBuilder builder2 = new FinanceRecordBuilder();
		FinanceRecord record1 = builder1.userID("U00001").build();
		FinanceRecord record2 = builder2.userID("U00002").build();
		int expected = -1;
		int actual = record1.compareTo(record2);
		assertEquals(expected, actual);
	}

	@Test
	void compareToReturnsPositive() {
		FinanceRecordBuilder builder1 = new FinanceRecordBuilder();
		FinanceRecordBuilder builder2 = new FinanceRecordBuilder();
		FinanceRecord record1 = builder1.userID("U00001").build();
		FinanceRecord record2 = builder2.userID("U00002").build();
		int expected = 1;
		int actual = record2.compareTo(record1);
		assertEquals(expected, actual);
	}

	@Test
	void compareToReturnsZeroIfEqual() {
		FinanceRecordBuilder builder1 = new FinanceRecordBuilder();
		FinanceRecordBuilder builder2 = new FinanceRecordBuilder();
		FinanceRecord record1 = builder1.userID("U00002").build();
		FinanceRecord record2 = builder2.userID("U00002").build();
		int expected = 0;
		int actual = record2.compareTo(record1);
		assertEquals(expected, actual);
	}
}
