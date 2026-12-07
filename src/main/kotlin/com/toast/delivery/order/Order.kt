package com.toast.delivery.order

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant

@Entity
@Table(name = "orders")
class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	final var id: Long? = null
		private set

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	final var status: OrderStatus = OrderStatus.PLACED
		private set

	/** Optimistic lock: concurrent duplicate updates can't both apply. */
	@Version
	final var version: Long = 0
		private set

	@Column(name = "created_at", nullable = false, updatable = false)
	final var createdAt: Instant = Instant.now()
		private set

	/**
	 * Moves the order to [next].
	 *
	 * @return `true` if the status changed, `false` if the order was already in [next]
	 * (a duplicate update, which is a no-op rather than an error).
	 * @throws InvalidOrderTransitionException if the move isn't allowed.
	 */
	fun transitionTo(next: OrderStatus): Boolean = when (val result = status.transitionTo(next)) {
		is Transition.Apply -> {
			status = result.to
			true
		}
		Transition.NoOp -> false
		is Transition.Rejected -> throw InvalidOrderTransitionException(result.from, result.to)
	}
}
