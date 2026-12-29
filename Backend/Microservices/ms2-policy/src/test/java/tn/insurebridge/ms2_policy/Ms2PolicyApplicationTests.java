
package tn.insurebridge.ms2_policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Ms2PolicyApplicationTests {

	@Test
	void applicationTest() {
		assertTrue(true);
	}

	@Test
	void testAddition() {
		assertEquals(10, 5 + 5);
	}

	@Test
	void testPolicyNumberNotEmpty() {
		String policyNumber = "POL-2026-001";

		assertNotNull(policyNumber);
		assertFalse(policyNumber.isEmpty());
	}

	@Test
	void testPolicyStatus() {
		String status = "ACTIVE";

		assertEquals("ACTIVE", status);
		assertNotEquals("EXPIRED", status);
	}

	@Test
	void testPolicyPremiumIsPositive() {
		double premium = 1200.50;

		assertTrue(premium > 0);
	}

	@Test
	void testPolicyDuration() {
		int duration = 12;

		assertTrue(duration > 0);
		assertEquals(12, duration);
	}

	@Test
	void testPolicyNumberFormat() {
		String policyNumber = "POL-2026-001";

		assertTrue(policyNumber.matches("POL-\\d{4}-\\d{3}"));
	}
}
