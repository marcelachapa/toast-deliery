package com.toast.delivery.order

import com.toast.delivery.order.OrderStatus.*
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OrderTest {

	private fun orderIn(status: OrderStatus) = Order().also { order ->
		listOf(PLACED, ACCEPTED, DRIVER_ASSIGNED, PICKED_UP, DELIVERED)
			.takeWhile { it != status }.drop(1).plus(status).filter { it != PLACED }
			.forEach { order.transitionTo(it) }
	}

	@Test
	fun `new order starts PLACED`() {
		assertEquals(PLACED, Order().status)
	}

	@Test
	fun `valid move changes status and reports true`() {
		val order = Order()
		assertTrue(order.transitionTo(ACCEPTED))
		assertEquals(ACCEPTED, order.status)
	}

	@Test
	fun `duplicate update is a no-op and does not throw`() {
		val order = orderIn(DELIVERED)
		assertFalse(order.transitionTo(DELIVERED))
		assertEquals(DELIVERED, order.status)
	}

	@Test
	fun `invalid move throws and leaves status unchanged`() {
		val order = orderIn(PICKED_UP)
		val e = assertFailsWith<InvalidOrderTransitionException> { order.transitionTo(CANCELLED) }
		assertEquals(PICKED_UP, e.from)
		assertEquals(CANCELLED, e.to)
		assertEquals(PICKED_UP, order.status)
	}
}
