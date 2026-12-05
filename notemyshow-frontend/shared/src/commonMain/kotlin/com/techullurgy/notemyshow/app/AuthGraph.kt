package com.techullurgy.notemyshow.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.techullurgy.notemyshow.core.viewmodel.rememberComponentViewModelNavEntryDecorator
import com.techullurgy.notemyshow.core.navigation.LoginRoute
import com.techullurgy.notemyshow.core.navigation.NavSavedStateConfiguration
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.PhoneLoginRoute
import com.techullurgy.notemyshow.core.navigation.RegisterRoute
import com.techullurgy.notemyshow.core.navigation.VerifyOtpRoute
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginScreen
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginScreen
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterScreen
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpScreen

/** Signed-out graph. A verified session flips the root to [MainGraph] (conditional navigation). */
@Composable
internal fun AuthGraph() {
    val backStack = rememberNavBackStack(NavSavedStateConfiguration, LoginRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    val verify = { challenge: com.techullurgy.notemyshow.common.dto.OtpChallenge, destination: String ->
        navigator.navigate(VerifyOtpRoute(challenge, destination))
    }
    NavDisplay(
        backStack = backStack,
        onBack = { navigator.back() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberComponentViewModelNavEntryDecorator(),
        ),
        transitionSpec = forwardTransition,
        popTransitionSpec = backTransition,
        predictivePopTransitionSpec = { backTransition() },
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(
                    onPhoneLogin = { navigator.navigate(PhoneLoginRoute) },
                    onRegister = { navigator.navigate(RegisterRoute) },
                    onVerify = verify,
                )
            }
            entry<RegisterRoute> { RegisterScreen(onBack = { navigator.back() }, onVerify = verify) }
            entry<PhoneLoginRoute> { PhoneLoginScreen(onBack = { navigator.back() }, onCodeSent = verify) }
            entry<VerifyOtpRoute> { key -> VerifyOtpScreen(key.challenge, key.destination, onBack = { navigator.back() }) }
        },
    )
}
