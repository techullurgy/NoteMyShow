package com.techullurgy.notemyshow.platform.aop

import org.aspectj.lang.ProceedingJoinPoint
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * Runs [onDone] when the advised call really finishes. Spring AOP hands suspend functions to
 * around-advice as a [Mono], so completion must be observed on the publisher, not on return.
 */
internal fun ProceedingJoinPoint.proceedObserving(onDone: (error: Throwable?) -> Unit): Any? {
    val result = try {
        proceed()
    } catch (error: Throwable) {
        onDone(error)
        throw error
    }
    return when (result) {
        is Mono<*> -> result.doOnSuccess { onDone(null) }.doOnError { onDone(it) }
        is Flux<*> -> result.doOnComplete { onDone(null) }.doOnError { onDone(it) }
        else -> result.also { onDone(null) }
    }
}
