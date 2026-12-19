package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.BasitColors
import kotlin.math.roundToInt

/**
 * Ported domain models & official catalogs from BASIT GitHub repository
 * (phase1Sectors.ts, freshWorldData.ts, healthyProgramsData.ts,
 * exclusivePromoData.ts, basetBenefitsData.ts).
 */

object BasitBrandInfo {
    const val PARENT_COMPANY_AR = "الشركة الوطنية اللوجستية"
    const val PARENT_COMPANY_EN = "National Logistics Company"
    const val CARD_TAGLINE_AR = "شريكك في التميز"
    const val CARD_SECTORS_AR = "الإعاشة • الضيافة • الشركات • التصدير"
    const val HOTLINE = "19000"
    const val EMAIL = "info@basitapp.com"
    const val WEBSITE = "www.basitapp.com"
    const val DEFAULT_MEMBER_NAME_AR = "أحمد محمد علي"
    const val DEFAULT_MEMBER_NAME_EN = "AHMED MOHAMED ALI"
    const val DEFAULT_MEMBER_ID = "BASIT-000001"
    const val DEFAULT_TIER = "PLATINUM MEMBER"
    const val EXCLUSIVE_DISCOUNT_PCT = 10
}

enum class OrderCategory(val labelAr: String) {
    MEALS("وجبات"),
    SUPPLIES("توريدات"),
    CONTRACTS("عقود"),
}

enum class OrderStatus(val labelAr: String) {
    DELIVERED("تم التسليم"),
    IN_PROGRESS("قيد التنفيذ"),
    UNDER_REVIEW("قيد المراجعة"),
}

data class BasitOrderItem(
    val id: String,
    val titleAr: String,
    val metaAr: String,
    val priceEgp: Int?,
    val statusLabelAr: String,
    val status: OrderStatus,
    val category: OrderCategory,
    val referenceCode: String,
    val roomId: Long = 0L,
    val quantity: Int = 1,
    val deliveryZone: String? = null,
    val notes: String? = null,
)

data class CateringMealPackage(
    val id: String,
    val segment: String, // "factory" | "healthy"
    val nameAr: String,
    val subtitleAr: String,
    val unitAr: String,
    val priceEgp: Int,
)

data class HealthyProgram(
    val id: String,
    val nameAr: String,
    val calorieRange: String,
    val descriptionAr: String,
)

data class BasitSector(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
)

data class B2BLocationPin(
    val id: String,
    val labelAr: String,
    val coords: String,
)

data class ExclusivePromoProduct(
    val id: String,
    val titleAr: String,
    val weightAr: String,
    val subtitleAr: String,
    val originalPriceEgp: Int,
    val discountPct: Int = BasitBrandInfo.EXCLUSIVE_DISCOUNT_PCT,
    val promoCode: String,
    val accentColor: Color,
) {
    val discountedPriceEgp: Int
        get() = (originalPriceEgp * (1.0 - discountPct / 100.0)).roundToInt()
}

data class SeasonalOffer(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val discountPct: Int = 10,
)

object BasitCatalog {

    val mealPackages: List<CateringMealPackage> = listOf(
        CateringMealPackage(
            id = "fw_factory_microwavable_box",
            segment = "factory",
            nameAr = "علبة وجبة المصنع الحرارية B2B",
            subtitleAr = "بروتين مشوي + أرز بالخلطة + خضار سوتيه + سلطة محكمة الغلق",
            unitAr = "وجبة كاملة 550 جم",
            priceEgp = 165,
        ),
        CateringMealPackage(
            id = "fw_microwave_variety_pack",
            segment = "factory",
            nameAr = "باقة وجبات الوردية المتنوعة",
            subtitleAr = "تشكيلة وجبات ميكرويف حرارية للورديات الصباحية والمسائية",
            unitAr = "عبوة مزدوجة للوردية",
            priceEgp = 190,
        ),
        CateringMealPackage(
            id = "cat_healthy_protein_bowl",
            segment = "healthy",
            nameAr = "وجبة بروتين صحي متوازن للشركات والجيم",
            subtitleAr = "صدور دجاج مشوية بالزعتر + كينوا وأرز بني + خضار محسوب السعرات",
            unitAr = "وجبة صحية 480 جم",
            priceEgp = 185,
        ),
        CateringMealPackage(
            id = "cat_clinical_hospital_meal",
            segment = "healthy",
            nameAr = "وجبة تغذية علاجية ومستشفيات",
            subtitleAr = "بروتين قليل الصوديوم + خضار سوتيه معقم طبياً وفق الجداول العلاجية",
            unitAr = "وجبة علاجية معقمة",
            priceEgp = 175,
        ),
        CateringMealPackage(
            id = "cat_charcoal_grills_pack",
            segment = "healthy",
            nameAr = "بوكس مشويات الفحم للشركات والضيافة",
            subtitleAr = "كفتة وشيش طاووق مشوي على الفحم مع أرز بسمتي وسلطة طحينة",
            unitAr = "وجبة ضيافة 600 جم",
            priceEgp = 220,
        ),
    )

