package com.viktor.rustorelike.domain.models

import java.nio.file.Path
import kotlin.io.path.Path

enum class AppCategory(val title: String) {
    FINANCE("Финансы"),
    TOOLS("Инструменты"),
    GAMES("Игры"),
    GOVERNMENT("Государственные"),
    TRANSPORT("Транспорт")
}

data class AppInfo(
    val id: String, // TODO: Можно заменить на value class
    val name: String,
    val developer: String,
    val shortDescription: String,
    val fullDescription: String,
    val category: AppCategory,
    val ageRating: String, // e.g. "0+", "12+"
    val iconUrl: String,
    val screenshotUrls: List<String> = emptyList(),
    val apk: ApkResource = ApkResource.Local(
        assetsPath = Path("apks/simple_app_1.apk.uncompressed"),
        name = "updateApk.apk",
        packageName = "com.viktor.simpleapp1",
    ),
)

sealed interface ApkResource {
    val name: String
    val packageName: String

    data class Local(
        val assetsPath: Path,
        override val name: String,
        override val packageName: String,
    ) : ApkResource

    data class Remote(
        val url: String,
        override val name: String,
        override val packageName: String,
    ) : ApkResource
}
