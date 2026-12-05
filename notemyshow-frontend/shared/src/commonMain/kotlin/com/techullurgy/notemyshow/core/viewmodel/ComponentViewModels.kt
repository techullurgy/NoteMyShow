package com.techullurgy.notemyshow.core.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreProvider
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.ParametersDefinition

val LocalComponentViewModelStores = staticCompositionLocalOf<ViewModelStoreProvider?> { null }

/**
 * Opens a host for component-scoped ViewModels. Each component gets its own
 * [androidx.lifecycle.ViewModelStoreOwner] (keyed), so a screen is composed of small,
 * single-responsibility ViewModels instead of one god ViewModel. Stores are cleared with the host.
 */
@Composable
fun ComponentViewModelHost(content: @Composable () -> Unit) {
    val provider = rememberViewModelStoreProvider()
    CompositionLocalProvider(LocalComponentViewModelStores provides provider, content = content)
}

/** Resolves [VM] from Koin inside the component store identified by [key]. */
@Composable
inline fun <reified VM : ViewModel> componentViewModel(
    key: String,
    noinline parameters: ParametersDefinition? = null,
): VM {
    val provider = checkNotNull(LocalComponentViewModelStores.current) {
        "componentViewModel() must be called inside ComponentViewModelHost"
    }
    val owner = rememberViewModelStoreOwner(key, provider)
    return koinViewModel(viewModelStoreOwner = owner, key = key, parameters = parameters)
}
