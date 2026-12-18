package com.example.model

import androidx.compose.ui.graphics.Color

enum class Screen {
    HOME,
    WARDROBE,
    MAKEUP_STUDIO,
    MAP,
    CLOTHING_SHOP,
    MAKEUP_SHOP,
    APPLE_STORE,
    GYM,
    BEACH,
    COLLECTION,
    PROFILE
}

enum class HairStyle(val displayName: String, val price: Int, val isStarter: Boolean) {
    LONG_WAVY("Pelo Suelto Ondulado", 0, true),
    TWIN_TAILS("Coletas Dulces", 0, true),
    HIGH_BUN("Moño Alto Kawaii", 0, true),
    SLEEK_STRAIGHT("Pelo Suelto Liso", 60, false),
    DOUBLE_BUNS("Doble Moñito", 85, false),
    BRAIDED_TAILS("Coletas Trenzadas", 95, false),
    CUTE_BOB("Melena Bob", 70, false)
}

enum class HairColor(val displayName: String, val baseColor: Color, val shadeColor: Color, val highlightColor: Color) {
    GOLDEN_BLONDE("Rubio Tania", Color(0xFFF3D598), Color(0xFFDCBA74), Color(0xFFFFF5D4)),
    HONEY_BLONDE("Rubio Miel", Color(0xFFE7B65A), Color(0xFFC58A2C), Color(0xFFFFDF94)),
    PLATINUM_BLONDE("Rubio Platino", Color(0xFFFAF0C8), Color(0xFFE0CCA0), Color(0xFFFFFFFF)),
    STRAWBERRY_PINK("Rosa Fresa", Color(0xFFFFB2CC), Color(0xFFE07EA3), Color(0xFFFFE0EC)),
    PASTEL_LAVENDER("Lavanda Sueño", Color(0xFFD5BEFF), Color(0xFFA88BE0), Color(0xFFF0E6FF)),
    CARAMEL_BROWN("Castaño Caramelo", Color(0xFFA97455), Color(0xFF7D4E34), Color(0xFFD49E7C))
}

enum class WardrobeCategory(val label: String) {
    HAIR("Peinados"),
    TOPS("Camisetas"),
    BOTTOMS("Pantalones"),
    SHOES("Zapatos"),
    ACCESSORIES("Accesorios")
}

enum class AccessorySlot(val label: String) {
    EYEWEAR_AUDIO("Gafas y Audio"),
    TECH_HAND("Tech y Mano"),
    JEWELRY_WATCH("Joyas y Reloj"),
    BAG("Bolsos")
}

enum class TopStyle {
    HOODIE, TSHIRT_HEART, CROP_TOP, KNIT_SWEATER, BOW_SHIRT, SPORT_TOP, CARDIGAN, CHERRY_BLOUSE
}

enum class BottomStyle {
    JEANS, DENIM_SHORTS, PLEATED_SKIRT, WIDE_PANTS, SPORT_LEGGINGS, TULLE_SKIRT, BEACH_SHORTS, SPORT_SHORTS
}

enum class ShoeStyle {
    WHITE_SNEAKERS, WARM_BOOTS, SUMMER_SANDALS, MARY_JANES, PINK_RUNNERS, CREAM_ANKLE_BOOTS
}

enum class AccessoryVisualType {
    HEART_SUNGLASSES,
    ROUND_GLASSES,
    PASTEL_HEADPHONES,
    AIRPODS,
    IPHONE,
    IPAD,
    MACBOOK,
    APPLE_WATCH,
    PEARL_NECKLACE,
    STAR_EARRINGS,
    QUILTED_BAG,
    MINI_BACKPACK,
    BEACH_TOTE
}

enum class ShopOrigin {
    STARTER,
    CLOTHING_SHOP,
    APPLE_STORE
}

data class TopItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val style: TopStyle,
    val primaryColor: Color,
    val accentColor: Color,
    val price: Int,
    val isStarter: Boolean = false
)

