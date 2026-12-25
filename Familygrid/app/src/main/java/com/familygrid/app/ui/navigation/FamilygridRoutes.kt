package com.familygrid.app.ui.navigation

import androidx.annotation.DrawableRes
import com.familygrid.app.R

sealed class FamilygridRoute(val route: String) {
    // Authentication routes
    data object Splash : FamilygridRoute("splash")
    data object Login : FamilygridRoute("login")
    data object SignUp : FamilygridRoute("sign_up")
    data object ForgotPassword : FamilygridRoute("forgot_password")

    // Main app drawer/menu destinations
    data object Dashboard : FamilygridRoute("dashboard")
    data object FamilyMembers : FamilygridRoute("family_members")
    data object AddFamilyMember : FamilygridRoute("add_family_member")
    data object MemberProfile : FamilygridRoute("member_profile")
    data object Measurements : FamilygridRoute("measurements")
    data object AddMeasurement : FamilygridRoute("add_measurement")
    data object MeasurementHistory : FamilygridRoute("measurement_history")
    data object Brands : FamilygridRoute("brands")
    data object AddBrand : FamilygridRoute("add_brand")
    data object BrandSizes : FamilygridRoute("brand_sizes")
    data object BrandComparison : FamilygridRoute("brand_comparison")
    data object QuickShopping : FamilygridRoute("quick_shopping")
    data object ShoppingHistory : FamilygridRoute("shopping_history")
    data object SizeNotes : FamilygridRoute("size_notes")
    data object FavoriteBrands : FamilygridRoute("favorite_brands")
    data object Wishlist : FamilygridRoute("wishlist")
    data object Reminders : FamilygridRoute("reminders")
    data object Settings : FamilygridRoute("settings")
}

data class DrawerMenuItem(
    val route: FamilygridRoute,
    val label: String,
    @param:DrawableRes val iconRes: Int
)

val mainDrawerItems = listOf(
    DrawerMenuItem(FamilygridRoute.Dashboard, "Dashboard", R.drawable.ic_home),
    DrawerMenuItem(FamilygridRoute.FamilyMembers, "Family Members", R.drawable.ic_person),
    DrawerMenuItem(FamilygridRoute.Measurements, "Measurements", R.drawable.ic_ruler),
    DrawerMenuItem(FamilygridRoute.Brands, "Brands", R.drawable.ic_tag),
    DrawerMenuItem(FamilygridRoute.BrandComparison, "Size Comparison", R.drawable.ic_ruler),
    DrawerMenuItem(FamilygridRoute.QuickShopping, "Quick Shopping", R.drawable.ic_shopping_bag),
    DrawerMenuItem(FamilygridRoute.ShoppingHistory, "Shopping History", R.drawable.ic_history),
    DrawerMenuItem(FamilygridRoute.SizeNotes, "Size Notes", R.drawable.ic_edit),
    DrawerMenuItem(FamilygridRoute.FavoriteBrands, "Favorite Brands", R.drawable.ic_tag),
    DrawerMenuItem(FamilygridRoute.Wishlist, "Wishlist", R.drawable.ic_heart),
    DrawerMenuItem(FamilygridRoute.Reminders, "Reminders", R.drawable.ic_calendar),
    DrawerMenuItem(FamilygridRoute.Settings, "Settings", R.drawable.ic_settings)
)

val bottomNavItems = listOf(
    DrawerMenuItem(FamilygridRoute.Dashboard, "Home", R.drawable.ic_home),
    DrawerMenuItem(FamilygridRoute.FamilyMembers, "Family", R.drawable.ic_person),
    DrawerMenuItem(FamilygridRoute.Measurements, "Sizes", R.drawable.ic_ruler),
    DrawerMenuItem(FamilygridRoute.Brands, "Brands", R.drawable.ic_tag)
)