    val healthyPrograms: List<HealthyProgram> = listOf(
        HealthyProgram("rashaqa", "رشاقة", "340–445 سعرة", "مسار خفض الوزن عالي الألياف والبروتين الصافي"),
        HealthyProgram("rashaqa_plus", "رشاقة بلس", "290–470 سعرة", "برنامج حرق متقدم بوجبات مشبعة ومنخفضة الكربوهيدرات"),
        HealthyProgram("fit_life", "فيت لايف", "440–590 سعرة", "توازن يومي مثالي لنمط الحياة النشط وموظفي الشركات"),
        HealthyProgram("fit_life_plus", "فيت لايف بلس", "460–690 سعرة", "طاقة عالية وكتلة عضلية للرياضيين والأكاديميات"),
        HealthyProgram("power", "باور", "690–790 سعرة", "تغذية رياضية مكثفة لبناء الأداء البدني والقدرة"),
    )

    val sectors: List<BasitSector> = listOf(
        BasitSector(
            id = "factories",
            titleAr = "المصانع وخطوط الإنتاج",
            subtitleAr = "إعاشة الورديات الثلاث، التغليف الحراري، وبوابات المصانع المتعاقدة",
            badgeAr = "المصانع",
            icon = Icons.Rounded.Factory,
            iconTint = BasitColors.BurgundyPrimary,
            iconBg = BasitColors.BurgundySoftContainer,
        ),
        BasitSector(
            id = "companies",
            titleAr = "الشركات والمقرات",
            subtitleAr = "وجبات الموظفين اليومية وبوكسات الاجتماعات التنفيذية",
            badgeAr = "تعاقد الشركات",
            icon = Icons.Rounded.Business,
            iconTint = BasitColors.RoyalGoldDeep,
            iconBg = BasitColors.RoyalGoldSoftContainer,
        ),
        BasitSector(
            id = "central_kitchens",
            titleAr = "شبكة المطابخ المركزية",
            subtitleAr = "تشغيل واعتماد 5 مطابخ مركزية بمعايير HACCP على مستوى الجمهورية",
            badgeAr = "5 مطابخ مركزية",
            icon = Icons.Rounded.RestaurantMenu,
            iconTint = BasitColors.BurgundyGlow,
            iconBg = BasitColors.BurgundySoftContainer,
        ),
        BasitSector(
            id = "schools",
            titleAr = "المدارس والجامعات",
            subtitleAr = "تغذية طلابية آمنة ومراقبة غذائياً (HACCP) طوال العام الدراسي",
            badgeAr = "إعاشة المدارس",
            icon = Icons.Rounded.School,
            iconTint = BasitColors.SectorEmerald,
            iconBg = BasitColors.SectorEmeraldSoft,
        ),
        BasitSector(
            id = "hospitals",
            titleAr = "المستشفيات والمراكز الطبية",
            subtitleAr = "وجبات علاجية محسوبة السعرات للمرضى ومناوبات الأطقم الطبية",
            badgeAr = "المستشفيات",
            icon = Icons.Rounded.LocalHospital,
            iconTint = BasitColors.BurgundyPrimary,
            iconBg = BasitColors.BurgundySoftContainer,
        ),
        BasitSector(
            id = "conferences_buffets",
            titleAr = "المؤتمرات والبوفيهات",
            subtitleAr = "أوبن بوفيه مفتوح، كوفي بريك، ومحطات طهي حية للوفود",
            badgeAr = "المؤتمرات",
            icon = Icons.Rounded.Groups,
            iconTint = BasitColors.RoyalGoldDeep,
            iconBg = BasitColors.RoyalGoldSoftContainer,
        ),
        BasitSector(
            id = "oil_rigs_remote",
            titleAr = "البريمة وشركات البترول",
            subtitleAr = "تغذية حقول البترول والبريمة والمواقع النائية على أطراف مصر",
            badgeAr = "المواقع النائية",
            icon = Icons.Rounded.LocalGasStation,
            iconTint = BasitColors.SectorNight,
            iconBg = BasitColors.BurgundyMutedContainer,
        ),
        BasitSector(
            id = "parties_events",
            titleAr = "الحفلات والمناسبات",
            subtitleAr = "الأفراح، أعياد الميلاد، والولائم الخاصة بتجهيز كامل",
            badgeAr = "حفلات وأفراح",
            icon = Icons.Rounded.Celebration,
            iconTint = BasitColors.BurgundyGlow,
            iconBg = BasitColors.BurgundySoftContainer,
        ),
        BasitSector(
            id = "gnh_export",
            titleAr = "حصاد النيل الأخضر",
            subtitleAr = "تصدير الحاصلات الزراعية والتمور الفاخرة للأسواق الدولية",
            badgeAr = "التصدير الزراعي",
            icon = Icons.Rounded.Eco,
            iconTint = BasitColors.SectorEmerald,
            iconBg = BasitColors.SectorEmeraldSoft,
        ),
        BasitSector(
            id = "restaurants_dev",
            titleAr = "تطوير المطاعم القائمة",
            subtitleAr = "إعادة هيكلة القوائم، التشغيل المركزي، وسلاسل الإمداد",
            badgeAr = "باسط زيرو",
            icon = Icons.Rounded.Storefront,
            iconTint = BasitColors.RoyalGoldDeep,
            iconBg = BasitColors.RoyalGoldSoftContainer,
        ),
        BasitSector(
            id = "umrah",
            titleAr = "رحلات العمرة",
            subtitleAr = "برامج إعاشة وضيافة متكاملة للمعتمرين طوال العام",
            badgeAr = "عمرة طوال العام",
            icon = Icons.Rounded.Mosque,
            iconTint = BasitColors.BurgundyDeep,
            iconBg = BasitColors.BurgundySoftContainer,
        ),
        BasitSector(
            id = "stadiums",
            titleAr = "الملاعب والأكاديميات",
            subtitleAr = "تغذية رياضية معتمدة للفرق والأكاديميات الرياضية",
            badgeAr = "الزي رقم 10",
            icon = Icons.Rounded.SportsSoccer,
            iconTint = BasitColors.SectorEmerald,
            iconBg = BasitColors.SectorEmeraldSoft,
        ),
    )

