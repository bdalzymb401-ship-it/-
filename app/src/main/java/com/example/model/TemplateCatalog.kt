package com.example.model

object TemplateCatalog {

    val all: List<AppTemplate> = listOf(
        AppTemplate(
            key = "CAFE",
            nameEn = "RoastLab Coffee",
            nameAr = "روست لاب قهوة",
            subtitleEn = "Specialty café ordering & loyalty rewards",
            subtitleAr = "تطبيق طلب قهوة مختصة ونظام مكافآت",
            categoryEn = "Commerce",
            categoryAr = "تجارة",
            palette = PreviewPalette.AMBER,
            darkPreview = true,
            screens = listOf(
                UiScreen(
                    id = "scr_cafe_home",
                    titleEn = "Menu",
                    titleAr = "القائمة",
                    route = "menu",
                    components = listOf(
                        UiComponent("c1", ComponentType.TOP_BAR, "RoastLab", "روست لاب", "Artisan Roastery", "محمصة مختصة", ComponentStyle.PRIMARY, "COFFEE"),
                        UiComponent("c2", ComponentType.HERO_BANNER, "Ethiopian Reserve", "إثيوبي فاخر", "Single-origin pour over • Seasonal", "محصول موسمي أحادي المصدر", ComponentStyle.PRIMARY, "COFFEE"),
                        UiComponent("c3", ComponentType.CHIP_ROW, "Espresso,Cold Brew,Matcha,Pastry", "إسبريسو،بارد،ماتشا،مخبوزات", "", "", ComponentStyle.SECONDARY, "STAR"),
                        UiComponent("c4", ComponentType.LIST_ITEM, "Velvet Latte • $5.50", "لاتيه مخملي • ٢١ ر.س", "Double ristretto with silky oat milk", "إسبريسو مزدوج مع حليب شوفان", ComponentStyle.SURFACE, "COFFEE"),
                        UiComponent("c5", ComponentType.LIST_ITEM, "Pistachio Cortado • $6.00", "كورتادو فستق • ٢٣ ر.س", "House roasted espresso & pistachio cream", "إسبريسو محمص مع كريمة الفستق", ComponentStyle.SURFACE, "STAR"),
                        UiComponent("c6", ComponentType.PROGRESS_BAR, "Rewards Progress", "تقدم المكافآت", "2 cups to a free drink", "كوبان على مشروب مجاني", ComponentStyle.PRIMARY, "HEART", progress = 0.72f),
                        UiComponent("c7", ComponentType.PRIMARY_BUTTON, "Order Now", "اطلب الآن", "", "", ComponentStyle.PRIMARY, "SHOPPING"),
                        UiComponent("c8", ComponentType.BOTTOM_NAV, "Menu,Cart,Rewards,Profile", "القائمة،السلة،المكافآت،حسابي", "", "", ComponentStyle.SURFACE, "HOME")
                    )
                ),
                UiScreen(
                    id = "scr_cafe_rewards",
                    titleEn = "Rewards",
                    titleAr = "المكافآت",
                    route = "rewards",
                    components = listOf(
                        UiComponent("c9", ComponentType.TOP_BAR, "My Rewards", "مكافآتي", "Gold Member", "عضو ذهبي", ComponentStyle.PRIMARY, "STAR"),
                        UiComponent("c10", ComponentType.STAT_ROW, "840 Points", "٨٤٠ نقطة", "14 Orders", "١٤ طلبًا", ComponentStyle.PRIMARY, "SPARK"),
                        UiComponent("c11", ComponentType.FEATURE_CARD, "Free Drink Voucher", "قسيمة مشروب مجاني", "Redeemable on any handcrafted latte", "صالحة على جميع المشروبات المختصة", ComponentStyle.SURFACE, "COFFEE"),
                        UiComponent("c12", ComponentType.TOGGLE_SWITCH, "Order Ready Alerts", "تنبيهات جاهزية الطلب", "Notify when barista finishes your cup", "إشعار عند جهوزية طلبك", ComponentStyle.PRIMARY, "NOTIFICATION", checked = true),
                        UiComponent("c13", ComponentType.OUTLINED_BUTTON, "Share Referral Code", "مشاركة رمز الدعوة", "", "", ComponentStyle.OUTLINED, "HEART")
                    )
                )
            )
        ),
        AppTemplate(
            key = "FITNESS",
            nameEn = "PulseFit Studio",
            nameAr = "بالس فيت",
            subtitleEn = "Daily workouts, streaks & body metrics",
            subtitleAr = "تمارين يومية، تتبع النشاط والقياسات",
            categoryEn = "Health",
            categoryAr = "صحة",
            palette = PreviewPalette.EMERALD,
            darkPreview = true,
            screens = listOf(
                UiScreen(
                    id = "scr_fit_home",
                    titleEn = "Dashboard",
                    titleAr = "اليوم",
                    route = "dashboard",
                    components = listOf(
                        UiComponent("f1", ComponentType.TOP_BAR, "PulseFit", "بالس فيت", "12-Day Streak", "سلسلة ١٢ يومًا", ComponentStyle.PRIMARY, "FITNESS"),
                        UiComponent("f2", ComponentType.STAT_ROW, "640 kcal", "٦٤٠ سعرة", "48 min", "٤٨ دقيقة", ComponentStyle.PRIMARY, "BOLT"),
                        UiComponent("f3", ComponentType.HERO_BANNER, "Morning HIIT Burn", "كارديو الصباح المكثف", "25 min • High Intensity • Full Body", "٢٥ دقيقة • عالي الشدة • كامل الجسم", ComponentStyle.PRIMARY, "FITNESS"),
                        UiComponent("f4", ComponentType.PROGRESS_BAR, "Weekly Goal", "الهدف الأسبوعي", "4 of 5 sessions completed", "٤ من ٥ جلسات مكتملة", ComponentStyle.PRIMARY, "CHECK", progress = 0.80f),
                        UiComponent("f5", ComponentType.LIST_ITEM, "Core Mobility Flow", "مرونة الجذع", "15 min • Recovery", "١٥ دقيقة • استشفاء", ComponentStyle.SURFACE, "HEART"),
                        UiComponent("f6", ComponentType.PRIMARY_BUTTON, "Start Workout", "ابدأ التمرين", "", "", ComponentStyle.PRIMARY, "BOLT"),
                        UiComponent("f7", ComponentType.BOTTOM_NAV, "Today,Plans,Stats,Profile", "اليوم،الخطط،الإحصاء،حسابي", "", "", ComponentStyle.SURFACE, "HOME")
                    )
                ),
                UiScreen(
                    id = "scr_fit_settings",
                    titleEn = "Goals",
                    titleAr = "الأهداف",
                    route = "goals",
                    components = listOf(
                        UiComponent("f8", ComponentType.TOP_BAR, "Training Goals", "أهداف التدريب", "Customize plan", "خصّص خطتك", ComponentStyle.PRIMARY, "SETTINGS"),
                        UiComponent("f9", ComponentType.FEATURE_CARD, "Daily Active Target", "الهدف النشط اليومي", "500 active calories per day", "٥٠٠ سعرة نشطة يوميًا", ComponentStyle.SURFACE, "ANALYTICS"),
                        UiComponent("f10", ComponentType.TOGGLE_SWITCH, "Hydration Reminders", "تذكير شرب الماء", "Every 90 minutes", "كل ٩٠ دقيقة", ComponentStyle.PRIMARY, "NOTIFICATION", checked = true),
                        UiComponent("f11", ComponentType.TOGGLE_SWITCH, "Auto Pause Timer", "إيقاف المؤقت تلقائيًا", "During rest breaks", "أثناء فترات الراحة", ComponentStyle.PRIMARY, "FITNESS", checked = false),
                        UiComponent("f12", ComponentType.PRIMARY_BUTTON, "Save Plan", "حفظ الخطة", "", "", ComponentStyle.PRIMARY, "CHECK")
                    )
                )
            )
        ),
        AppTemplate(
            key = "COMMERCE",
            nameEn = "Atelier Shop",
            nameAr = "أتيليه شوب",
            subtitleEn = "Minimal luxury storefront & fast checkout",
            subtitleAr = "متجر إلكتروني فاخر بتجربة شراء سلسة",
            categoryEn = "Store",
            categoryAr = "متجر",
            palette = PreviewPalette.INDIGO,
            darkPreview = false,
            screens = listOf(
                UiScreen(
                    id = "scr_shop_home",
                    titleEn = "Discover",
                    titleAr = "اكتشف",
                    route = "discover",
                    components = listOf(
                        UiComponent("s1", ComponentType.TOP_BAR, "Atelier", "أتيليه", "Autumn Collection", "مجموعة الخريف", ComponentStyle.PRIMARY, "SHOPPING"),
                        UiComponent("s2", ComponentType.TEXT_FIELD, "Search bags, watches, sneakers...", "ابحث عن حقائب، ساعات، أحذية...", "", "", ComponentStyle.OUTLINED, "SEARCH"),
                        UiComponent("s3", ComponentType.HERO_BANNER, "Minimal Essentials", "أساسيات عصرية", "Up to 30% off new arrivals", "خصم حتى ٣٠٪ على الوصول الجديد", ComponentStyle.PRIMARY, "SPARK"),
                        UiComponent("s4", ComponentType.CHIP_ROW, "All,Watches,Leather,Audio", "الكل،ساعات،جلديات،صوتيات", "", "", ComponentStyle.SECONDARY, "STAR"),
                        UiComponent("s5", ComponentType.FEATURE_CARD, "Chronos Matte Watch", "ساعة كرونوس مات", "Sapphire glass • $249", "زجاج ياقوتي • ٩٢٠ ر.س", ComponentStyle.SURFACE, "STAR"),
                        UiComponent("s6", ComponentType.PRIMARY_BUTTON, "View Cart (2)", "عرض السلة (٢)", "", "", ComponentStyle.PRIMARY, "SHOPPING"),
                        UiComponent("s7", ComponentType.BOTTOM_NAV, "Shop,Categories,Saved,Account", "المتجر،الأقسام،المفضلة،حسابي", "", "", ComponentStyle.SURFACE, "HOME")
                    )
                )
            )
        ),
        AppTemplate(
            key = "TASKS",
            nameEn = "FocusFlow Tasks",
            nameAr = "فوكس فلو",
            subtitleEn = "Clean task planner & deep focus tracking",
            subtitleAr = "إدارة مهام ذكية وتتبع التركيز اليومي",
            categoryEn = "Productivity",
            categoryAr = "إنتاجية",
            palette = PreviewPalette.OCEAN,
            darkPreview = true,
            screens = listOf(
                UiScreen(
                    id = "scr_task_home",
                    titleEn = "Today",
                    titleAr = "مهام اليوم",
                    route = "today",
                    components = listOf(
                        UiComponent("t1", ComponentType.TOP_BAR, "FocusFlow", "فوكس فلو", "Tuesday • 4 tasks left", "الثلاثاء • ٤ مهام متبقية", ComponentStyle.PRIMARY, "CHECK"),
                        UiComponent("t2", ComponentType.PROGRESS_BAR, "Daily Progress", "إنجاز اليوم", "6 of 10 done", "٦ من ١٠ مكتملة", ComponentStyle.PRIMARY, "ANALYTICS", progress = 0.6f),
                        UiComponent("t3", ComponentType.LIST_ITEM, "Ship onboarding screen", "إطلاق شاشة الترحيب", "High priority • Design", "أولوية عالية • تصميم", ComponentStyle.SURFACE, "SPARK"),
                        UiComponent("t4", ComponentType.LIST_ITEM, "Review Q4 roadmap", "مراجعة خطة الربع الرابع", "Team sync at 3:00 PM", "اجتماع الفريق ٣:٠٠ م", ComponentStyle.SURFACE, "CHECK"),
                        UiComponent("t5", ComponentType.TEXT_FIELD, "Quick add task...", "أضف مهمة سريعة...", "", "", ComponentStyle.OUTLINED, "BOLT"),
                        UiComponent("t6", ComponentType.PRIMARY_BUTTON, "Start Focus Timer", "ابدأ جلسة تركيز", "", "", ComponentStyle.PRIMARY, "BOLT")
                    )
                )
            )
        ),
        AppTemplate(
            key = "NEWS",
            nameEn = "Briefline News",
            nameAr = "بريف لاين",
            subtitleEn = "Editorial tech & design digest reader",
            subtitleAr = "قارئ أخبار تقنية وتصميم بأسلوب تحريري",
            categoryEn = "Editorial",
            categoryAr = "أخبار",
            palette = PreviewPalette.ROSE,
            darkPreview = false,
            screens = listOf(
                UiScreen(
                    id = "scr_news_home",
                    titleEn = "Feed",
                    titleAr = "الأخبار",
                    route = "feed",
                    components = listOf(
                        UiComponent("n1", ComponentType.TOP_BAR, "Briefline", "بريف لاين", "Top Stories", "أهم الأخبار", ComponentStyle.PRIMARY, "BOOKMARK"),
                        UiComponent("n2", ComponentType.CHIP_ROW, "For You,Android,AI,Design", "لك،أندرويد،ذكاء،تصميم", "", "", ComponentStyle.SECONDARY, "SPARK"),
                        UiComponent("n3", ComponentType.HERO_BANNER, "Material Design Evolves", "تطور لغة Material 3", "Expressive motion & adaptive layouts", "حركة تعبيرية وتصميم متجاوب", ComponentStyle.PRIMARY, "SPARK"),
                        UiComponent("n4", ComponentType.LIST_ITEM, "Jetpack Compose Best Practices", "أفضل ممارسات Compose", "5 min read • Engineering", "٥ دقائق • هندسة البرمجيات", ComponentStyle.SURFACE, "CODE"),
                        UiComponent("n5", ComponentType.LIST_ITEM, "Designing True RTL Apps", "تصميم تطبيقات RTL متقنة", "4 min read • UI/UX", "٤ دقائق • تجربة المستخدم", ComponentStyle.SURFACE, "STAR"),
                        UiComponent("n6", ComponentType.OUTLINED_BUTTON, "Save Digest Offline", "حفظ للقراءة لاحقًا", "", "", ComponentStyle.OUTLINED, "BOOKMARK")
                    )
                )
            )
        ),
        AppTemplate(
            key = "BLANK",
            nameEn = "Blank Canvas",
            nameAr = "مشروع فارغ",
            subtitleEn = "Clean starting point to craft from scratch",
            subtitleAr = "بداية نظيفة لبناء تطبيقك من الصفر",
            categoryEn = "Starter",
            categoryAr = "أساسي",
            palette = PreviewPalette.SLATE,
            darkPreview = true,
            screens = listOf(
                UiScreen(
                    id = "scr_blank_home",
                    titleEn = "Home",
                    titleAr = "الرئيسية",
                    route = "home",
                    components = listOf(
                        UiComponent("b1", ComponentType.TOP_BAR, "My App", "تطبيقي", "Ready to design", "جاهز للتصميم", ComponentStyle.PRIMARY, "HOME"),
                        UiComponent("b2", ComponentType.HEADLINE, "Hello, Builder!", "مرحبًا أيها المطور!", "", "", ComponentStyle.PRIMARY, "SPARK"),
                        UiComponent("b3", ComponentType.BODY_TEXT, "Add widgets or use AI Architect to build this screen.", "أضف عناصر أو استخدم المعماري الذكي لبناء هذه الشاشة.", "", "", ComponentStyle.SURFACE, "CODE"),
                        UiComponent("b4", ComponentType.PRIMARY_BUTTON, "Action Button", "زر تفاعلي", "", "", ComponentStyle.PRIMARY, "BOLT")
                    )
                )
            )
        )
    )

    fun byKey(key: String): AppTemplate =
        all.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: all.last()

    fun createProjectFromTemplate(template: AppTemplate, userId: String): AppProject {
        val slug = template.nameEn.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "app" }
        return AppProject(
            userId = userId,
            nameEn = template.nameEn,
            nameAr = template.nameAr,
            packageName = "com.studio.$slug",
            description = template.subtitleEn,
            templateKey = template.key,
            minSdk = 24,
            targetSdk = 36,
            versionName = "1.0.0",
            versionCode = 1,
            paletteKey = template.palette.key,
            darkPreview = template.darkPreview,
            rtlPreview = true,
            screens = template.screens
        )
    }
}
