package com.techullurgy.notemyshow.fake.http

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.fake.adapters.FakeJson
import com.techullurgy.notemyshow.platform.error.DomainException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.decodeURLPart
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.header
import io.ktor.server.response.respondBytes
import io.ktor.server.response.respondText
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.slf4j.LoggerFactory
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.cancellation.CancellationException

typealias Handler = suspend Exchange.() -> Reply

class Endpoint(val method: HttpMethod, val pattern: PathPattern, val handler: Handler)

/**
 * One real service behind the gateway: which paths the gateway forwards to it, its public paths
 * (`nms.security.public-paths`) and its controller methods.
 */
class Service(val name: String, gatewayPaths: List<String>, publicPaths: List<String>, val endpoints: List<Endpoint>) {
    private val routes = gatewayPaths.map(::PathPattern)
    private val public = publicPaths.map(PublicPath::parse)

    fun routes(path: List<String>) = routes.any { it.matches(path) }
    fun isPublic(method: HttpMethod, path: List<String>) = public.any { it.permits(method, path) }
}

class ServiceBuilder {
    val endpoints = mutableListOf<Endpoint>()
    fun get(path: String, handler: Handler) = add(HttpMethod.Get, path, handler)
    fun post(path: String, handler: Handler) = add(HttpMethod.Post, path, handler)
    fun put(path: String, handler: Handler) = add(HttpMethod.Put, path, handler)
    fun patch(path: String, handler: Handler) = add(HttpMethod.Patch, path, handler)
    private fun add(method: HttpMethod, path: String, handler: Handler) { endpoints += Endpoint(method, PathPattern(path), handler) }
}

fun service(name: String, gatewayPaths: List<String>, publicPaths: List<String>, build: ServiceBuilder.() -> Unit) =
    Service(name, gatewayPaths, publicPaths, ServiceBuilder().apply(build).endpoints)

/**
 * The gateway plus each service's web layer: route → authenticate → authorize → controller, with the
 * platform GlobalErrorHandler's mapping of every failure to an [ApiError] body.
 */
class Gateway(private val services: List<Service>, private val tokens: TokenVerifier) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val requestIds = AtomicLong()

    suspend fun handle(call: ApplicationCall) {
        val method = call.request.httpMethod
        val rawPath = call.request.path()
        if (rawPath == "/actuator/health" || rawPath == "/actuator/info") return actuator(call, rawPath)
        val path = PathPattern.split(rawPath).map { it.decodeURLPart() }
        val service = services.firstOrNull { it.routes(path) } ?: return gatewayNotFound(call, rawPath)

        val reply = try {
            val principal = tokens.authenticate(call)
            if (principal == null && !service.isPublic(method, path)) throw unauthorized()
            dispatch(call, service, method, rawPath, path, principal)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpFailure) {
            error(e.status, e.error)
        } catch (e: DomainException) {
            error(statusOf(e.code), ApiError(e.code, e.message, e.fields))
        } catch (e: Exception) {
            log.error("Unhandled error", e)
            error(HttpStatusCode.InternalServerError, ApiError(ApiError.INTERNAL, "Something went wrong"))
        }
        send(call, reply)
    }

    private suspend fun dispatch(
        call: ApplicationCall, service: Service, method: HttpMethod, rawPath: String, path: List<String>, principal: Principal?,
    ): Reply {
        val matching = service.endpoints.mapNotNull { e -> e.pattern.capture(path)?.let { e to it } }
        if (matching.isEmpty()) {
            throw HttpFailure(HttpStatusCode.NotFound, ApiError(ApiError.NOT_FOUND, "No static resource ${rawPath.removePrefix("/")}."))
        }
        val (endpoint, vars) = matching.filter { it.first.method == method }.minByOrNull { it.first.pattern.variableCount }
            ?: run {
                call.response.header(HttpHeaders.Allow, matching.map { it.first.method.value }.distinct().joinToString(", "))
                throw HttpFailure(HttpStatusCode.MethodNotAllowed, ApiError(ApiError.VALIDATION, "Request method '${method.value}' is not supported."))
            }
        return endpoint.handler(Exchange(call, vars, principal))
    }

    private fun error(status: HttpStatusCode, error: ApiError) = json(error, status)

    private suspend fun send(call: ApplicationCall, reply: Reply) = when (reply) {
        is Reply.Json -> call.respondBytes(reply.body.toByteArray(), ContentType.Application.Json, reply.status)
        is Reply.Empty -> call.respondBytes(ByteArray(0), null, reply.status)
    }

    /** Spring Cloud Gateway without a matching route: Spring Boot's default error body. */
    private suspend fun gatewayNotFound(call: ApplicationCall, rawPath: String) {
        val body = buildJsonObject {
            put("timestamp", OffsetDateTime.now(ZoneOffset.UTC).format(TIMESTAMP))
            put("path", rawPath)
            put("status", 404)
            put("error", "Not Found")
            put("requestId", UUID.randomUUID().toString().take(8) + "-" + requestIds.incrementAndGet())
        }
        call.respondBytes(FakeJson.encodeToString(body).toByteArray(), ContentType.Application.Json, HttpStatusCode.NotFound)
    }

    private suspend fun actuator(call: ApplicationCall, path: String) {
        val body = if (path.endsWith("health")) """{"status":"UP"}""" else "{}"
        call.respondText(body, ContentType("application", "vnd.spring-boot.actuator.v3+json"), HttpStatusCode.OK)
    }

    private companion object {
        val TIMESTAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    }
}

/** platform ApiErrorResponses.status: the single place where error codes meet HTTP. */
fun statusOf(code: String): HttpStatusCode = when (code) {
    ApiError.VALIDATION -> HttpStatusCode.BadRequest
    ApiError.NOT_FOUND -> HttpStatusCode.NotFound
    ApiError.CONFLICT, ApiError.SEATS_UNAVAILABLE -> HttpStatusCode.Conflict
    ApiError.UNAUTHORIZED -> HttpStatusCode.Unauthorized
    ApiError.FORBIDDEN -> HttpStatusCode.Forbidden
    ApiError.PAYMENT_FAILED -> HttpStatusCode.PaymentRequired
    else -> HttpStatusCode.InternalServerError
}
