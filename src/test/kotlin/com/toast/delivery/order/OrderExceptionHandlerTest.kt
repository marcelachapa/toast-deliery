package com.toast.delivery.order

import org.junit.jupiter.api.Test
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RestController

class OrderExceptionHandlerTest {

	@RestController
	class StubController {
		@PatchMapping("/stub/invalid")
		fun invalid() {
			throw InvalidOrderTransitionException(OrderStatus.PICKED_UP, OrderStatus.CANCELLED)
		}

		@PatchMapping("/stub/race")
		fun race() {
			throw ObjectOptimisticLockingFailureException(Order::class.java, 1L)
		}

		@PatchMapping("/stub/noop")
		fun noop() = Unit
	}

	private val mvc = MockMvcBuilders.standaloneSetup(StubController())
		.setControllerAdvice(OrderExceptionHandler())
		.build()

	@Test
	fun `invalid transition maps to 409`() {
		mvc.perform(patch("/stub/invalid")).andExpect(status().isConflict)
	}

	@Test
	fun `optimistic lock failure maps to 409`() {
		mvc.perform(patch("/stub/race")).andExpect(status().isConflict)
	}

	@Test
	fun `no-op maps to 200`() {
		mvc.perform(patch("/stub/noop")).andExpect(status().isOk)
	}
}
