package com.viktor.rustorelike.presentation.utils

import com.viktor.rustorelike.domain.models.AppInstallationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.roundToInt

inline fun <reified T : Any> MutableStateFlow<in T>.updateIfIs(block: (T) -> T?): T? {
    while (true) {
        val prevValue = value
        if (prevValue !is T) return null

        val nextValue = block(prevValue) ?: return null
        if (compareAndSet(prevValue, nextValue)) {
            return nextValue
        }
    }
}

inline fun <reified T> MutableStateFlow<T>.setIf(
    newValue: T,
    predicate: (T) -> Boolean,
): Boolean {
    while (true) {
        val prevValue = value
        if (!predicate(prevValue)) return false

        if (compareAndSet(prevValue, newValue)) {
            return true
        }
    }
}

inline infix fun Boolean.elseDo(action: () -> Unit) {
    if (!this) action()
}

val AppInstallationState.Downloading.uiProgress
    get() = (progress * 100).roundToInt()

val AppInstallationState.Installing.uiProgress
    get() = (progress * 100).roundToInt()