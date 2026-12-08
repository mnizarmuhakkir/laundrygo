package com.example.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import java.io.File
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.ui.components.TrackingTimeline
import com.example.ui.components.formatRupiah
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.viewmodel.LaundryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
  orderId: String,
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  val orders by viewModel.orders.collectAsState()
  val order = orders.find { it.orderId == orderId } ?: orders.firstOrNull()

  // Hardware back returns to previous view
  BackHandler {
    viewModel.closeTracking()
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Tracking Pesanan",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.closeTracking() },
            modifier = Modifier.testTag("btn_tracking_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Kembali",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.White,
          titleContentColor = Color(0xFF0F172A),
        ),
      )
    },
    bottomBar = {
      // Tombol Kembali ke Home (PRD 5.4)
      Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Simulation button to advance stage
          if (order != null && order.status != OrderStatus.DELIVERED) {
            OutlinedButton(
              onClick = { viewModel.advanceStatus(order.orderId) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("btn_simulate_next_status"),
            ) {
              Icon(
                imageVector = Icons.Default.FastForward,
                contentDescription = null,
                tint = LaundryBluePrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Simulasi: Lanjut ke Tahap Berikutnya",
                color = LaundryBluePrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
            }
          }

          Button(
            onClick = {
              viewModel.closeTracking()
              viewModel.selectTab(NavigationTab.HOME)
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("btn_back_to_home"),
          ) {
            Icon(
              imageVector = Icons.Default.Home,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Kembali ke Home",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
          }
        }
      }
    },
    modifier = modifier,
  ) { innerPadding ->
    if (order == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("Pesanan tidak ditemukan.")
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFFF8FAFC))
          .padding(innerPadding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      ) {
        // 1. Order Header Card (PRD 5.4)
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("tracking_order_info_card"),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "ID Pesanan: ${order.orderId}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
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

              Spacer(modifier = Modifier.height(14.dp))
              HorizontalDivider(color = Color(0xFFF1F5F9))
              Spacer(modifier = Modifier.height(14.dp))

              // Service & Weight
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text(
                    text = "Jenis Layanan",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                  )
                  Text(
                    text = order.service.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "Berat Cucian",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                  )
                  Text(
                    text = "${order.weightKg} ${order.service.unit}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Pickup Address
              Row(verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = LaundryBluePrimary,
                  modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "Alamat Penjemputan",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                  )
                  Text(
                    text = order.pickupAddress,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E293B),
                  )
                  if (order.pickupNote.isNotEmpty()) {
                    Text(
                      text = "Catatan: ${order.pickupNote}",
                      fontSize = 12.sp,
                      color = Color(0xFF64748B),
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Total Price
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Total Biaya (Termasuk Antar)",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF475569),
                )
                Text(
                  text = formatRupiah(order.totalPrice),
                  fontSize = 16.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = LaundryBluePrimary,
                )
              }
            }
          }
        }

        // FITUR 1: Foto Cucian (Tugas 5)
        if (order.imagePath != null && File(order.imagePath).exists()) {
          item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "Foto Pakaian Cucian (Terlampir)",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = Color(0xFF0F172A),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val bitmap = remember(order.imagePath) {
                  BitmapFactory.decodeFile(order.imagePath)
                }
                if (bitmap != null) {
                  Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto Cucian",
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(200.dp)
                      .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Foto disimpan pada memori lokal perangkat",
                  fontSize = 11.sp,
                  color = Color(0xFF64748B),
                )
              }
            }
          }
        }

        // 2. Timeline Status Pesanan 5 Tahap (PRD 5.4)
        item {
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "Status Perkembangan Laundry",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color(0xFF0F172A),
          )
          Text(
            text = "Status diperbarui secara berkala sesuai tahapan proses",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 14.dp),
          )

          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              TrackingTimeline(currentStatus = order.status)
            }
          }
        }

        // 3. Info Kurir LaundryGo
        item {
          Spacer(modifier = Modifier.height(20.dp))
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(LaundryBlueContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = LaundryBluePrimary,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = order.courierName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                  )
                  Text(
                    text = "Kurir Bertugas",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                  )
                }
              }

              val context = LocalContext.current
              IconButton(
                onClick = {
                  val phoneNumber = "6281234567890" // contoh nomor kurir (format internasional)
                  val whatsappUrl = "https://wa.me/$phoneNumber"
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                  intent.setPackage("com.whatsapp")
                  try {
                    context.startActivity(intent)
                  } catch (e: android.content.ActivityNotFoundException) {
                    // Fallback: buka di browser jika WhatsApp tidak terpasang
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                    try {
                      context.startActivity(browserIntent)
                    } catch (e2: android.content.ActivityNotFoundException) {
                      Toast.makeText(context, "WhatsApp tidak terpasang", Toast.LENGTH_SHORT).show()
                    }
                  }
                },
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFDCFCE7)),
              ) {
                Icon(
                  imageVector = Icons.Default.Call,
                  contentDescription = "Hubungi Kurir",
                  tint = Color(0xFF16A34A),
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(30.dp))
        }
      }
    }
  }
}
