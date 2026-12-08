package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.NavigationTab
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBluePrimary

@Composable
fun AppBottomNavigation(
  currentTab: NavigationTab,
  onTabSelected: (NavigationTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    modifier = modifier.testTag("app_bottom_navigation"),
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
  ) {
    NavigationTab.values().forEach { tab ->
      val selected = currentTab == tab
      val (selectedIcon, unselectedIcon) = getTabIcons(tab)

      NavigationBarItem(
        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
        selected = selected,
        onClick = { onTabSelected(tab) },
        icon = {
          Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = tab.label,
          )
        },
        label = { Text(tab.label) },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = LaundryBluePrimary,
          selectedTextColor = LaundryBluePrimary,
          indicatorColor = LaundryBlueContainer,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
      )
    }
  }
}

private fun getTabIcons(tab: NavigationTab): Pair<ImageVector, ImageVector> {
  return when (tab) {
    NavigationTab.HOME -> Icons.Filled.Home to Icons.Outlined.Home
    NavigationTab.ORDER -> Icons.Filled.LocalLaundryService to Icons.Outlined.LocalLaundryService
    NavigationTab.HISTORY -> Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong
    NavigationTab.PROFILE -> Icons.Filled.Person to Icons.Outlined.Person
  }
}
