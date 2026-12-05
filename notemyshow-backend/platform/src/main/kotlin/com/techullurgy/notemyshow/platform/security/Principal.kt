package com.techullurgy.notemyshow.platform.security

import org.springframework.security.oauth2.jwt.Jwt

/** The signed-in user's id (the token subject). */
val Jwt.userId: String get() = requireNotNull(subject) { "token without subject" }

const val ROLES_CLAIM = "roles"
const val ADMIN_ROLE = "ADMIN"

val Jwt.isAdmin: Boolean get() = getClaimAsStringList(ROLES_CLAIM).orEmpty().contains(ADMIN_ROLE)

fun Jwt.requireAdmin() {
    if (!isAdmin) throw com.techullurgy.notemyshow.platform.error.DomainException.Forbidden("Administrators only")
}
