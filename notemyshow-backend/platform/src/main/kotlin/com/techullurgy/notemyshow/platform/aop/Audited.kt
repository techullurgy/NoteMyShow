package com.techullurgy.notemyshow.platform.aop

/**
 * Marks a business action worth an audit trail entry (who did what, and how it ended).
 * Handled by [AuditAspect]; works on suspend functions as well.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Audited(val action: String)
