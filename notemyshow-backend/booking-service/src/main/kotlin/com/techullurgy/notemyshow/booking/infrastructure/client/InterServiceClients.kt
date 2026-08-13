package com.techullurgy.notemyshow.booking.infrastructure.client

import com.techullurgy.notemyshow.booking.config.ServicesProperties
import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.MovieDto
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.UserDto
import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.common.events.LockSeatsCommand
import com.techullurgy.notemyshow.common.events.PaymentCompletedEvent
import com.techullurgy.notemyshow.common.events.SeatLockedEvent
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.client.RestClient
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PostExchange
import org.springframework.web.service.invoker.HttpServiceProxyFactory

@HttpExchange("/api/v1/users")
interface UserClient {
    @GetExchange("/{id}")
    fun validateUser(@PathVariable id: String): ApiResponse<UserDto>?
}

@HttpExchange("/api/v1/movies")
interface MovieClient {
    @GetExchange("/{id}")
    fun validateMovie(@PathVariable id: String): ApiResponse<MovieDto>?
}

@HttpExchange("/api/v1/shows")
interface ShowClient {
    @GetExchange("/{id}")
    fun getShowDetails(@PathVariable id: String): ApiResponse<ShowDto>?

    @PostExchange("/lock-seats")
    fun lockSeats(@RequestBody command: LockSeatsCommand): ApiResponse<SeatLockedEvent>?
}

@HttpExchange("/api/v1/payments")
interface PaymentClient {
    @PostExchange("/initiate")
    fun initiatePayment(@RequestBody command: InitiatePaymentCommand): ApiResponse<PaymentCompletedEvent>?
}


@Configuration
@EnableConfigurationProperties(ServicesProperties::class)
class HttpExchangeClientConfig(
    private val servicesProperties: ServicesProperties
) {

    @Bean
    fun userClient(builder: RestClient.Builder): UserClient {
        val restClient = builder.baseUrl(servicesProperties.userServiceUrl).build()
        val adapter = RestClientAdapter.create(restClient)
        return HttpServiceProxyFactory.builderFor(adapter).build().createClient(UserClient::class.java)
    }

    @Bean
    fun movieClient(builder: RestClient.Builder): MovieClient {
        val restClient = builder.baseUrl(servicesProperties.movieServiceUrl).build()
        val adapter = RestClientAdapter.create(restClient)
        return HttpServiceProxyFactory.builderFor(adapter).build().createClient(MovieClient::class.java)
    }

    @Bean
    fun showClient(builder: RestClient.Builder): ShowClient {
        val restClient = builder.baseUrl(servicesProperties.showServiceUrl).build()
        val adapter = RestClientAdapter.create(restClient)
        return HttpServiceProxyFactory.builderFor(adapter).build().createClient(ShowClient::class.java)
    }

    @Bean
    fun paymentClient(builder: RestClient.Builder): PaymentClient {
        val restClient = builder.baseUrl(servicesProperties.paymentServiceUrl).build()
        val adapter = RestClientAdapter.create(restClient)
        return HttpServiceProxyFactory.builderFor(adapter).build().createClient(PaymentClient::class.java)
    }
}
