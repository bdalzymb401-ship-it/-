package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.i18n.AppLang
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID

enum class PreviewPalette(
    val key: String,
    val labelEn: String,
    val labelAr: String,
    val primaryHex: String,
    val secondaryHex: String,
    val primary: Color,
    val secondary: Color,
    val containerDark: Color,
    val containerLight: Color
) {
    EMERALD(
        key = "EMERALD",
        labelEn = "Emerald",
        labelAr = "زمردي",
        primaryHex = "0xFF10B981",
        secondaryHex = "0xFF6366F1",
        primary = Color(0xFF10B981),
        secondary = Color(0xFF6366F1),
        containerDark = Color(0xFF0B3B2E),
        containerLight = Color(0xFFD1FAE5)
    ),
    INDIGO(
        key = "INDIGO",
        labelEn = "Royal Indigo",
        labelAr = "نيلي ملكي",
        primaryHex = "0xFF6366F1",
        secondaryHex = "0xFF22D3EE",
        primary = Color(0xFF6366F1),
        secondary = Color(0xFF22D3EE),
        containerDark = Color(0xFF1E2258),
        containerLight = Color(0xFFE0E7FF)
    ),
    OCEAN(
        key = "OCEAN",
        labelEn = "Sapphire",
        labelAr = "ياقوتي",
        primaryHex = "0xFF0EA5E9",
        secondaryHex = "0xFF14B8A6",
        primary = Color(0xFF0EA5E9),
        secondary = Color(0xFF14B8A6),
        containerDark = Color(0xFF0B3148),
        containerLight = Color(0xFFE0F2FE)
    ),
    AMBER(
        key = "AMBER",
        labelEn = "Gold Amber",
        labelAr = "كهرماني",
        primaryHex = "0xFFF59E0B",
        secondaryHex = "0xFFEA580C",
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFEA580C),
        containerDark = Color(0xFF3E2908),
        containerLight = Color(0xFFFEF3C7)
    ),
    ROSE(
        key = "ROSE",
        labelEn = "Velvet Rose",
        labelAr = "وردي فاخر",
        primaryHex = "0xFFF43F5E",
        secondaryHex = "0xFFA855F7",
        primary = Color(0xFFF43F5E),
        secondary = Color(0xFFA855F7),
        containerDark = Color(0xFF471526),
        containerLight = Color(0xFFFFE4E6)
    ),
    SLATE(
        key = "SLATE",
        labelEn = "Titanium",
        labelAr = "تيتانيوم",
        primaryHex = "0xFF64748B",
        secondaryHex = "0xFF0EA5E9",
        primary = Color(0xFF64748B),
        secondary = Color(0xFF0EA5E9),
        containerDark = Color(0xFF1E293B),
        containerLight = Color(0xFFE2E8F0)
    );

    fun label(lang: AppLang): String = if (lang == AppLang.AR) labelAr else labelEn

    companion object {
        fun fromKey(raw: String?): PreviewPalette =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: EMERALD
    }
}

enum class ComponentCategory { LAYOUT, ACTIONS, INPUTS, DISPLAY }

