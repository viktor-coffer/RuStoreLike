package com.viktor.rustorelike.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RuStoreColors.Blue,
    // Используется для: кнопки «Скачать» / «Установить», активная иконка bottom bar,
    // обводка поля поиска при фокусе (фото 6 — синяя рамка)

    onPrimary = Color.White,
    // Текст/иконка поверх primary (текст на кнопке «Скачать»)

    primaryContainer = RuStoreColors.BlueVariant,
    // Нажатое / выделенное состояние primary-элементов

    onPrimaryContainer = Color.White,

    secondary = RuStoreColors.Dark_SurfaceVariant,
    // Chips категорий («Топ категории», «Событие внутри»), фон тегов

    onSecondary = RuStoreColors.Dark_OnBackground,

    background = RuStoreColors.Dark_Background,
    // Фон Scaffold на всех экранах

    onBackground = RuStoreColors.Dark_OnBackground,
    // Основной текст: названия приложений, заголовки секций

    surface = RuStoreColors.Dark_Surface,
    // Фон карточек AppItem, BottomNavigationBar, SearchBar, карточки приложения

    onSurface = RuStoreColors.Dark_OnSurface,
    // Текст на поверхностях: название в карточке

    surfaceVariant = RuStoreColors.Dark_SurfaceVariant,
    // Вложенные контейнеры: фон chips в поиске (фото 3), фон кнопок категорий

    onSurfaceVariant = RuStoreColors.Dark_OnSurfaceVariant,
    // Вторичный текст: описание под названием, количество оценок, разработчик

    outline = RuStoreColors.Dark_Outline,
    // Разделители между секциями витрины

    error = RuStoreColors.Error,
    onError = RuStoreColors.OnError,
)

private val LightColorScheme = lightColorScheme(
    primary = RuStoreColors.Blue,
    onPrimary = Color.White,
    primaryContainer = RuStoreColors.BlueVariant,
    onPrimaryContainer = Color.White,

    secondary = RuStoreColors.Light_SurfaceVariant,
    onSecondary = RuStoreColors.Light_OnBackground,

    background = RuStoreColors.Light_Background,
    onBackground = RuStoreColors.Light_OnBackground,

    surface = RuStoreColors.Light_Surface,
    onSurface = RuStoreColors.Light_OnSurface,

    surfaceVariant = RuStoreColors.Light_SurfaceVariant,
    onSurfaceVariant = RuStoreColors.Light_OnSurfaceVariant,

    outline = RuStoreColors.Light_Outline,

    error = RuStoreColors.Error,
    onError = RuStoreColors.OnError,
)

@Composable
fun RuStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RuStoreTypography,
        content = content,
    )
}
