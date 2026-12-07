package com.toast.delivery.order

import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class OrderExceptionHandler {

	@ExceptionHandler(InvalidOrderTransitionException::class)
	fun invalidTransition(e: InvalidOrderTransitionException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "Invalid order status transition")

	/** Two updates raced on the same order; the loser should retry (and will likely see a no-op). */
	@ExceptionHandler(OptimisticLockingFailureException::class)
	fun concurrentUpdate(e: OptimisticLockingFailureException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Order was modified concurrently; retry the update")
}