enum class ComponentType(
    val titleEn: String,
    val titleAr: String,
    val category: ComponentCategory,
    val defaultLabelEn: String,
    val defaultLabelAr: String,
    val defaultSubEn: String = "",
    val defaultSubAr: String = ""
) {
    TOP_BAR("Top App Bar", "شريط علوي", ComponentCategory.LAYOUT, "Home", "الرئيسية", "Material 3 Header", "رأس الصفحة"),
    HERO_BANNER("Hero Banner", "بانر رئيسي", ComponentCategory.DISPLAY, "Featured Collection", "المجموعة المميزة", "Crafted for modern mobile experiences", "مصمم لتجربة هاتف عصرية"),
    HEADLINE("Headline", "عنوان رئيسي", ComponentCategory.DISPLAY, "Welcome Back", "أهلاً بعودتك"),
    BODY_TEXT("Body Text", "فقرة نصية", ComponentCategory.DISPLAY, "Organize tasks, preview interfaces, and export clean Jetpack Compose code.", "نظّم مهامك، عاين الواجهات، وصدّر أكواد Jetpack Compose نظيفة."),
    PRIMARY_BUTTON("Primary Button", "زر أساسي", ComponentCategory.ACTIONS, "Get Started", "ابدأ الآن"),
    OUTLINED_BUTTON("Outlined Button", "زر محدد", ComponentCategory.ACTIONS, "Learn More", "اعرف المزيد"),
    FEATURE_CARD("Feature Card", "بطاقة مميزة", ComponentCategory.DISPLAY, "Smart Analytics", "تحليلات ذكية", "Track growth in real time", "تابع الأداء لحظة بلحظة"),
    STAT_ROW("Stat Metrics Row", "صف مؤشرات", ComponentCategory.DISPLAY, "1.2K Active", "١.٢ ألف نشط", "98% Rating", "٩٨٪ تقييم"),
    LIST_ITEM("List Item", "عنصر قائمة", ComponentCategory.DISPLAY, "Daily Summary", "الملخص اليومي", "Updated 5 minutes ago", "محدّث منذ ٥ دقائق"),
    TEXT_FIELD("Text Field", "حقل إدخال", ComponentCategory.INPUTS, "Search or enter text", "ابحث أو أدخل النص"),
    TOGGLE_SWITCH("Toggle Switch", "مفتاح تبديل", ComponentCategory.INPUTS, "Enable Notifications", "تفعيل الإشعارات", "Instant updates", "إشعارات فورية"),
    CHIP_ROW("Filter Chips", "شرائح تصفية", ComponentCategory.ACTIONS, "All, Popular, New", "الكل، الشائع، الجديد"),
    PROGRESS_BAR("Progress Bar", "شريط تقدم", ComponentCategory.DISPLAY, "Completion", "نسبة الإنجاز", "68%", "٦٨٪"),
    DIVIDER("Divider", "فاصل", ComponentCategory.LAYOUT, "", ""),
    SPACER("Spacer", "مسافة فارغة", ComponentCategory.LAYOUT, "", ""),
    BOTTOM_NAV("Bottom Nav Preview", "شريط تنقل سفلي", ComponentCategory.LAYOUT, "Home, Explore, Saved, Profile", "الرئيسية، استكشف، المحفوظات، حسابي");

    fun title(lang: AppLang): String = if (lang == AppLang.AR) titleAr else titleEn

    companion object {
        fun fromName(raw: String?): ComponentType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BODY_TEXT
    }
}

enum class ComponentStyle(val titleEn: String, val titleAr: String) {
    PRIMARY("Primary", "أساسي"),
    SECONDARY("Secondary", "ثانوي"),
    SURFACE("Elevated Surface", "سطح بارز"),
    OUTLINED("Outlined", "محدد");

    fun title(lang: AppLang): String = if (lang == AppLang.AR) titleAr else titleEn

    companion object {
        fun fromName(raw: String?): ComponentStyle =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PRIMARY
    }
}

data class UiComponent(
    val id: String = "cmp_${UUID.randomUUID().toString().take(8)}",
    val type: ComponentType = ComponentType.BODY_TEXT,
    val labelEn: String = "",
    val labelAr: String = "",
    val subTextEn: String = "",
    val subTextAr: String = "",
    val style: ComponentStyle = ComponentStyle.PRIMARY,
    val iconKey: String = "STAR",
    val checked: Boolean = true,
    val progress: Float = 0.68f
) {
    fun label(lang: AppLang): String =
        if (lang == AppLang.AR) labelAr.ifBlank { labelEn } else labelEn.ifBlank { labelAr }

    fun subText(lang: AppLang): String =
        if (lang == AppLang.AR) subTextAr.ifBlank { subTextEn } else subTextEn.ifBlank { subTextAr }

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "type" to type.name,
        "labelEn" to labelEn.take(200),
        "labelAr" to labelAr.take(200),
        "subTextEn" to subTextEn.take(240),
        "subTextAr" to subTextAr.take(240),
        "style" to style.name,
        "iconKey" to iconKey.take(32),
        "checked" to checked,
        "progress" to progress.coerceIn(0f, 1f).toDouble()
    )

    companion object {
        fun fromMap(map: Map<*, *>): UiComponent {
            val rawType = map["type"] as? String
            val rawStyle = map["style"] as? String
            return UiComponent(
                id = (map["id"] as? String).takeUnless { it.isNullOrBlank() }
                    ?: "cmp_${UUID.randomUUID().toString().take(8)}",
                type = ComponentType.fromName(rawType),
                labelEn = (map["labelEn"] as? String).orEmpty(),
                labelAr = (map["labelAr"] as? String).orEmpty(),
                subTextEn = (map["subTextEn"] as? String).orEmpty(),
                subTextAr = (map["subTextAr"] as? String).orEmpty(),
                style = ComponentStyle.fromName(rawStyle),
                iconKey = (map["iconKey"] as? String).orEmpty().ifBlank { "STAR" },
                checked = (map["checked"] as? Boolean) ?: true,
                progress = ((map["progress"] as? Number)?.toFloat() ?: 0.68f).coerceIn(0f, 1f)
            )
        }
    }
}

