package com.saku.app.data

/** A domain-level error whose message can be shown directly to the user. */
class SakuException(message: String) : Exception(message)

data class CategorySeed(
    val name: String,
    val type: TransactionType,
    val iconKey: String,
    val colorHex: String
)

const val DEFAULT_WALLET_COLOR = "#A64738"

val defaultExpenseCategories = listOf(
    CategorySeed("Makan & Minum", TransactionType.EXPENSE, "restaurant", "#D96C5A"),
    CategorySeed("Transportasi", TransactionType.EXPENSE, "directions_car", "#5B7FA6"),
    CategorySeed("Belanja", TransactionType.EXPENSE, "shopping_bag", "#D9A441"),
    CategorySeed("Tagihan", TransactionType.EXPENSE, "receipt_long", "#8E6FB0"),
    CategorySeed("Hiburan", TransactionType.EXPENSE, "movie", "#C96A8E"),
    CategorySeed("Kesehatan", TransactionType.EXPENSE, "medical_services", "#4F9A8A"),
    CategorySeed("Pendidikan", TransactionType.EXPENSE, "school", "#6E7FB8"),
    CategorySeed("Rumah", TransactionType.EXPENSE, "home", "#A97845"),
    CategorySeed("Lainnya", TransactionType.EXPENSE, "more_horiz", "#8A7A74")
)

val defaultIncomeCategories = listOf(
    CategorySeed("Gaji", TransactionType.INCOME, "work", "#3E8E6E"),
    CategorySeed("Bonus", TransactionType.INCOME, "redeem", "#D9A441"),
    CategorySeed("Investasi", TransactionType.INCOME, "trending_up", "#5B7FA6"),
    CategorySeed("Bisnis", TransactionType.INCOME, "storefront", "#8E6FB0"),
    CategorySeed("Hadiah", TransactionType.INCOME, "card_giftcard", "#C96A8E"),
    CategorySeed("Lainnya", TransactionType.INCOME, "more_horiz", "#8A7A74")
)

/** Colors offered in wallet, category, and budget editors. */
val pickerColors = listOf(
    "#A64738", "#D96C5A", "#E08A6E", "#D9A441", "#B8862E", "#7C8F4E",
    "#3E8E6E", "#4F9A8A", "#4F7F8C", "#5B7FA6", "#6E7FB8", "#8E6FB0",
    "#C96A8E", "#A97845", "#8A7A74", "#5C5A57"
)

/** Icon keys supported by the category icon picker. */
val pickerIcons = listOf(
    "restaurant", "local_cafe", "fastfood", "shopping_bag", "shopping_cart",
    "local_grocery_store", "directions_car", "directions_bus", "flight", "local_gas_station",
    "home", "receipt_long", "wifi", "water_drop", "movie", "sports_esports", "music_note",
    "celebration", "fitness_center", "medical_services", "medication", "school", "menu_book",
    "work", "trending_up", "storefront", "savings", "payments", "redeem", "card_giftcard",
    "pets", "child_care", "build", "palette", "camera_alt", "phone_android", "checkroom",
    "cleaning_services", "local_laundry_service", "self_improvement", "more_horiz"
)
