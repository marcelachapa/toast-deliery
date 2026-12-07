package com.toast.delivery.order

enum class OrderStatus {
	PLACED,
	ACCEPTED,
	DRIVER_ASSIGNED,
	PICKED_UP,
	DELIVERED,
	CANCELLED;

	/** The statuses an order in this status may move to next. Empty for terminal statuses. */
	val allowedNext: Set<OrderStatus>
		get() = when (this) {
			PLACED -> setOf(ACCEPTED, CANCELLED)
			ACCEPTED -> setOf(DRIVER_ASSIGNED, CANCELLED)
			DRIVER_ASSIGNED -> setOf(PICKED_UP, CANCELLED)
			PICKED_UP -> setOf(DELIVERED)
			DELIVERED, CANCELLED -> emptySet()
		}

	fun canTransitionTo(next: OrderStatus): Boolean = next in allowedNext

	val isTerminal: Boolean
		get() = allowedNext.isEmpty()
}
