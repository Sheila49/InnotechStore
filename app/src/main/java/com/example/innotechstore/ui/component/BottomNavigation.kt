package com.example.innotechstore.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.innotechstore.R
import com.example.innotechstore.ui.navigation.model.NavigationItem
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.theme.InnotechStoreTheme

@Composable
fun BottomNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isDarkMode: Boolean = false
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem("Home", painterResource(R.drawable.icon_home_outlined), painterResource(R.drawable.icon_home_filled), Screen.Home),
        NavigationItem("Product", painterResource(R.drawable.icon_shopping_bag_outlined), painterResource(R.drawable.icon_shopping_bag_filled), Screen.OurProduct),
        NavigationItem("Coupon", painterResource(R.drawable.icon_coupon_outlined), painterResource(R.drawable.icon_coupon_filled), Screen.Coupon),
        NavigationItem("Favourite", painterResource(R.drawable.icon_favourite_outlined), painterResource(R.drawable.icon_favourite_filled), Screen.Favourite),
        NavigationItem("Profile", painterResource(R.drawable.icon_profile_outlined), painterResource(R.drawable.icon_profile_filled), Screen.Profile),
    )

    val selectedIndex = navigationItems.indexOfFirst { it.screen.route == currentRoute }.coerceAtLeast(0)

    // 🎨 Gunakan warna background dari tema agar sinkron dengan HomeScreen
    val backgroundColor = MaterialTheme.colorScheme.background
    val borderColor = if (isDarkMode) Color.White.copy(alpha = 0.05f) else Color.Gray.copy(alpha = 0.3f)
    val inactiveIconColor = if (isDarkMode) Color.White.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.6f)
    val activeBlue = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(0.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            navigationItems.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val weight = 1f / navigationItems.size

                var isPressed by remember { mutableStateOf(false) }
                val animatedAlpha = remember { Animatable(0f) }

                LaunchedEffect(isPressed) {
                    if (isPressed) {
                        animatedAlpha.animateTo(1f, animationSpec = tween(0))
                        animatedAlpha.animateTo(0f, animationSpec = tween(300))
                        isPressed = false
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(weight)
                        .height(80.dp)
                        .drawBehind {
                            if (animatedAlpha.value > 0) {
                                drawCircle(
                                    color = activeBlue.copy(alpha = animatedAlpha.value * 0.3f),
                                    radius = 30.dp.toPx()
                                )
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                isPressed = true
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    restoreState = true
                                    launchSingleTop = true
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Icon(
                            painter = if (isSelected) item.iconActive else item.icon,
                            contentDescription = item.title,
                            tint = if (isSelected) activeBlue else inactiveIconColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = item.title,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) activeBlue else inactiveIconColor,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun BottomNavigationPreviewLight() {
    InnotechStoreTheme(dynamicColor = false) {
        BottomNavigation(rememberNavController(), isDarkMode = false)
    }
}

@Preview
@Composable
private fun BottomNavigationPreviewDark() {
    InnotechStoreTheme(dynamicColor = false, darkTheme = true) {
        BottomNavigation(rememberNavController(), isDarkMode = true)
    }
}
