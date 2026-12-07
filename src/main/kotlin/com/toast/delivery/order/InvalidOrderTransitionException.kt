package com.toast.delivery.order

class InvalidOrderTransitionException(
	val from: OrderStatus,
	val to: OrderStatus,
) : RuntimeException("Cannot move order from $from to $to")
