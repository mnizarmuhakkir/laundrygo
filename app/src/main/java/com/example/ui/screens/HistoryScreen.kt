package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LaundryOrder
import com.example.model.NavigationTab
import com.example.model.OrderStatus
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRupiah
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.viewmodel.LaundryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  val orders by viewModel.orders.collectAsState()
  var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: Semua, 1: Berlangsung, 2: Selesai

  val filteredOrders = when (selectedFilterTab) {
    1 -> orders.filter { it.status != OrderStatus.DELIVERED }
    2 -> orders.filter { it.status == OrderStatus.DELIVERED }
    else -> orders
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Riwayat Pesanan",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.White,
          titleContentColor = Color(0xFF0F172A),
        ),
      )
    },
    modifier = modifier,
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFF8FAFC))
        .padding(innerPadding)
    ) {
      // Filter Tabs (Semua, Sedang Berlangsung, Selesai)
      TabRow(
        selectedTabIndex = selectedFilterTab,
        containerColor = Color.White,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 12.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFF1F5F9))
          .testTag("history_filter_tabs"),
        indicator = {},
        divider = {},
      ) {
        listOf("Semua", "Berlangsung", "Selesai").forEachIndexed { index, title ->
          val isSelected = selectedFilterTab == index
          Tab(
            selected = isSelected,
            onClick = { selectedFilterTab = index },
            modifier = Modifier
              .padding(4.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) LaundryBluePrimary else Color.Transparent)
              .testTag("tab_filter_$index"),
            text = {
              Text(
                text = title,
                color = if (isSelected) Color.White else Color(0xFF64748B),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
              )
            },
          )
        }
      }

      if (filteredOrders.isEmpty()) {
        // Empty State
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(36.dp),
              )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "Belum Ada Pesanan",
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = Color(0xFF1E293B),
            )
            Text(
              text = "Pesanan yang Anda buat akan tercatat rapi di sini.",
              fontSize = 13.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
            )
            Button(
              onClick = { viewModel.selectTab(NavigationTab.ORDER) },
              colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
              shape = RoundedCornerShape(10.dp),
            ) {
              Text("Pesan Laundry Sekarang")
            }
          }
        }
      } else {
        // List of orders (PRD 5.5)
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filteredOrders, key = { it.orderId }) { order ->
            OrderCardItem(
              order = order,
              onDetailClick = { viewModel.trackOrder(order.orderId) },
            )
          }
          item {
            Spacer(modifier = Modifier.height(20.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun OrderCardItem(
  order: LaundryOrder,
  onDetailClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onDetailClick)
      .testTag("history_order_card_${order.orderId}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = order.orderId,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = LaundryBlueDark,
          )
          Text(
            text = order.orderDate,
            fontSize = 12.sp,
            color = Color(0xFF64748B),
          )
        }
        StatusBadge(status = order.status)
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = Color(0xFFF1F5F9))
      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = order.service.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A),
          )
          Text(
            text = "Berat: ${order.weightKg} ${order.service.unit}",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Total Biaya",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
          )
          Text(
            text = formatRupiah(order.totalPrice),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = LaundryBluePrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Tombol Lihat Detail (PRD 5.5)
      OutlinedButton(
        onClick = onDetailClick,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .testTag("btn_detail_${order.orderId}"),
      ) {
        Text(
          text = "Lihat Detail & Tracking",
          color = LaundryBluePrimary,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Default.ArrowForward,
          contentDescription = null,
          tint = LaundryBluePrimary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