    val industrialLocations: List<B2BLocationPin> = listOf(
        B2BLocationPin("pin_badr", "المنطقة الصناعية — مدينة بدر", "30.138° N, 31.737° E"),
        B2BLocationPin("pin_capital", "العاصمة الإدارية الجديدة", "30.013° N, 31.741° E"),
        B2BLocationPin("pin_shorouk", "مدينة الشروق — محور السادات", "30.121° N, 31.608° E"),
        B2BLocationPin("pin_10ramadan", "العاشر من رمضان — منطقة A3", "30.292° N, 31.742° E"),
        B2BLocationPin("pin_madinaty", "مدينتي والتجمع الخامس", "30.088° N, 31.635° E"),
    )

    val exclusiveFridayProducts: List<ExclusivePromoProduct> = listOf(
        ExclusivePromoProduct(
            id = "wadi_dates_700g",
            titleAr = "كرتونة تمر الوادي الفاخر",
            weightAr = "700 جرام",
            subtitleAr = "تمور فاخرة بجودة التصدير من مزارع الوطنية اللوجستية",
            originalPriceEgp = 180,
            discountPct = 10,
            promoCode = "BASIT-D4AF37",
            accentColor = BasitColors.RoyalGold,
        ),
        ExclusivePromoProduct(
            id = "royal_nut_honey_450g",
            titleAr = "عسل طبيعي بالمكسرات الفاخرة",
            weightAr = "450 جرام",
            subtitleAr = "عسل نحل طبيعي غني بأفخر أنواع المكسرات المحمصة",
            originalPriceEgp = 340,
            discountPct = 10,
            promoCode = "BASIT-B4A532",
            accentColor = BasitColors.RoyalGoldOlive,
        ),
        ExclusivePromoProduct(
            id = "iranian_saffron_100",
            titleAr = "زعفران إيراني نقي 100%",
            weightAr = "عبوة ذهبية فاخرة",
            subtitleAr = "خيوط زعفران منتقاة في عبوة هدايا ذهبية معتمدة",
            originalPriceEgp = 480,
            discountPct = 10,
            promoCode = "BASIT-VIP10",
            accentColor = BasitColors.BurgundyGlow,
        ),
    )

