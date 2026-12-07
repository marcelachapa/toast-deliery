package com.toast.delivery.order

import com.toast.delivery.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Import(TestcontainersConfiguration::class)
@SpringBootTest
class OrderRepositoryTest @Autowired constructor(private val orders: OrderRepository) {

	@Test
	fun `status changes persist and bump the version`() {
		val saved = orders.save(Order())
		assertNotNull(saved.id)

		val loaded = orders.findById(saved.id!!).orElseThrow()
		loaded.transitionTo(OrderStatus.ACCEPTED)
		orders.saveAndFlush(loaded)

		val reloaded = orders.findById(saved.id!!).orElseThrow()
		assertEquals(OrderStatus.ACCEPTED, reloaded.status)
		assertEquals(1, reloaded.version)
	}
}
