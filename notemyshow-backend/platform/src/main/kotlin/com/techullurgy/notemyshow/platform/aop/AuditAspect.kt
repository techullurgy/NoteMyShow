package com.techullurgy.notemyshow.platform.aop

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory

/** Writes one structured audit line per [Audited] call. */
@Aspect
class AuditAspect {

    private val log = LoggerFactory.getLogger("audit")

    @Around("@annotation(audited)")
    fun audit(joinPoint: ProceedingJoinPoint, audited: Audited): Any? =
        joinPoint.proceedObserving { error ->
            if (error == null) {
                log.info("action={} outcome=success", audited.action)
            } else {
                log.warn("action={} outcome=failure reason={}", audited.action, error.message)
            }
        }
}
