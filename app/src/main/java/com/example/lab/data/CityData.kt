package com.example.lab.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

data class CityCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

data class Recommendation(
    val id: String,
    val title: String,
    val description: String,
    val details: String,
    val icon: ImageVector,
)

data class FeaturedRecommendation(
    val categoryId: String,
    val categoryTitle: String,
    val recommendation: Recommendation,
)

object CityData {
    const val cityName = "Самара"

    val categories: List<CityCategory> = listOf(
        CityCategory(
            id = "coffee",
            title = "Кофейни",
            subtitle = "Куда зайти за фильтром и десертом",
            icon = Icons.Filled.LocalCafe,
        ),
        CityCategory(
            id = "restaurants",
            title = "Рестораны",
            subtitle = "Места для обеда, ужина и встреч",
            icon = Icons.Filled.Restaurant,
        ),
        CityCategory(
            id = "kids",
            title = "Для детей",
            subtitle = "Семейные локации и активности",
            icon = Icons.Filled.ChildFriendly,
        ),
        CityCategory(
            id = "parks",
            title = "Парки",
            subtitle = "Прогулки, спорт и отдых у воды",
            icon = Icons.Filled.Park,
        ),
        CityCategory(
            id = "malls",
            title = "Торговые центры",
            subtitle = "Шопинг и развлечения в помещении",
            icon = Icons.Filled.ShoppingBag,
        ),
    )

