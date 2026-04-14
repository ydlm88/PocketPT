package com.example.pocketpt.ui

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberBasicTooltipState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.NavigationBarItemDefaults.colors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pocketpt.ui.nav.PT
import com.example.pocketpt.ui.nav.Workouts
import com.example.pocketpt.R
import com.example.pocketpt.ui.ExerciseCard
import com.example.pocketpt.data.Exercise
import com.example.pocketpt.data.Routine
import com.example.pocketpt.ui.nav.WorkoutNavGraph

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(){
    val nav = rememberNavController()
    val snackBarHostState = remember { SnackbarHostState() }
    Scaffold(
        topBar = { TopBar() },
        bottomBar = { navBar(nav = nav) },
        snackbarHost = {SnackbarHost(snackBarHostState)}
    ){ pv: PaddingValues ->
        WorkoutNavGraph(
            nav,
            snackbarHostState = snackBarHostState,
            modifier = Modifier.padding(
                top = pv.calculateTopPadding() + 10.dp,
                bottom = pv.calculateBottomPadding(),
                start = pv.calculateStartPadding(LayoutDirection.Ltr),
                end = pv.calculateEndPadding(LayoutDirection.Ltr)
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TopBar() {
    val primary = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            primary,
            primary.copy(alpha = 0.7f),
            //primary.copy(alpha = 0.5f),
            primary.copy(alpha = 0.3f),
            //primary.copy(alpha = 0.2f),
            background // fades into screen background
        )
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(brush = gradientBrush),
        color = Color.Transparent, // must be transparent for gradient
    ) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth().height(120.dp),
            title = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) { Text("PocketPT",
                    style = MaterialTheme.typography.headlineMedium
                        .copy(fontWeight = FontWeight.Bold)) }
            },
            actions = {
                Box(
                    modifier = Modifier.fillMaxHeight()
                        .padding(end = 16.dp),
                    contentAlignment = Alignment.Center  // THIS aligns it with the title
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.profile_icon),
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                actionIconContentColor = MaterialTheme.colorScheme.onSecondary
            )
        )
    }
}

@Composable
fun navBar(
    nav: NavHostController
) {
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val colors = MaterialTheme.colorScheme

    val gradient = Brush.verticalGradient(
        listOf(
            colors.background,
            colors.primary.copy(alpha = 0.5f),
            colors.primary.copy(alpha = 0.9f),
            colors.primary
        )
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .fillMaxSize()
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                contentColor = colors.onPrimary
            ) {
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any {
                        it.route == PT::class.java.canonicalName
                    } == true,
                    onClick = { nav.navigate(PT) { launchSingleTop = true } },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.neurology_24px),
                            contentDescription = "PT Icon",
                            tint = colors.onPrimary
                        )
                    },
                    label = { Text("PT", color = colors.onPrimary) },
                    colors = colors(
                        selectedIconColor = colors.onPrimary,
                        selectedTextColor = colors.onPrimary,
                        indicatorColor = colors.secondary,
                        unselectedIconColor = colors.onPrimary.copy(alpha = 0.6f),
                        unselectedTextColor = colors.onPrimary.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any {
                        it.route == Workouts::class.java.canonicalName
                    } == true,
                    onClick = { nav.navigate(Workouts) { launchSingleTop = true } },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.exercise_24px),
                            contentDescription = "Workouts Icon",
                            tint = colors.onPrimary
                        )
                    },
                    label = { Text("Workouts", color = colors.onPrimary) },
                    colors = colors(
                        selectedIconColor = colors.onPrimary,
                        selectedTextColor = colors.onPrimary,
                        indicatorColor = colors.secondary,
                        unselectedIconColor = colors.onPrimary.copy(alpha = 0.6f),
                        unselectedTextColor = colors.onPrimary.copy(alpha = 0.6f)
                    )
                )
            }
        }
    }
}
