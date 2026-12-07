package com.toast.delivery.order

enum class OrderStatus {
	PLACED,
	ACCEPTED,
	DRIVER_REQUESTED,
	DRIVER_ASSIGNED,
	PICKED_UP,
	DELIVERED,
	CANCELLED;

	/** The statuses an order in this status may move to next. Empty for terminal statuses. */
	val allowedNext: Set<OrderStatus>
		get() = when (this) {
			PLACED -> setOf(ACCEPTED, CANCELLED)
			ACCEPTED -> setOf(DRIVER_REQUESTED, CANCELLED)
			DRIVER_REQUESTED -> setOf(DRIVER_ASSIGNED, CANCELLED)
			// Back to DRIVER_REQUESTED when the assigned driver doesn't show.
			DRIVER_ASSIGNED -> setOf(PICKED_UP, DRIVER_REQUESTED, CANCELLED)
			PICKED_UP -> setOf(DELIVERED)
			DELIVERED, CANCELLED -> emptySet()
		}

	fun canTransitionTo(next: OrderStatus): Boolean = next in allowedNext

	/**
	 * Decides what to do when an update asking for [next] arrives for an order in this status.
	 * A repeat of the current status (e.g. a duplicate DELIVERED webhook) is [Transition.NoOp],
	 * not an error, so callers can answer 200 and skip any side effects.
	 */
	fun transitionTo(next: OrderStatus): Transition = when {
		next == this -> Transition.NoOp
		canTransitionTo(next) -> Transition.Apply(next)
		else -> Transition.Rejected(this, next)
	}

	val isTerminal: Boolean
		get() = allowedNext.isEmpty()
}

sealed interface Transition {
	/** Persist [to] and run side effects. */
	data class Apply(val to: OrderStatus) : Transition

	/** Already in the requested status: succeed (HTTP 200) without changing anything. */
	data object NoOp : Transition

	/** Not a legal move: callers should answer with a conflict (HTTP 409). */
	data class Rejected(val from: OrderStatus, val to: OrderStatus) : Transition
}