    private val recommendationsByCategory: Map<String, List<Recommendation>> = mapOf(
        "coffee" to listOf(
            Recommendation(
                id = "skuratov",
                title = "Skuratov Coffee",
                description = "Спешелти-кофе, спокойная атмосфера и удобные столы для работы.",
                details = "Подходит для утреннего старта. Часто проводят каппинги и мини-лекции про зерно.",
                icon = Icons.Filled.Star,
            ),
            Recommendation(
                id = "white_cup",
                title = "White Cup",
                description = "Минималистичный интерьер и хороший выбор фильтр-кофе.",
                details = "Удобно зайти на короткую встречу. По вечерам обычно спокойно и не шумно.",
                icon = Icons.Filled.LocalCafe,
            ),
            Recommendation(
                id = "volga_coffee",
                title = "Volga Coffee Lab",
                description = "Авторские напитки и сезонное меню.",
                details = "Сильная бариста-команда и альтернативные методы заваривания для любителей экспериментов.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "morning_embankment",
                title = "Утро на Набережной",
                description = "Кофейня рядом с прогулочной зоной у Волги.",
                details = "Хорошая точка для старта прогулки: кофе to go и лёгкие завтраки.",
                icon = Icons.Filled.Favorite,
            ),
            Recommendation(
                id = "bean_room",
                title = "Bean Room",
                description = "Небольшая локальная кофейня с десертами.",
                details = "Подходит для неформальных встреч и работы с ноутбуком в середине дня.",
                icon = Icons.Filled.Star,
            ),
        ),
        "restaurants" to listOf(
            Recommendation(
                id = "volga_grill",
                title = "Volga Grill",
                description = "Мясо на гриле и авторские соусы.",
                details = "Хорошо подходит для ужина компанией. Лучше бронировать стол вечером.",
                icon = Icons.Filled.Restaurant,
            ),
            Recommendation(
                id = "pane_vino",
                title = "Pane & Vino",
                description = "Итальянская кухня, паста и пицца из дровяной печи.",
                details = "Уютное место для семейного ужина и неспешного обеда в выходные.",
                icon = Icons.Filled.Star,
            ),
            Recommendation(
                id = "fish_market",
                title = "Рыбный рынок",
                description = "Блюда из рыбы и морепродуктов.",
                details = "Хороший выбор для тех, кто хочет лёгкий ужин и сезонные морские позиции.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "vostok_city",
                title = "Восток City",
                description = "Паназиатская кухня и быстрое обслуживание.",
                details = "Подходит для обеда в рабочий день, есть удобные комбо и бизнес-ланч.",
                icon = Icons.Filled.Favorite,
            ),
            Recommendation(
                id = "syrovarnya",
                title = "Сыроварня Самара",
                description = "Европейское меню и блюда с фермерскими сырами.",
                details = "Выбирают для праздничных ужинов и встреч с гостями города.",
                icon = Icons.Filled.Star,
            ),
        ),
        "kids" to listOf(
            Recommendation(
                id = "galileo",
                title = "Парк чудес Галилео",
                description = "Интерактивные экспонаты и научные шоу.",
                details = "Ребёнок может изучать физику через игру. Лучше выделить не меньше 2 часов.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "funky_town",
                title = "Funky Town",
                description = "Большой семейный развлекательный центр.",
                details = "Аттракционы, игровые автоматы и зоны для дней рождения.",
                icon = Icons.Filled.Star,
            ),
            Recommendation(
                id = "aquarelle",
                title = "Семейный центр Акварель",
                description = "Творческие мастер-классы и игровые программы.",
                details = "Есть короткие занятия для детей 5-10 лет и зоны ожидания для родителей.",
                icon = Icons.Filled.Favorite,
            ),
            Recommendation(
                id = "junior_tech",
                title = "Junior Tech Lab",
                description = "Робототехника и программирование для школьников.",
                details = "Хороший вариант, если ребёнку интересны технологии и практические задачи.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "kids_science",
                title = "Детский научный клуб",
                description = "Короткие интенсивы по химии и биологии.",
                details = "Часто проводят занятия по выходным; формат больше образовательный, чем развлекательный.",
                icon = Icons.Filled.Star,
            ),
        ),
        "parks" to listOf(
            Recommendation(
                id = "strukovsky",
                title = "Струковский сад",
                description = "Исторический парк в центре города.",
                details = "Подходит для неспешных прогулок, летних мероприятий и фотосессий.",
                icon = Icons.Filled.Park,
            ),
            Recommendation(
                id = "gagarin_park",
                title = "Парк Гагарина",
                description = "Прогулочные аллеи и зоны для активного отдыха.",
                details = "Можно совместить спокойную прогулку и катание на аттракционах.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "zagorodny",
                title = "Загородный парк",
                description = "Зелёная зона для пробежек и пикников.",
                details = "Много тени и длинные маршруты, удобно приходить утром или вечером.",
                icon = Icons.Filled.Star,
            ),
            Recommendation(
                id = "embankment",
                title = "Набережная Волги",
                description = "Главная прогулочная точка с красивыми видами.",
                details = "Лучшее время для посещения - закат. Есть велодорожки и кафе рядом.",
                icon = Icons.Filled.Favorite,
            ),
            Recommendation(
                id = "botanic",
                title = "Ботанический сад",
                description = "Тихая территория с редкими видами растений.",
                details = "Подходит для спокойного отдыха без городского шума.",
                icon = Icons.Filled.Park,
            ),
        ),
        "malls" to listOf(
            Recommendation(
                id = "kosmoport",
                title = "ТРК Космопорт",
                description = "Крупный торговый центр с фудкортом и кинотеатром.",
                details = "Хороший вариант на плохую погоду: можно совместить покупки и отдых.",
                icon = Icons.Filled.ShoppingBag,
            ),
            Recommendation(
                id = "gudok",
                title = "ТК Гудок",
                description = "Современное пространство с магазинами и развлечениями.",
                details = "Часто проходят сезонные акции и семейные мероприятия.",
                icon = Icons.Filled.Star,
            ),
            Recommendation(
                id = "mega",
                title = "МЕГА Самара",
                description = "Большой выбор брендов и удобная парковка.",
                details = "Подходит для длительного шопинга и поездок всей семьёй.",
                icon = Icons.Filled.Explore,
            ),
            Recommendation(
                id = "aurora",
                title = "ТРК Аврора",
                description = "Магазины одежды, техника и кафе.",
                details = "Удобно заехать по пути из центра и быстро закрыть бытовые покупки.",
                icon = Icons.Filled.Favorite,
            ),
            Recommendation(
                id = "park_house",
                title = "ТРК Парк Хаус",
                description = "Классический торговый центр с ежедневным трафиком.",
                details = "Надёжный вариант для повседневных покупок и кино по вечерам.",
                icon = Icons.Filled.ShoppingBag,
            ),
        ),
    )

    fun categoryById(categoryId: String): CityCategory? =
        categories.firstOrNull { it.id == categoryId }

    fun recommendationsByCategory(categoryId: String): List<Recommendation> =
        recommendationsByCategory[categoryId].orEmpty()

    fun recommendationById(categoryId: String, recommendationId: String): Recommendation? =
        recommendationsByCategory(categoryId).firstOrNull { it.id == recommendationId }

    fun featuredRecommendations(): List<FeaturedRecommendation> =
        categories.mapNotNull { category ->
            recommendationsByCategory(category.id).firstOrNull()?.let { first ->
                FeaturedRecommendation(
                    categoryId = category.id,
                    categoryTitle = category.title,
                    recommendation = first,
                )
            }
        }

    fun favoriteRecommendations(): List<FeaturedRecommendation> =
        categories.take(4).mapNotNull { category ->
            recommendationsByCategory(category.id).getOrNull(1)?.let { pick ->
                FeaturedRecommendation(
                    categoryId = category.id,
                    categoryTitle = category.title,
                    recommendation = pick,
                )
            }
        }
}
