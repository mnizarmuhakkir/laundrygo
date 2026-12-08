package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DryCleaning
import androidx.compose.material.icons.filled.Iron
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LaundryOrder
import com.example.model.LaundryService
import com.example.model.NavigationTab
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRupiah
import com.example.ui.theme.LaundryAqua
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.viewmodel.LaundryViewModel

@Composable
fun HomeScreen(
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  val userProfile by viewModel.userProfile.collectAsState()
  val orders by viewModel.orders.collectAsState()
  val services by viewModel.availableServices.collectAsState()
  val weatherData by viewModel.weatherData.collectAsState()

  // Most recent order
  val latestOrder: LaundryOrder? = orders.firstOrNull()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC)),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    // 1. Top Header with User Greeting (PRD 5.2)
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                LaundryBlueDark,
                LaundryBluePrimary,
              )
            )
          )
          .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 28.dp)
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = userProfile.name.take(1).uppercase(),
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 20.sp,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Halo, ${userProfile.name} 👋",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  fontSize = 17.sp,
                )
                Text(
                  text = "Cucian menumpuk? Kami siap jemput!",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.85f),
                  fontSize = 13.sp,
                )
              }
            }

            IconButton(
              onClick = { /* Notifikasi info */ },
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f)),
            ) {
              Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifikasi",
                tint = Color.White,
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // Quick Points & Info Strip
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.12f))
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${userProfile.points} Poin LaundryGo",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              )
            }
            Text(
              text = "Gratis Jemput Radius 3km",
              color = Color.White.copy(alpha = 0.9f),
              fontSize = 12.sp,
            )
          }
      }
    }
    }

    // FITUR 2: API Cuaca Real-time (Tugas 5)
    item {
      weatherData?.let { weather ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (weather.isRainy) Color(0xFF334155) else Color(0xFF1E40AF)
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
            .testTag("home_weather_banner"),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = weather.icon, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Kota ${weather.location} • Real-time API",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                  )
                  Text(
                    text = "${weather.condition} • ${String.format(java.util.Locale.US, "%.1f", weather.temperature)}°C",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                  )
                }
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(20.dp))
                  .background(Color.White.copy(alpha = 0.2f))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "Live Weather",
                  color = Color.White,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Text(
                text = weather.recommendation,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }
    }

    // 2. Promo Banner (PRD 5.2)
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(top = 16.dp)
          .testTag("home_promo_banner"),
      ) {
        Column {
          Image(
            painter = painterResource(id = R.drawable.laundry_hero),
            contentDescription = "Laundry Hero Promo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(130.dp),
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Promo Spesial Anak Kos & Mahasiswa",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
              )
              Text(
                text = "Gunakan kode HEMATKOS untuk potongan Rp5.000",
                fontSize = 12.sp,
                color = Color(0xFF64748B),
              )
            }
            Button(
              onClick = { viewModel.selectTab(NavigationTab.ORDER) },
              shape = RoundedCornerShape(8.dp),
              colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("btn_claim_promo"),
            ) {
              Text("Pakai", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // 3. Ringkasan Status Pesanan Terakhir (PRD 5.2)
    item {
      Spacer(modifier = Modifier.height(20.dp))
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Status Pesanan Aktif",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
          )
          Text(
            text = "Lihat Semua",
            color = LaundryBluePrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
              .clickable { viewModel.selectTab(NavigationTab.HISTORY) }
              .padding(4.dp),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (latestOrder != null) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.trackOrder(latestOrder.orderId) }
              .testTag("home_latest_order_card"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = latestOrder.orderId,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = LaundryBlueDark,
                  )
                  Text(
                    text = latestOrder.orderDate,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                  )
                }
                StatusBadge(status = latestOrder.status)
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${latestOrder.service.name} (${latestOrder.weightKg} ${latestOrder.service.unit})",
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                )
                Text(
                  text = formatRupiah(latestOrder.totalPrice),
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = LaundryBluePrimary,
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              // Linear step progress indicator
              val progress = latestOrder.status.stepNumber / 5f
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
                color = LaundryBluePrimary,
                trackColor = Color(0xFFE2E8F0),
                strokeCap = StrokeCap.Round,
              )

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Tahap: ${latestOrder.status.title}",
                  fontSize = 12.sp,
                  color = Color(0xFF64748B),
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { viewModel.trackOrder(latestOrder.orderId) }
                    .padding(4.dp)
                ) {
                  Text(
                    text = "Pantau Status",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LaundryBluePrimary,
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = LaundryBluePrimary,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
            }
          }
        } else {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("home_no_active_order"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "Belum ada pesanan aktif",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color(0xFF1E293B),
              )
              Text(
                text = "Pesanan yang Anda buat akan muncul di sini.",
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 4.dp),
              )
              Button(
                onClick = { viewModel.selectTab(NavigationTab.ORDER) },
                modifier = Modifier.padding(top = 8.dp),
              ) {
                Text("Buat Pesanan")
              }
            }
          }
        }
      }
    }

    // 4. Layanan LaundryGo (Cuci, Cuci + Setrika, Express, etc.) (PRD 5.2)
    item {
      Spacer(modifier = Modifier.height(24.dp))
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Pilih Layanan Laundry",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1E293B),
            )
            Text(
              text = "Pilih layanan sesuai kebutuhan pakaian Anda",
              fontSize = 12.sp,
              color = Color(0xFF64748B),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
      }
    }

    // Horizontal / Vertical cards for services
    items(services) { service ->
      ServiceItemCard(
        service = service,
        onClick = { viewModel.openOrderWithService(service) },
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
      )
    }

    // 5. Tombol Pesan Sekarang (PRD 5.2) & Keunggulan
    item {
      Spacer(modifier = Modifier.height(16.dp))
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Button(
          onClick = { viewModel.selectTab(NavigationTab.ORDER) },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("btn_home_order_now"),
        ) {
          Icon(
            imageVector = Icons.Default.LocalLaundryService,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Pesan Laundry Sekarang",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trust badges
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceAround,
        ) {
          TrustBadge(icon = Icons.Default.Verified, title = "100% Bersih", subtitle = "Deterjen premium")
          TrustBadge(icon = Icons.Default.Bolt, title = "Tepat Waktu", subtitle = "Sesuai estimasi")
          TrustBadge(icon = Icons.Default.CheckCircle, title = "Garansi Harum", subtitle = "Wangi tahan lama")
        }
      }
    }
  }
}