data class BottomItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val style: BottomStyle,
    val primaryColor: Color,
    val accentColor: Color,
    val price: Int,
    val isStarter: Boolean = false
)

data class ShoeItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val style: ShoeStyle,
    val primaryColor: Color,
    val accentColor: Color,
    val price: Int,
    val isStarter: Boolean = false
)

data class AccessoryItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val slot: AccessorySlot,
    val visualType: AccessoryVisualType,
    val primaryColor: Color,
    val accentColor: Color,
    val price: Int,
    val shopOrigin: ShopOrigin,
    val isStarter: Boolean = false
)

enum class MakeupCategory(val label: String) {
    EYESHADOW("Sombras"),
    BLUSH("Rubor"),
    EYELASHES("Pestañas"),
    LIPSTICK("Labiales")
}

enum class LashStyle(val label: String) {
    NATURAL("Natural"),
    LONG("Largas"),
    VOLUMINOUS("Voluminosas"),
    STARRY("Estrella")
}

data class MakeupItem(
    val id: String,
    val name: String,
    val category: MakeupCategory,
    val color: Color,
    val secondaryColor: Color = color,
    val lashStyle: LashStyle = LashStyle.NATURAL,
    val intensity: Float = 0.7f,
    val price: Int,
    val isStarter: Boolean = false
)

data class TaniaAppearance(
    val hairStyle: HairStyle = HairStyle.LONG_WAVY,
    val hairColor: HairColor = HairColor.GOLDEN_BLONDE,
    val topId: String = "top_sweater_charcoal",
    val bottomId: String = "bot_jeans_gray",
    val shoesId: String = "shoe_sneakers_white",
    val eyewearAudioId: String? = null,
    val techHandId: String? = null,
    val jewelryId: String? = null,
    val bagId: String? = null,
    val eyeshadowId: String = "eye_natural",
    val blushId: String = "blush_natural",
    val eyelashesId: String = "lash_natural",
    val lipstickId: String = "lip_nude"
)

enum class GymExercise(
    val title: String,
    val subtitle: String,
    val targetReps: Int,
    val strengthGain: Int,
    val xpGain: Int,
    val coinReward: Int
) {
    SQUATS("Sentadillas", "Fortalece piernas y equilibrio", 8, 12, 25, 25),
    PUSHUPS("Flexiones", "Fuerza en brazos y postura", 8, 14, 30, 30),
    CRUNCHES("Abdominales", "Core firme y energía", 10, 11, 25, 25),
    CARDIO("Cardio", "Saltos divertidos y resistencia", 12, 15, 35, 35)
}

enum class BeachActivity {
    IDLE,
    SUNBATHING,
    SWIMMING,
    PHOTO_MODE,
    COCKTAIL
}

enum class BeachPose(val label: String, val emoji: String) {
    PEACE("Pose Paz", "✌️"),
    HEART("Corazón", "🫶"),
    STAR("Estrella Pop", "⭐"),
    JUMP("Salto Alegre", "✨")
}

enum class CocktailType(
    val title: String,
    val glassColor: Color,
    val garnishColor: Color,
    val description: String
) {
    PINA_COLADA("Piña Colada", Color(0xFFFFE57F), Color(0xFFFFB74D), "Dulce piña y coco cremoso"),
    STRAWBERRY_BREEZE("Brisa de Fresa", Color(0xFFFF80AB), Color(0xFFFF4081), "Fresas frescas con menta"),
    MANGO_SUNSET("Atardecer Mango", Color(0xFFFFAB40), Color(0xFFFF6E40), "Mango tropical y maracuyá"),
    BLUE_COCONUT("Coco Azul", Color(0xFF80D8FF), Color(0xFF00B0FF), "Refrescante brisa marina")
}

enum class AvatarExpression {
    HAPPY,
    EXCITED,
    SAD,
    SHOPPING,
    WALKING,
    WINK,
    WORKOUT,
    RELAXED,
    SIPPING
}