data class UiScreen(
    val id: String = "scr_${UUID.randomUUID().toString().take(8)}",
    val titleEn: String = "Home",
    val titleAr: String = "الرئيسية",
    val route: String = "home",
    val components: List<UiComponent> = emptyList()
) {
    fun title(lang: AppLang): String =
        if (lang == AppLang.AR) titleAr.ifBlank { titleEn } else titleEn.ifBlank { titleAr }

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "titleEn" to titleEn.take(60),
        "titleAr" to titleAr.take(60),
        "route" to route.take(40).ifBlank { "screen" },
        "components" to components.take(30).map { it.toMap() }
    )

    companion object {
        fun fromMap(map: Map<*, *>): UiScreen {
            val rawList = map["components"] as? List<*> ?: emptyList<Any>()
            return UiScreen(
                id = (map["id"] as? String).takeUnless { it.isNullOrBlank() }
                    ?: "scr_${UUID.randomUUID().toString().take(8)}",
                titleEn = (map["titleEn"] as? String).orEmpty().ifBlank { "Screen" },
                titleAr = (map["titleAr"] as? String).orEmpty().ifBlank { "شاشة" },
                route = (map["route"] as? String).orEmpty().ifBlank { "screen" },
                components = rawList.mapNotNull { (it as? Map<*, *>)?.let(UiComponent::fromMap) }
            )
        }
    }
}

data class AppProject(
    val id: String = "",
    val userId: String = "",
    val nameEn: String = "My Android App",
    val nameAr: String = "تطبيقي",
    val packageName: String = "com.studio.myapp",
    val description: String = "",
    val templateKey: String = "BLANK",
    val minSdk: Int = 24,
    val targetSdk: Int = 36,
    val versionName: String = "1.0.0",
    val versionCode: Int = 1,
    val paletteKey: String = PreviewPalette.EMERALD.key,
    val darkPreview: Boolean = true,
    val rtlPreview: Boolean = true,
    val screens: List<UiScreen> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val palette: PreviewPalette get() = PreviewPalette.fromKey(paletteKey)

    fun displayName(lang: AppLang): String =
        if (lang == AppLang.AR) nameAr.ifBlank { nameEn } else nameEn.ifBlank { nameAr }

    val totalComponents: Int get() = screens.sumOf { it.components.size }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val preferredLanguage: String = "ar",
    val themeMode: String = "dark",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiGenerationRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prompt: String = "",
    val language: String = "ar",
    val resultTitle: String = "",
    val resultSummary: String = "",
    val screenCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AiBlueprintResult(
    val nameEn: String,
    val nameAr: String,
    val packageName: String,
    val description: String,
    val paletteKey: String,
    val darkPreview: Boolean,
    val summary: String,
    val screens: List<UiScreen>
)

data class AppTemplate(
    val key: String,
    val nameEn: String,
    val nameAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val categoryEn: String,
    val categoryAr: String,
    val palette: PreviewPalette,
    val darkPreview: Boolean,
    val screens: List<UiScreen>
) {
    fun name(lang: AppLang): String = if (lang == AppLang.AR) nameAr else nameEn
    fun subtitle(lang: AppLang): String = if (lang == AppLang.AR) subtitleAr else subtitleEn
    fun category(lang: AppLang): String = if (lang == AppLang.AR) categoryAr else categoryEn
}

val AvailableIcons = listOf(
    "STAR", "HOME", "COFFEE", "FITNESS", "SHOPPING", "BOLT",
    "HEART", "PERSON", "SETTINGS", "CHECK", "ANALYTICS", "BOOKMARK",
    "NOTIFICATION", "SEARCH", "SPARK", "CODE"
)
