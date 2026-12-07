package com.toast.delivery.order

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class OrderExceptionHandler {

	@ExceptionHandler(InvalidOrderTransitionException::class)
	fun invalidTransition(e: InvalidOrderTransitionException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "Invalid order status transition")
}