    val seasonalOffers: List<SeasonalOffer> = listOf(
        SeasonalOffer(
            id = "eid_adha_meat",
            titleAr = "لحوم الأضحية والطازج",
            subtitleAr = "بوكس مبرد لقطعيات اللحم الطازج البلدي (جريد A)",
            badgeAr = "خصم 10%",
        ),
        SeasonalOffer(
            id = "ramadan_carton",
            titleAr = "كرتونة التموين الرمضاني",
            subtitleAr = "السلع الأساسية المتكاملة للموظفين والشركات",
            badgeAr = "خصم 10%",
        ),
        SeasonalOffer(
            id = "eid_kahk_box",
            titleAr = "علبة كحك وبسكويت العيد",
            subtitleAr = "منتجات طازجة من المطابخ المركزية",
            badgeAr = "خصم 10%",
        ),
        SeasonalOffer(
            id = "zadi_ramadan_dates",
            titleAr = "تمور زادي — الوادي والمجدول",
            subtitleAr = "مقاسات S, M, L وجامبو وسوبر جامبو (جودة A & AB)",
            badgeAr = "خصم 10%",
        ),
        SeasonalOffer(
            id = "mawlid_sweet_box",
            titleAr = "صندوق حلاوة المولد الخشبي",
            subtitleAr = "سمسمية، فستقية، ملبن، وقشطة في عبوة تراثية",
            badgeAr = "خصم 10%",
        ),
        SeasonalOffer(
            id = "entertainment_10",
            titleAr = "السيرك والسينمات والترفيه",
            subtitleAr = "مزايا حصرية للعاملين بالشركات المتعاقدة مع باسط",
            badgeAr = "خصم 10%",
        ),
    )

    val cardBackBenefits: List<String> = listOf(
        "خصومات الوجبات",
        "خدمات الضيافة",
        "عروض الشركاء",
        "برامج التغذية الصحية",
        "خدمات الشركات",
        "خدمات حصرية للأعضاء",
    )

    val initialOrders: List<BasitOrderItem> = listOf(
        BasitOrderItem(
            id = "seed_1",
            titleAr = "توريد وجبات الوردية — مدينة بدر",
            metaAr = "علبة وجبة المصنع الحرارية B2B • مرجع #BS-1042",
            priceEgp = 165,
            statusLabelAr = "تم التسليم اليوم",
            status = OrderStatus.DELIVERED,
            category = OrderCategory.MEALS,
            referenceCode = "#BS-1042",
        ),
        BasitOrderItem(
            id = "seed_2",
            titleAr = "شحنة خضروات وفواكه طازجة",
            metaAr = "حصاد النيل الأخضر • مرجع #BS-1039",
            priceEgp = null,
            statusLabelAr = "قيد التجهيز والشحن",
            status = OrderStatus.IN_PROGRESS,
            category = OrderCategory.SUPPLIES,
            referenceCode = "#BS-1039",
        ),
        BasitOrderItem(
            id = "seed_3",
            titleAr = "كرتونة تمر الوادي الفاخر 700 جم",
            metaAr = "عرض الجمعة الحصري (بعد خصم 10%) • مرجع #BS-1035",
            priceEgp = 162,
            statusLabelAr = "بانتظار الاعتماد",
            status = OrderStatus.UNDER_REVIEW,
            category = OrderCategory.SUPPLIES,
            referenceCode = "#BS-1035",
        ),
        BasitOrderItem(
            id = "seed_4",
            titleAr = "عقد إعاشة شهري — العاشر من رمضان",
            metaAr = "قسم العقود والشركات • مرجع #CT-208",
            priceEgp = null,
            statusLabelAr = "ساري • مراجعة التجديد",
            status = OrderStatus.UNDER_REVIEW,
            category = OrderCategory.CONTRACTS,
            referenceCode = "#CT-208",
        ),
    )
}
