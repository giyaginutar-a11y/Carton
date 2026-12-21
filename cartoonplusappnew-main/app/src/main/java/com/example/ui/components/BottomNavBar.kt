package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.viewmodel.ScreenTab

private val NavCapsuleBg = Color(0xFF1E2028).copy(alpha = 0.88f)
private val NavCapsuleBorder = Color(0xFFFFFFFF).copy(alpha = 0.09f)
private val NavYellowAccent = Color(0xFFFACC15)

private data class BottomNavItem(
    val tab: ScreenTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun CartoonBottomNavBar(
    currentTab: ScreenTab,
    onTabSelected: (ScreenTab) -> Unit,
    strings: Any,
    modifier: Modifier = Modifier
) {
    val homeLabel = readLabel(strings, "home", "Home")
    val categoriesLabel = readLabel(strings, "categories", "Categories")
    val searchLabel = readLabel(strings, "search", "Search")
    val favoritesLabel = readLabel(strings, "favorites", "Favorites")
    val settingsLabel = readLabel(strings, "settings", "Settings")

    val items = listOf(
        BottomNavItem(ScreenTab.HOME, homeLabel, Icons.Filled.Home, Icons.Outlined.Home, "nav_item_home"),
        BottomNavItem(ScreenTab.CATEGORIES, categoriesLabel, Icons.Filled.Movie, Icons.Outlined.Movie, "nav_item_categories"),
        BottomNavItem(ScreenTab.SEARCH, searchLabel, Icons.Filled.Search, Icons.Outlined.Search, "nav_item_search"),
        BottomNavItem(ScreenTab.FAVORITES, favoritesLabel, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_item_favorites"),
        BottomNavItem(ScreenTab.SETTINGS, settingsLabel, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_item_settings")
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("bottom_nav_bar"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(NavCapsuleBg)
                .border(1.dp, NavCapsuleBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentTab == item.tab
                val tintColor = if (selected) NavYellowAccent else CartoonTextSecondary

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (selected) NavYellowAccent.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onTabSelected(item.tab) }
                        )
                        .testTag(item.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tintColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = item.label,
                            color = tintColor,
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun readLabel(strings: Any, propertyName: String, fallback: String): String {
    return runCatching {
        val getterName = "get" + propertyName.replaceFirstChar { it.uppercase() }
        strings.javaClass.getMethod(getterName).invoke(strings) as? String
    }.getOrNull() ?: fallback
}
