package com.toast.delivery.order

import com.toast.delivery.order.OrderStatus.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OrderStatusTest {

	@Test
	fun `placed can be accepted or cancelled`() {
		assertEquals(setOf(ACCEPTED, CANCELLED), PLACED.allowedNext)
	}

	@Test
	fun `happy path moves forward one step at a time`() {
		val path = listOf(PLACED, ACCEPTED, DRIVER_REQUESTED, DRIVER_ASSIGNED, PICKED_UP, DELIVERED)
		path.zipWithNext().forEach { (from, to) -> assertTrue(from.canTransitionTo(to), "$from -> $to") }
	}

	@Test
	fun `cannot skip steps or go backwards`() {
		assertFalse(PLACED.canTransitionTo(PICKED_UP))
		assertFalse(ACCEPTED.canTransitionTo(PLACED))
		assertFalse(DELIVERED.canTransitionTo(PICKED_UP))
	}

	@Test
	fun `cannot cancel once picked up`() {
		assertFalse(PICKED_UP.canTransitionTo(CANCELLED))
	}

	@Test
	fun `delivered and cancelled are terminal`() {
		for (terminal in listOf(DELIVERED, CANCELLED)) {
			assertTrue(terminal.isTerminal)
			OrderStatus.entries.forEach { assertFalse(terminal.canTransitionTo(it), "$terminal -> $it") }
		}
	}

	@Test
	fun `repeating the current status is a no-op, not a rejection`() {
		OrderStatus.entries.forEach { assertEquals(Transition.NoOp, it.transitionTo(it), "$it") }
		assertFalse(DELIVERED.canTransitionTo(DELIVERED))
	}

	@Test
	fun `legal moves apply and illegal moves are rejected`() {
		assertEquals(Transition.Apply(ACCEPTED), PLACED.transitionTo(ACCEPTED))
		assertEquals(Transition.Rejected(DELIVERED, PICKED_UP), DELIVERED.transitionTo(PICKED_UP))
	}
}
