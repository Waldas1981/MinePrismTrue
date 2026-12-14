package com.mineprismtrue.client.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MathUtilTest {
	@Test
	void clampDouble() {
		assertEquals(5.0, MathUtil.clamp(5.0, 0.0, 10.0));
		assertEquals(0.0, MathUtil.clamp(-1.0, 0.0, 10.0));
		assertEquals(10.0, MathUtil.clamp(99.0, 0.0, 10.0));
	}

	@Test
	void wrapDegreesWrapsIntoRange() {
		assertEquals(0.0f, MathUtil.wrapDegrees(360.0f), 0.001f);
		assertEquals(-90.0f, MathUtil.wrapDegrees(270.0f), 0.001f);
		assertEquals(170.0f, MathUtil.wrapDegrees(-190.0f), 0.001f);
		float wrapped = MathUtil.wrapDegrees(721.0f);
		assertTrue(wrapped > -180.0f && wrapped <= 180.0f);
	}

	@Test
	void stepAngleMovesTowardTarget() {
		float next = MathUtil.stepAngle(0.0f, 90.0f, 10.0f);
		assertEquals(10.0f, next, 0.001f);

		float nextNeg = MathUtil.stepAngle(0.0f, -90.0f, 10.0f);
		assertEquals(-10.0f, nextNeg, 0.001f);
	}

	@Test
	void stepAngleDoesNotOvershoot() {
		float next = MathUtil.stepAngle(10.0f, 12.0f, 30.0f);
		assertEquals(12.0f, next, 0.001f);
	}
}
