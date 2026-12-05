package com.techullurgy.notemyshow.platform.aop

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory

/** Logs latency of every controller call, flagging the slow ones. */
@Aspect
class EndpointTimingAspect(private val slowThresholdMillis: Long = 500) {

    private val log = LoggerFactory.getLogger("endpoint")

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    fun time(joinPoint: ProceedingJoinPoint): Any? {
        val started = System.nanoTime()
        val name = "${joinPoint.signature.declaringType.simpleName}.${joinPoint.signature.name}"
        return joinPoint.proceedObserving { error ->
            val millis = (System.nanoTime() - started) / 1_000_000
            when {
                error != null -> log.debug("{} failed after {} ms: {}", name, millis, error.message)
                millis > slowThresholdMillis -> log.warn("{} took {} ms", name, millis)
                else -> log.debug("{} took {} ms", name, millis)
            }
        }
    }
}
