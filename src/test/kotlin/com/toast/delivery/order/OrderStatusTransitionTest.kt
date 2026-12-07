package com.toast.delivery.order

import com.toast.delivery.order.OrderStatus.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.CsvSource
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
	fun `PICKED_UP to CANCELLED is not allowed`() {
		assertFalse(PICKED_UP.canTransitionTo(CANCELLED))
	}

	@ParameterizedTest(name = "{0} -> {1} allowed={2}")
	@CsvSource(
		"PLACED, ACCEPTED, true",
		"PLACED, CANCELLED, true",
		"ACCEPTED, DRIVER_ASSIGNED, true",
		"DRIVER_ASSIGNED, PICKED_UP, true",
		"PICKED_UP, DELIVERED, true",
		"PLACED, DELIVERED, false",
		"ACCEPTED, PLACED, false",
		"CANCELLED, PLACED, false",
	)
	fun `transition table`(from: OrderStatus, to: OrderStatus, allowed: Boolean) {
		kotlin.test.assertEquals(allowed, from.canTransitionTo(to))
	}
}
