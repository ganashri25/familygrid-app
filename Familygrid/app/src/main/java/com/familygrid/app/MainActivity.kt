package com.familygrid.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.familygrid.app.data.AuthPreferences
import com.familygrid.app.data.FirebaseAuthManager
import com.familygrid.app.data.local.BrandDao
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.BrandSizeDao
import com.familygrid.app.data.local.BrandSizeEntity
import com.familygrid.app.data.local.FamilyMemberDao
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.FamilygridDatabase
import com.familygrid.app.data.local.FavoriteBrandDao
import com.familygrid.app.data.local.FavoriteBrandEntity
import com.familygrid.app.data.local.MeasurementDao
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.data.local.MeasurementReminderDao
import com.familygrid.app.data.local.MeasurementReminderEntity
import com.familygrid.app.data.local.PurchaseDao
import com.familygrid.app.data.local.PurchaseEntity
import com.familygrid.app.data.local.SizeNoteDao
import com.familygrid.app.data.local.SizeNoteEntity
import com.familygrid.app.data.local.WishlistItemDao
import com.familygrid.app.data.local.WishlistItemEntity
import com.familygrid.app.notifications.ReminderNotificationHelper
import com.familygrid.app.ui.components.FamilygridLogo
import com.familygrid.app.ui.navigation.FamilygridRoute
import com.familygrid.app.ui.navigation.bottomNavItems
import com.familygrid.app.ui.navigation.mainDrawerItems
import com.familygrid.app.ui.screens.AddBrandScreen
import com.familygrid.app.ui.screens.AddFamilyMemberScreen
import com.familygrid.app.ui.screens.AddMeasurementScreen
import com.familygrid.app.ui.screens.BrandSizeComparisonScreen
import com.familygrid.app.ui.screens.BrandSizesScreen
import com.familygrid.app.ui.screens.BrandsScreen
import com.familygrid.app.ui.screens.DashboardScreen
import com.familygrid.app.ui.screens.FamilyMemberProfileScreen
import com.familygrid.app.ui.screens.FamilyMembersScreen
import com.familygrid.app.ui.screens.FavoriteBrandsScreen
import com.familygrid.app.ui.screens.ForgotPasswordScreen
import com.familygrid.app.ui.screens.LoginScreen
import com.familygrid.app.ui.screens.MeasurementHistoryScreen
import com.familygrid.app.ui.screens.MeasurementRemindersScreen
import com.familygrid.app.ui.screens.MeasurementsScreen
import com.familygrid.app.ui.screens.QuickShoppingScreen
import com.familygrid.app.ui.screens.RecentActivityItem
import com.familygrid.app.ui.screens.SettingsScreen
import com.familygrid.app.ui.screens.ShoppingHistoryScreen
import com.familygrid.app.ui.screens.SignUpScreen
import com.familygrid.app.ui.screens.SizeNotesScreen
import com.familygrid.app.ui.screens.SplashScreen
import com.familygrid.app.ui.screens.WishlistScreen
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.FamilygridTheme
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotificationHelper.ensureChannel(applicationContext)

        val authPrefs = AuthPreferences(applicationContext)
        val authManager = FirebaseAuthManager(applicationContext, authPrefs)
        val database = FamilygridDatabase.getInstance(applicationContext)

        setContent {
            var isDarkMode by remember { mutableStateOf(authPrefs.isDarkMode()) }
            var measurementUnit by remember { mutableStateOf(authPrefs.getMeasurementUnit()) }

            FamilygridTheme(darkTheme = isDarkMode) {
                FamilygridApp(
                    authManager = authManager,
                    authPrefs = authPrefs,
                    database = database,
                    isDarkMode = isDarkMode,
                    measurementUnit = measurementUnit,
                    onToggleDarkMode = { enabled ->
                        isDarkMode = enabled
                        authPrefs.setDarkMode(enabled)
                    },
                    onMeasurementUnitChange = { unit ->
                        measurementUnit = unit
                        authPrefs.setMeasurementUnit(unit)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FamilygridApp(
    authManager: FirebaseAuthManager,
    authPrefs: AuthPreferences,
    database: FamilygridDatabase,
    isDarkMode: Boolean,
    measurementUnit: String,
    onToggleDarkMode: (Boolean) -> Unit,
    onMeasurementUnitChange: (String) -> Unit
) {
    val memberDao = database.familyMemberDao()
    val measurementDao = database.measurementDao()
    val brandDao = database.brandDao()
    val brandSizeDao = database.brandSizeDao()
    val purchaseDao = database.purchaseDao()
    val sizeNoteDao = database.sizeNoteDao()
    val favoriteBrandDao = database.favoriteBrandDao()
    val wishlistItemDao = database.wishlistItemDao()
    val reminderDao = database.measurementReminderDao()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var resetEmailPrefill by remember { mutableStateOf("") }
    var editingMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }
    var editingMeasurement by remember { mutableStateOf<MeasurementEntity?>(null) }
    var editingBrand by remember { mutableStateOf<BrandEntity?>(null) }
    var selectedProfileMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }

    val familyMembers by memberDao.observeAll().collectAsState(initial = emptyList())
    val savedMeasurements by measurementDao.observeAll().collectAsState(initial = emptyList())
    val brands by brandDao.observeAll().collectAsState(initial = emptyList())
    val brandSizes by brandSizeDao.observeAll().collectAsState(initial = emptyList())
    val purchases by purchaseDao.observeAll().collectAsState(initial = emptyList())
    val sizeNotes by sizeNoteDao.observeAll().collectAsState(initial = emptyList())
    val favoriteBrands by favoriteBrandDao.observeAll().collectAsState(initial = emptyList())
    val wishlistItems by wishlistItemDao.observeAll().collectAsState(initial = emptyList())
    val reminders by reminderDao.observeAll().collectAsState(initial = emptyList())

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val authRoutes = remember {
        setOf(
            FamilygridRoute.Splash.route,
            FamilygridRoute.Login.route,
            FamilygridRoute.SignUp.route,
            FamilygridRoute.ForgotPassword.route
        )
    }
    val showAppChrome = currentRoute != null && currentRoute !in authRoutes
    val currentTitle = remember(currentRoute, editingMember) {
        when (currentRoute) {
            FamilygridRoute.AddFamilyMember.route ->
                if (editingMember == null) "Add Family Member" else "Edit Member"
            FamilygridRoute.AddMeasurement.route ->
                if (editingMeasurement == null) "Add Measurement" else "Edit Measurement"
            FamilygridRoute.MeasurementHistory.route ->
                "Measurement History"
            FamilygridRoute.AddBrand.route ->
                if (editingBrand == null) "Add Brand" else "Edit Brand"
            FamilygridRoute.BrandSizes.route ->
                "Brand Clothing Sizes"
            FamilygridRoute.BrandComparison.route ->
                "Brand Size Comparison"
            FamilygridRoute.QuickShopping.route ->
                "Quick Shopping"
            FamilygridRoute.MemberProfile.route ->
                selectedProfileMember?.name ?: "Profile"
            else ->
                mainDrawerItems.firstOrNull { it.route.route == currentRoute }?.label ?: "Familygrid"
        }
    }

    fun navigateToSection(route: String) {
        navController.navigate(route) {
            popUpTo(FamilygridRoute.Dashboard.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun performSignOut() {
        authManager.signOut()
        coroutineScope.launch { drawerState.close() }
        navController.navigate(FamilygridRoute.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showAppChrome,
        drawerContent = {
            if (showAppChrome) {
                ModalDrawerSheet(
                    drawerContainerColor = CreamWhite,
                    drawerContentColor = RoyalPlum
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalPlum)
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FamilygridLogo(size = 44.dp)
                            Column {
                                Text(
                                    text = "Familygrid",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CreamWhite
                                )
                                Text(
                                    text = authManager.currentUserEmail()
                                        ?: "Save family clothing sizes by brand.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    mainDrawerItems.forEach { item ->
                        val isSelected = currentRoute == item.route.route
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = item.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navigateToSection(item.route.route)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            shape = RoundedCornerShape(14.dp),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = LavenderTint,
                                unselectedContainerColor = CreamWhite,
                                selectedIconColor = RoyalPlum,
                                unselectedIconColor = PlumMuted,
                                selectedTextColor = RoyalPlum,
                                unselectedTextColor = PlumMuted
                            )
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = SoftLavender.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationDrawerItem(
                        label = { Text("Sign Out", style = MaterialTheme.typography.labelLarge) },
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_logout),
                                contentDescription = "Sign Out",
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        selected = false,
                        onClick = { performSignOut() },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        shape = RoundedCornerShape(14.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = CreamWhite,
                            unselectedIconColor = RoyalPlum,
                            unselectedTextColor = RoyalPlum
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CreamWhite,
            topBar = {
                if (showAppChrome && currentRoute != FamilygridRoute.Dashboard.route) {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoyalPlum
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_menu),
                                    contentDescription = "Open menu",
                                    tint = RoyalPlum
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = CreamWhite,
                            titleContentColor = RoyalPlum
                        )
                    )
                }
            },
            bottomBar = {
                if (showAppChrome &&
                    currentRoute != FamilygridRoute.AddFamilyMember.route &&
                    currentRoute != FamilygridRoute.AddMeasurement.route &&
                    currentRoute != FamilygridRoute.AddBrand.route
                ) {
                    NavigationBar(
                        containerColor = CreamCard,
                        tonalElevation = 2.dp
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { navigateToSection(item.route.route) },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = item.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalPlum,
                                    selectedTextColor = RoyalPlum,
                                    indicatorColor = SoftLavender.copy(alpha = 0.65f),
                                    unselectedIconColor = PlumMuted,
                                    unselectedTextColor = PlumMuted
                                )
                            )
                        }
                        NavigationBarItem(
                            selected = currentRoute in setOf(
                                FamilygridRoute.ShoppingHistory.route,
                                FamilygridRoute.SizeNotes.route,
                                FamilygridRoute.FavoriteBrands.route,
                                FamilygridRoute.Wishlist.route,
                                FamilygridRoute.Reminders.route,
                                FamilygridRoute.Settings.route
                            ),
                            onClick = { coroutineScope.launch { drawerState.open() } },
                            icon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_menu),
                                    contentDescription = "More menu",
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "Menu",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalPlum,
                                selectedTextColor = RoyalPlum,
                                indicatorColor = SoftLavender.copy(alpha = 0.65f),
                                unselectedIconColor = PlumMuted,
                                unselectedTextColor = PlumMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            FamilygridNavHost(
                navController = navController,
                authManager = authManager,
                database = database,
                memberDao = memberDao,
                measurementDao = measurementDao,
                brandDao = brandDao,
                brandSizeDao = brandSizeDao,
                purchaseDao = purchaseDao,
                sizeNoteDao = sizeNoteDao,
                favoriteBrandDao = favoriteBrandDao,
                wishlistItemDao = wishlistItemDao,
                reminderDao = reminderDao,
                familyMembers = familyMembers,
                savedMeasurements = savedMeasurements,
                brands = brands,
                brandSizes = brandSizes,
                purchases = purchases,
                sizeNotes = sizeNotes,
                favoriteBrands = favoriteBrands,
                wishlistItems = wishlistItems,
                reminders = reminders,
                editingMember = editingMember,
                onSetEditingMember = { editingMember = it },
                editingMeasurement = editingMeasurement,
                onSetEditingMeasurement = { editingMeasurement = it },
                editingBrand = editingBrand,
                onSetEditingBrand = { editingBrand = it },
                selectedProfileMember = selectedProfileMember,
                onSetSelectedProfileMember = { selectedProfileMember = it },
                resetEmailPrefill = resetEmailPrefill,
                onUpdateResetEmail = { resetEmailPrefill = it },
                onNavigateToSection = ::navigateToSection,
                isDarkMode = isDarkMode,
                measurementUnit = measurementUnit,
                onToggleDarkMode = onToggleDarkMode,
                onMeasurementUnitChange = onMeasurementUnitChange,
                onSignOut = ::performSignOut,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun FamilygridNavHost(
    navController: NavHostController,
    authManager: FirebaseAuthManager,
    database: FamilygridDatabase,
    memberDao: FamilyMemberDao,
    measurementDao: MeasurementDao,
    brandDao: BrandDao,
    brandSizeDao: BrandSizeDao,
    purchaseDao: PurchaseDao,
    sizeNoteDao: SizeNoteDao,
    favoriteBrandDao: FavoriteBrandDao,
    wishlistItemDao: WishlistItemDao,
    reminderDao: MeasurementReminderDao,
    familyMembers: List<FamilyMemberEntity>,
    savedMeasurements: List<MeasurementEntity>,
    brands: List<BrandEntity>,
    brandSizes: List<BrandSizeEntity>,
    purchases: List<PurchaseEntity>,
    sizeNotes: List<SizeNoteEntity>,
    favoriteBrands: List<FavoriteBrandEntity>,
    wishlistItems: List<WishlistItemEntity>,
    reminders: List<MeasurementReminderEntity>,
    editingMember: FamilyMemberEntity?,
    onSetEditingMember: (FamilyMemberEntity?) -> Unit,
    editingMeasurement: MeasurementEntity?,
    onSetEditingMeasurement: (MeasurementEntity?) -> Unit,
    editingBrand: BrandEntity?,
    onSetEditingBrand: (BrandEntity?) -> Unit,
    selectedProfileMember: FamilyMemberEntity?,
    onSetSelectedProfileMember: (FamilyMemberEntity?) -> Unit,
    resetEmailPrefill: String,
    onUpdateResetEmail: (String) -> Unit,
    onNavigateToSection: (String) -> Unit,
    isDarkMode: Boolean,
    measurementUnit: String,
    onToggleDarkMode: (Boolean) -> Unit,
    onMeasurementUnitChange: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = FamilygridRoute.Splash.route,
        modifier = modifier
    ) {
        composable(FamilygridRoute.Splash.route) {
            SplashScreen(
                isAuthenticated = authManager.isSignedIn(),
                onNavigateToLogin = {
                    navController.navigate(FamilygridRoute.Login.route) {
                        popUpTo(FamilygridRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(FamilygridRoute.Dashboard.route) {
                        popUpTo(FamilygridRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(FamilygridRoute.Login.route) {
            LoginScreen(
                onSignInRequest = { email, password, onSuccess, onError ->
                    authManager.signIn(email, password, onSuccess, onError)
                },
                onForgotPasswordRequest = { email, onSuccess, onError ->
                    authManager.sendPasswordReset(email, onSuccess, onError)
                },
                onSignInSuccess = {
                    navController.navigate(FamilygridRoute.Dashboard.route) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(FamilygridRoute.SignUp.route)
                },
                onNavigateToForgotPassword = { typedEmail ->
                    onUpdateResetEmail(typedEmail)
                    navController.navigate(FamilygridRoute.ForgotPassword.route)
                }
            )
        }

        composable(FamilygridRoute.SignUp.route) {
            SignUpScreen(
                onSignUpRequest = { fullName, email, password, onSuccess, onError ->
                    authManager.signUp(fullName, email, password, onSuccess, onError)
                },
                onSignUpSuccess = {
                    navController.navigate(FamilygridRoute.Dashboard.route) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(FamilygridRoute.ForgotPassword.route) {
            ForgotPasswordScreen(
                initialEmail = resetEmailPrefill,
                onSendResetRequest = { email, onSuccess, onError ->
                    authManager.sendPasswordReset(email, onSuccess, onError)
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(FamilygridRoute.Dashboard.route) {
            val recentActivities = remember(savedMeasurements, purchases, familyMembers) {
                buildList {
                    purchases.take(3).forEach { p ->
                        add(
                            RecentActivityItem(
                                title = "${p.memberName} · Purchased ${p.itemName}",
                                detail = "${p.category} · Size ${p.size}",
                                brandTag = p.brandName,
                                timeAgo = p.date,
                                tagColor = SoftLavender,
                                destination = "Purchases"
                            )
                        )
                    }
                    savedMeasurements.take(3).forEach { m ->
                        add(
                            RecentActivityItem(
                                title = "${m.memberName.ifBlank { "Member" }} · ${m.measurementType}",
                                detail = "${m.value} ${m.unit}",
                                brandTag = "Measured",
                                timeAgo = m.date,
                                tagColor = com.familygrid.app.ui.theme.SageGreen,
                                destination = "Measurements"
                            )
                        )
                    }
                    if (isEmpty()) {
                        familyMembers.take(3).forEach { fm ->
                            add(
                                RecentActivityItem(
                                    title = "${fm.name} · Profile added",
                                    detail = fm.relationship,
                                    brandTag = "Member",
                                    timeAgo = fm.age?.let { "Age $it" } ?: "",
                                    tagColor = com.familygrid.app.ui.theme.CoralPeach,
                                    destination = "Family Members"
                                )
                            )
                        }
                    }
                }
            }
            DashboardScreen(
                userEmail = authManager.currentUserEmail(),
                familyMembersCount = familyMembers.size,
                measurementsCount = savedMeasurements.size,
                brandsCount = brands.size,
                purchasesCount = purchases.size,
                recentActivities = recentActivities,
                onSignOut = onSignOut,
                onCardClick = { cardTitle ->
                    when (cardTitle) {
                        "Family Members" -> onNavigateToSection(FamilygridRoute.FamilyMembers.route)
                        "Measurements" -> onNavigateToSection(FamilygridRoute.Measurements.route)
                        "Brands" -> onNavigateToSection(FamilygridRoute.Brands.route)
                        "Purchases" -> onNavigateToSection(FamilygridRoute.ShoppingHistory.route)
                    }
                },
                onAddMemberClick = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                },
                onAddMeasurementClick = {
                    onSetEditingMeasurement(null)
                    navController.navigate(FamilygridRoute.AddMeasurement.route)
                },
                onAddBrandClick = {
                    onSetEditingBrand(null)
                    navController.navigate(FamilygridRoute.AddBrand.route)
                },
                onAddPurchaseClick = { onNavigateToSection(FamilygridRoute.ShoppingHistory.route) },
                onProfileClick = { onNavigateToSection(FamilygridRoute.Settings.route) },
                onSeeAllActivitiesClick = { onNavigateToSection(FamilygridRoute.ShoppingHistory.route) }
            )
        }

        composable(FamilygridRoute.FamilyMembers.route) {
            FamilyMembersScreen(
                members = familyMembers,
                onAddMember = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                },
                onViewProfile = { member ->
                    onSetSelectedProfileMember(member)
                    navController.navigate(FamilygridRoute.MemberProfile.route)
                },
                onEditMember = { member ->
                    onSetEditingMember(member)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                },
                onDeleteMember = { member ->
                    coroutineScope.launch(Dispatchers.IO) {
                        database.deleteMemberSafely(member)
                    }
                    if (selectedProfileMember?.id == member.id) {
                        onSetSelectedProfileMember(null)
                    }
                },
                onOpenMeasurements = { onNavigateToSection(FamilygridRoute.Measurements.route) }
            )
        }

        composable(FamilygridRoute.MemberProfile.route) {
            val latestMember = familyMembers.firstOrNull { it.id == selectedProfileMember?.id }
                ?: selectedProfileMember
            if (latestMember != null) {
                val memberMeasurements = savedMeasurements.filter { it.memberId == latestMember.id }
                val memberPurchases = purchases.filter {
                    it.memberName.equals(latestMember.name, ignoreCase = true)
                }
                FamilyMemberProfileScreen(
                    member = latestMember,
                    measurements = memberMeasurements,
                    purchases = memberPurchases,
                    onEditProfile = { member ->
                        onSetEditingMember(member)
                        navController.navigate(FamilygridRoute.AddFamilyMember.route)
                    },
                    onDeleteMember = { member ->
                        coroutineScope.launch(Dispatchers.IO) {
                            database.deleteMemberSafely(member)
                        }
                        onSetSelectedProfileMember(null)
                        navController.popBackStack()
                    },
                    onOpenMeasurements = { onNavigateToSection(FamilygridRoute.Measurements.route) }
                )
            }
        }

        composable(FamilygridRoute.AddFamilyMember.route) {
            AddFamilyMemberScreen(
                existingMember = editingMember,
                onSave = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            memberDao.insert(entity)
                        } else {
                            memberDao.update(entity)
                        }
                    }
                    onSetEditingMember(null)
                    navController.popBackStack()
                },
                onCancel = {
                    onSetEditingMember(null)
                    navController.popBackStack()
                }
            )
        }

        composable(FamilygridRoute.Measurements.route) {
            MeasurementsScreen(
                familyMembers = familyMembers,
                savedMeasurements = savedMeasurements,
                onAddMeasurementClick = {
                    onSetEditingMeasurement(null)
                    navController.navigate(FamilygridRoute.AddMeasurement.route)
                },
                onOpenHistoryClick = {
                    navController.navigate(FamilygridRoute.MeasurementHistory.route)
                },
                onEditMeasurementClick = { record ->
                    onSetEditingMeasurement(record)
                    navController.navigate(FamilygridRoute.AddMeasurement.route)
                },
                onDeleteMeasurementClick = { record ->
                    coroutineScope.launch(Dispatchers.IO) {
                        measurementDao.delete(record)
                    }
                }
            )
        }

        composable(FamilygridRoute.MeasurementHistory.route) {
            MeasurementHistoryScreen(
                measurements = savedMeasurements,
                onEditMeasurement = { record ->
                    onSetEditingMeasurement(record)
                    navController.navigate(FamilygridRoute.AddMeasurement.route)
                },
                onDeleteMeasurement = { record ->
                    coroutineScope.launch(Dispatchers.IO) {
                        measurementDao.delete(record)
                    }
                },
                onAddMeasurement = {
                    onSetEditingMeasurement(null)
                    navController.navigate(FamilygridRoute.AddMeasurement.route)
                }
            )
        }

        composable(FamilygridRoute.AddMeasurement.route) {
            AddMeasurementScreen(
                familyMembers = familyMembers,
                existingMeasurement = editingMeasurement,
                onSave = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            measurementDao.insert(entity)
                        } else {
                            measurementDao.update(entity)
                        }
                    }
                    onSetEditingMeasurement(null)
                    navController.popBackStack()
                },
                onCancel = {
                    onSetEditingMeasurement(null)
                    navController.popBackStack()
                },
                onAddFamilyMemberFirst = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                }
            )
        }

        composable(FamilygridRoute.Brands.route) {
            BrandsScreen(
                brands = brands,
                onAddBrandClick = {
                    onSetEditingBrand(null)
                    navController.navigate(FamilygridRoute.AddBrand.route)
                },
                onOpenBrandSizesClick = {
                    navController.navigate(FamilygridRoute.BrandSizes.route)
                },
                onEditBrandClick = { brand ->
                    onSetEditingBrand(brand)
                    navController.navigate(FamilygridRoute.AddBrand.route)
                },
                onDeleteBrand = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        database.deleteBrandSafely(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.BrandSizes.route) {
            BrandSizesScreen(
                familyMembers = familyMembers,
                brands = brands,
                brandSizes = brandSizes,
                onSaveBrandSize = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            brandSizeDao.insert(entity)
                        } else {
                            brandSizeDao.update(entity)
                        }
                    }
                },
                onDeleteBrandSize = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        brandSizeDao.delete(entity)
                    }
                },
                onAddMemberFirst = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                },
                onAddBrandFirst = {
                    onSetEditingBrand(null)
                    navController.navigate(FamilygridRoute.AddBrand.route)
                }
            )
        }

        composable(FamilygridRoute.BrandComparison.route) {
            BrandSizeComparisonScreen(
                familyMembers = familyMembers,
                brands = brands,
                brandSizes = brandSizes,
                onOpenBrandSizes = {
                    navController.navigate(FamilygridRoute.BrandSizes.route)
                },
                onAddMemberFirst = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                }
            )
        }

        composable(FamilygridRoute.AddBrand.route) {
            AddBrandScreen(
                existingBrands = brands,
                editingBrand = editingBrand,
                onSave = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        val duplicate = brandDao.findByNameIgnoreCase(entity.name)
                        if (duplicate == null || duplicate.id == entity.id) {
                            if (entity.id == 0) {
                                brandDao.insert(entity)
                            } else {
                                brandDao.update(entity)
                            }
                        }
                    }
                    onSetEditingBrand(null)
                    navController.popBackStack()
                },
                onCancel = {
                    onSetEditingBrand(null)
                    navController.popBackStack()
                }
            )
        }

        composable(FamilygridRoute.QuickShopping.route) {
            QuickShoppingScreen(
                familyMembers = familyMembers,
                brands = brands,
                brandSizes = brandSizes,
                measurements = savedMeasurements,
                purchases = purchases,
                sizeNotes = sizeNotes,
                onOpenBrandSizes = { navController.navigate(FamilygridRoute.BrandSizes.route) },
                onOpenMeasurements = { navController.navigate(FamilygridRoute.Measurements.route) },
                onAddMemberFirst = {
                    onSetEditingMember(null)
                    navController.navigate(FamilygridRoute.AddFamilyMember.route)
                },
                onAddBrandFirst = {
                    onSetEditingBrand(null)
                    navController.navigate(FamilygridRoute.AddBrand.route)
                }
            )
        }

        composable(FamilygridRoute.ShoppingHistory.route) {
            ShoppingHistoryScreen(
                purchases = purchases,
                familyMembers = familyMembers,
                brands = brands,
                onSavePurchase = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            purchaseDao.insert(entity)
                        } else {
                            purchaseDao.update(entity)
                        }
                    }
                },
                onDeletePurchase = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        purchaseDao.delete(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.SizeNotes.route) {
            SizeNotesScreen(
                notes = sizeNotes,
                familyMembers = familyMembers,
                brands = brands,
                onSaveNote = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            sizeNoteDao.insert(entity)
                        } else {
                            sizeNoteDao.update(entity)
                        }
                    }
                },
                onDeleteNote = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        sizeNoteDao.delete(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.FavoriteBrands.route) {
            FavoriteBrandsScreen(
                favoriteBrands = favoriteBrands,
                trackedBrands = brands,
                onSaveFavoriteBrand = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            favoriteBrandDao.insert(entity)
                        } else {
                            favoriteBrandDao.update(entity)
                        }
                    }
                },
                onDeleteFavoriteBrand = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        favoriteBrandDao.delete(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.Wishlist.route) {
            WishlistScreen(
                wishlistItems = wishlistItems,
                familyMembers = familyMembers,
                brands = brands,
                onSaveWishlistItem = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        if (entity.id == 0) {
                            wishlistItemDao.insert(entity)
                        } else {
                            wishlistItemDao.update(entity)
                        }
                    }
                },
                onDeleteWishlistItem = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        wishlistItemDao.delete(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.Reminders.route) {
            val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
            MeasurementRemindersScreen(
                reminders = reminders,
                familyMembers = familyMembers,
                onSaveReminder = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        val savedId = if (entity.id == 0) {
                            reminderDao.insert(entity).toInt()
                        } else {
                            reminderDao.update(entity)
                            entity.id
                        }
                        val scheduled = entity.copy(id = savedId)
                        ReminderNotificationHelper.scheduleReminder(appContext, scheduled)
                    }
                },
                onToggleComplete = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        val updated = entity.copy(isCompleted = !entity.isCompleted)
                        reminderDao.update(updated)
                        if (updated.isCompleted) {
                            ReminderNotificationHelper.cancelReminder(appContext, updated.id)
                        } else {
                            ReminderNotificationHelper.scheduleReminder(appContext, updated)
                        }
                    }
                },
                onDeleteReminder = { entity ->
                    coroutineScope.launch(Dispatchers.IO) {
                        ReminderNotificationHelper.cancelReminder(appContext, entity.id)
                        reminderDao.delete(entity)
                    }
                }
            )
        }

        composable(FamilygridRoute.Settings.route) {
            var currentDisplayName by remember { mutableStateOf(authManager.currentDisplayName()) }
            SettingsScreen(
                displayName = currentDisplayName,
                userEmail = authManager.currentUserEmail(),
                isDarkMode = isDarkMode,
                measurementUnit = measurementUnit,
                onToggleDarkMode = onToggleDarkMode,
                onMeasurementUnitChange = onMeasurementUnitChange,
                onUpdateDisplayName = { newName, onSuccess, onError ->
                    authManager.updateDisplayName(
                        newName = newName,
                        onSuccess = {
                            currentDisplayName = newName.trim()
                            onSuccess()
                        },
                        onError = onError
                    )
                },
                onChangePassword = { currentPassword, newPassword, onSuccess, onError ->
                    authManager.changePassword(
                        currentPassword = currentPassword,
                        newPassword = newPassword,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                },
                onDeleteAccount = { currentPassword, onSuccess, onError ->
                    authManager.deleteAccountWithReauth(
                        currentPassword = currentPassword,
                        onAccountDeleted = {
                            coroutineScope.launch(Dispatchers.IO) {
                                database.clearAllUserData()
                            }
                            onSuccess()
                            navController.navigate(FamilygridRoute.Login.route) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onError = onError
                    )
                },
                onSignOut = onSignOut
            )
        }
    }
}
