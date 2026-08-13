package com.techullurgy.notemyshow.common.exception

open class DomainException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class ResourceNotFoundException(message: String) : DomainException(message)

class BookingFailedException(message: String) : DomainException(message)

class PaymentFailedException(message: String) : DomainException(message)

class SeatLockException(message: String) : DomainException(message)
