package com.mineprismtrue.client.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OpponentModelTest {
	@Test
	void startsWithNoConfidence() {
		OpponentModel model = new OpponentModel();
		assertEquals(0, model.getSamples());
		assertEquals(0.0, model.confidence(), 0.0001);
		assertEquals("unknown", model.preferredStrafe());
	}

	@Test
	void detectsRightStrafeTendency() {
		OpponentModel model = new OpponentModel();
		// Simulate target moving consistently to its right relative to us.
		for (int i = 0; i < 20; i++) {
			// dx,dz = perpendicular to (toUsX,toUsZ) = (1,0) => perp is (0,1) which is "right" in our code
			model.update(0.0, 0.1, 3.0, 1.0, 0.0, i);
		}
		assertTrue(model.getSamples() >= 20);
		assertEquals("right", model.preferredStrafe());
		assertTrue(model.confidence() > 0.8);
	}

	@Test
	void detectsApproach() {
		OpponentModel model = new OpponentModel();
		for (int i = 0; i < 10; i++) {
			// moving toward us: velocity in same direction as toUs vector
			model.update(0.1, 0.0, 4.0 - (i * 0.1), 1.0, 0.0, i);
		}
		assertEquals("approaching", model.rangeTendency());
	}

	@Test
	void resetClearsState() {
		OpponentModel model = new OpponentModel();
		for (int i = 0; i < 10; i++) {
			model.update(0.1, 0.0, 3.0, 1.0, 0.0, i);
		}
		model.reset();
		assertEquals(0, model.getSamples());
		assertEquals("unknown", model.preferredStrafe());
	}
}
