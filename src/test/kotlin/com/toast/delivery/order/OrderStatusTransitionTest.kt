package com.toast.delivery.order

import com.toast.delivery.order.OrderStatus.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OrderStatusTransitionTest {

	@Test
	fun `PLACED to ACCEPTED is allowed`() {
		assertTrue(PLACED.canTransitionTo(ACCEPTED))
	}

	@ParameterizedTest
	@EnumSource(OrderStatus::class)
	fun `DELIVERED cannot move to any status`(next: OrderStatus) {
		assertFalse(DELIVERED.canTransitionTo(next))
	}

	@Test
	fun `every status is reachable from PLACED`() {
		val reachable = mutableSetOf(PLACED)
		val queue = ArrayDeque(listOf(PLACED))
		while (queue.isNotEmpty()) {
			queue.removeFirst().allowedNext.filter(reachable::add).forEach(queue::addLast)
		}
		assertEquals(OrderStatus.entries.toSet(), reachable, "unreachable: ${OrderStatus.entries - reachable}")
	}

	@Test
	fun `a terminal status is reachable from every non-terminal status`() {
		fun reaches(from: OrderStatus, seen: MutableSet<OrderStatus> = mutableSetOf()): Boolean =
			from.isTerminal || (seen.add(from) && from.allowedNext.any { reaches(it, seen) })
		OrderStatus.entries.forEach { assertTrue(reaches(it), "$it is a dead end") }
	}

	@Test
	fun `PICKED_UP to CANCELLED is not allowed`() {
		assertFalse(PICKED_UP.canTransitionTo(CANCELLED))
	}

	@ParameterizedTest(name = "{0} -> {1} allowed={2}")
	@CsvSource(
		"PLACED, ACCEPTED, true",
		"PLACED, CANCELLED, true",
		"ACCEPTED, DRIVER_REQUESTED, true",
		"DRIVER_REQUESTED, DRIVER_ASSIGNED, true",
		"DRIVER_ASSIGNED, DRIVER_REQUESTED, true",
		"ACCEPTED, DRIVER_ASSIGNED, false",
		"DRIVER_REQUESTED, PICKED_UP, false",
		"PICKED_UP, DRIVER_REQUESTED, false",
		"DRIVER_ASSIGNED, PICKED_UP, true",
		"PICKED_UP, DELIVERED, true",
		"PLACED, DELIVERED, false",
		"ACCEPTED, PLACED, false",
		"CANCELLED, PLACED, false",
	)
	fun `transition table`(from: OrderStatus, to: OrderStatus, allowed: Boolean) {
		assertEquals(allowed, from.canTransitionTo(to))
	}
}
