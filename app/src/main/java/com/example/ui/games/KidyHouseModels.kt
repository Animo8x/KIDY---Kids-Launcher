package com.example.ui.games

import androidx.compose.ui.graphics.Color
import com.example.i18n.AppLanguage

enum class HouseRoom {
    KITCHEN,
    PLAYROOM,
    BEDROOM,
    BATHROOM
}

enum class MiniGameType {
    WORM,
    STAR_CATCHER,
    BUBBLE_POP,
    MEMORY_MATCH,
    KIDY_JUMP,
    TIC_TAC_TOE
}

data class KidyFoodItem(
    val id: String,
    val emoji: String,
    val nameAr: String,
    val nameEn: String,
    val hungerGain: Float,
    val funBonus: Float = 1f
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) nameAr else nameEn
}

/**
 * 15 diverse kid-friendly foods in KIDY's Fridge.
 * Each bite adds 5..9 points so hunger fills gradually rather than instantaneously.
 */
val KidyFridgeFoods: List<KidyFoodItem> = listOf(
    KidyFoodItem("apple", "🍎", "تفاح أحمر", "Red Apple", 6f),
    KidyFoodItem("banana", "🍌", "موز طازج", "Banana", 6f),
    KidyFoodItem("milk", "🥛", "حليب دافئ", "Warm Milk", 7f),
    KidyFoodItem("sandwich", "🥪", "شطيرة جبن", "Cheese Sandwich", 9f),
    KidyFoodItem("pizza", "🍕", "بيتزا صغيرة", "Mini Pizza", 9f, funBonus = 2f),
    KidyFoodItem("soup", "🥣", "حساء خضار", "Veggie Soup", 8f),
    KidyFoodItem("carrot", "🥕", "جزرة مقرمشة", "Carrot", 6f),
    KidyFoodItem("egg", "🥚", "بيضة مسلوقة", "Boiled Egg", 7f),
    KidyFoodItem("chicken", "🍗", "أرز بالدجاج", "Rice & Chicken", 9f),
    KidyFoodItem("yogurt", "🍓", "زبادي فراولة", "Berry Yogurt", 7f, funBonus = 1.5f),
    KidyFoodItem("juice", "🍊", "عصير برتقال", "Orange Juice", 6f),
    KidyFoodItem("watermelon", "🍉", "بطيخ بارد", "Watermelon", 6f),
    KidyFoodItem("toast", "🍞", "خبز بالعسل", "Honey Toast", 8f),
    KidyFoodItem("cupcake", "🧁", "كب كيك", "Cupcake", 6f, funBonus = 2.5f),
    KidyFoodItem("salad", "🥗", "سلطة فواكه", "Fruit Salad", 8f)
)

/**
 * Soft, harmonious room colors (calm & clean without excessive color clutter).
 */
object KidyHousePalette {
    val KitchenTop = Color(0xFFFFFBF2)
    val KitchenWall = Color(0xFFF6EFE0)
    val KitchenFloor = Color(0xFFE7D8C3)
    val KitchenAccent = Color(0xFFDF8B4A)

    val PlayroomTop = Color(0xFFF4F9FC)
    val PlayroomWall = Color(0xFFE6F1F8)
    val PlayroomFloor = Color(0xFFD6E6F2)
    val PlayroomAccent = Color(0xFF4A90C2)

    val BedroomNightTop = Color(0xFF1F2A44)
    val BedroomNightWall = Color(0xFF283556)
    val BedroomNightFloor = Color(0xFF1C2338)
    val BedroomDayTop = Color(0xFFF4F3FB)
    val BedroomDayWall = Color(0xFFE7E4F5)
    val BedroomDayFloor = Color(0xFFD8D3EC)
    val BedroomAccent = Color(0xFF6B62B8)

    val BathroomTop = Color(0xFFF2FAFB)
    val BathroomWall = Color(0xFFE1F3F6)
    val BathroomFloor = Color(0xFFCCE7ED)
    val BathroomAccent = Color(0xFF2C9AB7)
}
