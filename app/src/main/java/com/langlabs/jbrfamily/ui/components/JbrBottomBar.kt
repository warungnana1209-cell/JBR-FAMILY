package com.langlabs.jbrfamily.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.langlabs.jbrfamily.ui.navigation.Routes
import com.langlabs.jbrfamily.ui.theme.JbrBorder
import com.langlabs.jbrfamily.ui.theme.JbrCard
import com.langlabs.jbrfamily.ui.theme.JbrPrimaryBlue
import com.langlabs.jbrfamily.ui.theme.JbrTextSecondary
import com.langlabs.jbrfamily.ui.theme.JbrTextPrimary

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val jbrBottomNavItems = listOf(
    BottomNavItem(Routes.CHAT, "Chat", Icons.Rounded.ChatBubble),
    BottomNavItem(Routes.MEMBERS, "Members", Icons.Rounded.Group),
    BottomNavItem(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
)

@Composable
fun JbrBottomBar(
    currentRoute: String?,
    unreadCount: Int,
    onSelectRoute: (String) -> Unit
) {
    NavigationBar(
        containerColor = JbrCard,
        tonalElevation = androidx.compose.ui.unit.Dp.Hairline
    ) {
        jbrBottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            val labelText = if (item.route == Routes.CHAT && unreadCount > 0) {
                "Chat ($unreadCount)"
            } else {
                item.label
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectRoute(item.route) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = { Text(text = labelText) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = JbrPrimaryBlue,
                    selectedTextColor = JbrTextPrimary,
                    indicatorColor = JbrBorder.copy(alpha = 0.55f),
                    unselectedIconColor = JbrTextSecondary,
                    unselectedTextColor = JbrTextSecondary
                )
            )
        }
    }
}
