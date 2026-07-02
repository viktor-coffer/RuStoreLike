package com.viktor.rustorelike.data.apps

import android.util.Log.i
import com.viktor.rustorelike.domain.models.ApkResource
import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.presentation.utils.PreviewData.apps
import com.viktor.rustorelike.utils.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.nio.file.Paths
import javax.inject.Inject
import kotlin.io.path.Path
import kotlin.time.Duration.Companion.seconds

class AppLocalDataSource @Inject constructor(
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) {
    //    @Suppress("SpellCheckingInspection")
    private val apps = listOf(
        // ===== FINANCE =====
        AppInfo(
            id = "finance_001",
            name = "Финансовый балансер",
            developer = "ООО Тмыв Денег",
            shortDescription = "Приложение для управления личными финансы",
            fullDescription = "Отслеживайте свои расходы и доходы, планируйте траты на неделю или месяц, получите рекомендации по оптимизации вашего бюджета",
            category = AppCategory.FINANCE,
            ageRating = "12+",
            iconUrl = "file:///android_asset/icons/ic_finance_1.png",
        ),
        AppInfo(
            id = "finance_002",
            name = "Stonks!",
            developer = "ООО «Па чирик»",
            shortDescription = "Инвестируй легко, фиксируй убытки быстро",
            fullDescription = "Интерактивная платформа для начинающих опытных инвесторов. Торгуй акциями, криптовалютой и облигациями прямо из приложения. Учись на виртуальном счете, отслеживай тренды в реальном времени и получай персональные рекомендации.",
            category = AppCategory.FINANCE,
            ageRating = "18+",
            iconUrl = "file:///android_asset/icons/ic_finance_2.png",
        ),
        AppInfo(
            id = "finance_003",
            name = "У вас нет карт, Mr. ...",
            developer = "ООО Решник",
            shortDescription = "Мобильный кардхолдер",
            fullDescription = "Забудьте о кошельке: храните все ваши платежные, дисконтные и лояльные карты в одном месте. Сканируйте, организуйте, находите мгновенно — и платите в один клик прямо из приложения. Поддержка NFC-оплаты и биометрии.",
            category = AppCategory.FINANCE,
            ageRating = "12+",
            iconUrl = "file:///android_asset/icons/ic_finance_3.png",
        ),
        AppInfo(
            id = "finance_004",
            name = "Чекер",
            developer = "ООО Ткат",
            shortDescription = "Сканируй чеки — получай баллы и скидки",
            fullDescription = "Просто наведите камеру на чек — приложение автоматически распознает товары, сумму и дату покупки. Накапливайте бонусы, участвуйте в розыгрышах и получайте персональные скидки от партнёров. Поддержка экспорт данных в Excel и PDF, синхронизация с облачным аккаунтом и история всех покупок.",
            category = AppCategory.FINANCE,
            ageRating = "12+",
            iconUrl = "file:///android_asset/icons/ic_finance_4.png",
        ),
        AppInfo(
            id = "finance_005",
            name = "Банка Шпротов",
            developer = "АО Гриф Запрещен",
            shortDescription = "Агрегатор банковских услуг",
            fullDescription = "Единая точка входа в мир ваших финансов: проверяйте балансы счетов и карт из нескольких банков, управляйте подписками, анализируйте траты и получайте персональные советы по экономии. Поддержка мобильного банкинга ведущих банков, экспорта отчетов и настройки целей бюджета.",
            category = AppCategory.FINANCE,
            ageRating = "16+",
            iconUrl = "file:///android_asset/icons/ic_finance_5.png",
        ),


        // ===== TOOLS =====
        AppInfo(
            id = "tools_001",
            name = "Мультитул",
            developer = "ИП Калашников",
            shortDescription = "Комплексный набор инструментов для повседневных задач",
            fullDescription = "Единое приложение, объединяющее линейку полезных инструментов: калькулятор, конвертер величин, компас, уровень, лупу, уровень шума и т.д. Удобный интерфейс, поддержка темной темы и быстрый доступ через виджеты.",
            category = AppCategory.TOOLS,
            ageRating = "0+",
            iconUrl = "file:///android_asset/icons/ic_instruments_1.png",
        ),
        AppInfo(
            id = "tools_002",
            name = "Рулетка",
            developer = "АО Последний додеп",
            shortDescription = "Измеряй расстояния и размеры прямо на телефоне",
            fullDescription = "Используйте камеру и распознавание объектов для измерения длины, ширины и высоты реальных предметов. Поддержка вертикального и горизонтального измерений, сохранение замеров, калькулятор площади и объёма, а также экспорт результатов в PDF.",
            category = AppCategory.TOOLS,
            ageRating = "0+",
            iconUrl = "file:///android_asset/icons/ic_instruments_2.png",
        ),

        // ===== GAMES =====
        AppInfo(
            id = "games_001",
            name = "Battle Pass Ultimate",
            developer = "ZBox X PassiveAudition Lizard",
            shortDescription = "Эпические сражения и неоновые битвы в MOBA-арене",
            fullDescription = "Присоединяйся к масштабным 5×5 битвам на уникальной арене с меняющимися условиями! Выбирай героя из десятков персонажей, развивай навыки, прокачивай батл-пас и покоряй лиги соревнований. Поддержка локального мультиплеера, ежедневные квесты и динамические апдейты контента.",
            category = AppCategory.GAMES,
            ageRating = "6+",
            iconUrl = "file:///android_asset/icons/ic_games_1.png",
        ),
        AppInfo(
            id = "games_002",
            name = "Last Рогалик: Dark Blood Soul Age",
            developer = "ИП Сидоров",
            shortDescription = "Классический roguelike с процедурной генерацией и сложным боем",
            fullDescription = "Погрузитесь в темное фэнтези-мир, где каждый шаг — риск, а каждая смерть — урок. Процедурно генерируемые подземелья, уникальные классы героев, предметы с рандомными аффиксами и беспощадный бой по клеткам. Возможность перезапуска с сохранением прогресса в стиле «одно жизнь», системой реликвий и множеством сложных боссов.",
            category = AppCategory.GAMES,
            ageRating = "6+",
            iconUrl = "file:///android_asset/icons/ic_games_2.png",
        ),

        // ===== GOVERNMENT =====
        AppInfo(
            id = "gov_001",
            name = "Налог ФЛ",
            developer = "ФНС России",
            shortDescription = "Личный кабинет налогоплательщика",
            fullDescription = "Просмотр задолженностей, оплата налогов, подача декларации 3-НДФЛ, вычеты и уведомления от ФНС.",
            category = AppCategory.GOVERNMENT,
            ageRating = "16+",
            iconUrl = "file:///android_asset/icons/ic_government_2.png",
        ),
        AppInfo(
            id = "gov_002",
            name = "Услуги",
            developer = "ЗАО Лучшие из лучших",
            shortDescription = "Портал государственных услуг: запись к врачу, оплата штрафов, загранпаспорт, налоги и электронные документы",
            fullDescription = "Запись к врачу, оплата штрафов ГИБДД, оформление загранпаспорта, налоговые уведомления и электронные документы.",
            category = AppCategory.GOVERNMENT,
            ageRating = "0+",
            iconUrl = "file:///android_asset/icons/ic_government_1.png",
        ),

        // ===== TRANSPORT =====
        AppInfo(
            id = "trans_001",
            name = "А Карты",
            developer = "Контора...",
            shortDescription = "Карточный навигатор для городского и междугороднего транспорта",
            fullDescription = "Мгновенный поиск ближайших маршрутов, автобусов и троллейбусов в режиме реального времени. Поддержка офлайн-карт, интуитивная прокладка маршрутов с учётом пробок и замен, а также уведомления о приближении транспорта. Режим «Путешествие» для поездок в другие города с подсказками по пересадкам и остановкам.",
            category = AppCategory.TRANSPORT,
            ageRating = "12+",
            iconUrl = "file:///android_asset/icons/ic_transport_1.png",
        ),
        AppInfo(
            id = "trans_002",
            name = "Билеты Пассажирам",
            developer = "ООО Полиполист",
            shortDescription = "Покупка билетов на поезд",
            fullDescription = "Расписание поездов, покупка электронных билетов, регистрация на рейс, электронная посадка и бонусная программа.",
            category = AppCategory.TRANSPORT,
            ageRating = "0+",
            iconUrl = "file:///android_asset/icons/ic_transport_2.png",
        ),
    ).mapIndexed { index, app ->
        app.copy(
            screenshotUrls = listOf(
                "file:///android_asset/screenshots/screenshot_1.png",
                "file:///android_asset/screenshots/screenshot_2.png",
                "file:///android_asset/screenshots/screenshot_3.png",
                "file:///android_asset/screenshots/screenshot_4.png",
            ),
            apk = run {
                val i = (index % 2) + 1
                ApkResource.Local(
                    assetsPath = Path("apks/simple_app_$i.apk.uncompressed"),
                    name = "simple_app_$i",
                    packageName = "com.viktor.simpleapp$i"
                )
            }
        )
    }
    var temp = 0 // 0 - ок, 1 - вернуть на один результат больше, -1 - выбросить исключение

    suspend fun getApp(id: String): AppInfo? = withContext(dispatcher) {
        delay(0.5.seconds)
        return@withContext apps.find { it.id == id }
    }

    suspend fun getAppsByCategory(category: AppCategory?): List<AppInfo> =
        withContext(dispatcher) {
            delay(0.5.seconds)
            return@withContext if (category == null) apps else apps.filter { it.category == category }
        }

    suspend fun getCategoryStats(): Map<AppCategory, Int> = withContext(dispatcher) {
        delay(0.5.seconds)
        val res = apps.groupBy { it.category }.mapValues { it.value.size }
        try {
            when (temp) {
                0 -> {
                    return@withContext res.let {
                        it - it.keys.last()
                    }
                }
                1 -> return@withContext res
                -1 -> throw Exception("Ошибка при получении статистики категорий")
            }
        } finally {
            temp = (if (temp < 1) temp + 1 else -1)
        }
        error("temp should be -1, 0 or 1")

    }

    suspend fun searchApps(query: String): List<AppInfo> = withContext(dispatcher) {
        delay(0.5.seconds)
        return@withContext apps.filter { it.name.contains(query, ignoreCase = true) }
    }

    suspend fun getPopularApps(): List<AppInfo> = withContext(dispatcher) {
        delay(0.5.seconds)
        return@withContext apps.sortedByDescending { it.name.length }.take(3)
    }

    suspend fun getSuggestions(query: String): List<String> = withContext(dispatcher) {
        delay(0.5.seconds)
        return@withContext apps.asSequence()
            .distinctBy { it.name }
            .filter { it.name.contains(query, ignoreCase = true) }
            .map { it.name }
            .toList()
    }
}