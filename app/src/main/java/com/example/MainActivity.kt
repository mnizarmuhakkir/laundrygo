package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.LaundryDatabase
import com.example.data.LaundryRepository
import com.example.model.NavigationTab
import com.example.ui.components.AppBottomNavigation
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.theme.LaundryGoTheme
import com.example.viewmodel.LaundryViewModel
import com.example.viewmodel.LaundryViewModelFactory

class MainActivity : ComponentActivity() {

  private val viewModel: LaundryViewModel by viewModels {
    val repository = LaundryRepository(
      LaundryDatabase.getInstance(applicationContext),
    )
    LaundryViewModelFactory(repository)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      LaundryGoTheme {
        LaundryGoApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun LaundryGoApp(viewModel: LaundryViewModel) {
  val isLoggedIn by viewModel.isLoggedIn.collectAsState()
  val currentTab by viewModel.currentTab.collectAsState()
  val trackingOrderId by viewModel.trackingOrderId.collectAsState()

  Crossfade(targetState = isLoggedIn, label = "auth_crossfade") { loggedIn ->
    if (!loggedIn) {
      // 5.1 Halaman Login dan Registrasi
      AuthScreen(viewModel = viewModel)
    } else {
      // If user is actively tracking an order (Section 5.4)
      if (trackingOrderId != null) {
        TrackingScreen(
          orderId = trackingOrderId!!,
          viewModel = viewModel,
        )
      } else {
        // Main App Shell with Bottom Navigation (Sections 5.2, 5.3, 5.5, 5.6)
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            AppBottomNavigation(
              currentTab = currentTab,
              onTabSelected = { tab -> viewModel.selectTab(tab) },
            )
          },
        ) { innerPadding ->
          Crossfade(
            targetState = currentTab,
            label = "tab_crossfade",
            modifier = Modifier.padding(innerPadding),
          ) { tab ->
            when (tab) {
              NavigationTab.HOME -> HomeScreen(viewModel = viewModel)
              NavigationTab.ORDER -> OrderScreen(viewModel = viewModel)
              NavigationTab.HISTORY -> HistoryScreen(viewModel = viewModel)
              NavigationTab.PROFILE -> ProfileScreen(viewModel = viewModel)
            }
          }
        }
      }
    }
  }
}
