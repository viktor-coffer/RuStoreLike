package com.viktor.rustorelike.presentation.theme

import androidx.compose.ui.graphics.Color

object RuStoreColors {

    // --- Акцентный синий (кнопка «Скачать», активная вкладка) ---
    val Blue = Color(0xFF2B7EFF)
    val BlueVariant = Color(0xFF1A6EEF)       // нажатое состояние кнопки

    // --- Тёмная тема ---
    val Dark_Background = Color(0xFF191919)   // фон всех экранов
    val Dark_Surface = Color(0xFF242424)      // карточки, bottom bar, search bar
    val Dark_SurfaceVariant = Color(0xFF2E2E2E) // вложенные контейнеры, chips
    val Dark_OnBackground = Color(0xFFFFFFFF) // основной текст
    val Dark_OnSurface = Color(0xFFFFFFFF)
    val Dark_OnSurfaceVariant = Color(0xFF8A8A8A) // вторичный текст (описание, рейтинг)
    val Dark_Outline = Color(0xFF3A3A3A)      // разделители, обводки

    // --- Светлая тема ---
    val Light_Background = Color(0xFFF2F2F2)  // фон всех экранов
    val Light_Surface = Color(0xFFFFFFFF)     // карточки, bottom bar
    val Light_SurfaceVariant = Color(0xFFEDEDED) // chips, вложенные контейнеры
    val Light_OnBackground = Color(0xFF111111)
    val Light_OnSurface = Color(0xFF111111)
    val Light_OnSurfaceVariant = Color(0xFF6B6B6B)
    val Light_Outline = Color(0xFFDDDDDD)

    // --- Семантические цвета (одинаковы в обеих темах) ---
    val Error = Color(0xFFFF453A)             // ошибки сети, предупреждения
    val OnError = Color(0xFFFFFFFF)
    val Success = Color(0xFF30D158)           // бейдж «Топ категории» (зелёный)
    val Rating = Color(0xFFFFCC00)            // звёзды рейтинга
}