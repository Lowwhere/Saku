package com.saku.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.saku.app.data.WalletType

/** Maps icon keys stored in the database to Material rounded icons. */
fun categoryIconFor(key: String): ImageVector = when (key) {
    "restaurant" -> Icons.Rounded.Restaurant
    "local_cafe" -> Icons.Rounded.LocalCafe
    "fastfood" -> Icons.Rounded.Fastfood
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "shopping_cart" -> Icons.Rounded.ShoppingCart
    "local_grocery_store" -> Icons.Rounded.LocalGroceryStore
    "directions_car" -> Icons.Rounded.DirectionsCar
    "directions_bus" -> Icons.Rounded.DirectionsBus
    "flight" -> Icons.Rounded.Flight
    "local_gas_station" -> Icons.Rounded.LocalGasStation
    "home" -> Icons.Rounded.Home
    "receipt_long" -> Icons.Rounded.ReceiptLong
    "wifi" -> Icons.Rounded.Wifi
    "water_drop" -> Icons.Rounded.WaterDrop
    "movie" -> Icons.Rounded.Movie
    "sports_esports" -> Icons.Rounded.SportsEsports
    "music_note" -> Icons.Rounded.MusicNote
    "celebration" -> Icons.Rounded.Celebration
    "fitness_center" -> Icons.Rounded.FitnessCenter
    "medical_services" -> Icons.Rounded.MedicalServices
    "medication" -> Icons.Rounded.Medication
    "school" -> Icons.Rounded.School
    "menu_book" -> Icons.Rounded.MenuBook
    "work" -> Icons.Rounded.Work
    "trending_up" -> Icons.Rounded.TrendingUp
    "storefront" -> Icons.Rounded.Storefront
    "savings" -> Icons.Rounded.Savings
    "payments" -> Icons.Rounded.Payments
    "redeem" -> Icons.Rounded.Redeem
    "card_giftcard" -> Icons.Rounded.CardGiftcard
    "pets" -> Icons.Rounded.Pets
    "child_care" -> Icons.Rounded.ChildCare
    "build" -> Icons.Rounded.Build
    "palette" -> Icons.Rounded.Palette
    "camera_alt" -> Icons.Rounded.CameraAlt
    "phone_android" -> Icons.Rounded.PhoneAndroid
    "checkroom" -> Icons.Rounded.Checkroom
    "cleaning_services" -> Icons.Rounded.CleaningServices
    "local_laundry_service" -> Icons.Rounded.LocalLaundryService
    "self_improvement" -> Icons.Rounded.SelfImprovement
    "more_horiz" -> Icons.Rounded.MoreHoriz
    else -> Icons.Rounded.MoreHoriz
}

fun walletIconFor(type: WalletType): ImageVector = when (type) {
    WalletType.CASH -> Icons.Rounded.Payments
    WalletType.BANK -> Icons.Rounded.AccountBalance
    WalletType.EWALLET -> Icons.Rounded.PhoneAndroid
    WalletType.OTHER -> Icons.Rounded.AccountBalanceWallet
}
