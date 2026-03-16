package Finance.service;

import org.junit.jupiter.api.BeforeEach;

public class DataMutatorTest {

	private DataMutator mutator;

	@BeforeEach
	void setup() {
		RecordsStorage records = new RecordsStorage();
		mutator = new DataMutator(records, new RecordStats());
	}
}