@Composable
private fun ServiceItemCard(
  service: LaundryService,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("service_card_${service.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (service.isPopular) LaundryBlueContainer else Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center,
      ) {
        val icon = when (service.id) {
          "wash_iron" -> Icons.Default.DryCleaning
          "wash_only" -> Icons.Default.LocalLaundryService
          "express" -> Icons.Default.Bolt
          "iron_only" -> Icons.Default.Iron
          else -> Icons.Default.Bed
        }
        Icon(
          imageVector = icon,
          contentDescription = service.name,
          tint = if (service.isPopular) LaundryBluePrimary else Color(0xFF475569),
          modifier = Modifier.size(28.dp),
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = service.name,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF0F172A),
          )
          if (service.isPopular) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFFEF3C7))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "Terpopuler",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = service.description,
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = 16.sp,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${formatRupiah(service.pricePerKg)} / ${service.unit}",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = LaundryBluePrimary,
          )
          Text(
            text = "⏱ ${service.estimatedDuration}",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
          )
        }
      }
    }
  }
}

@Composable
private fun TrustBadge(icon: ImageVector, title: String, subtitle: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = LaundryBluePrimary,
      modifier = Modifier.size(24.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = title,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF0F172A),
    )
    Text(
      text = subtitle,
      fontSize = 10.sp,
      color = Color(0xFF64748B),
    )
  }
}
