package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.model.NavigationTab
import com.example.ui.components.formatRupiah
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.viewmodel.LaundryViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  val selectedService by viewModel.selectedService.collectAsState()
  val availableServices by viewModel.availableServices.collectAsState()
  val weightText by viewModel.weightText.collectAsState()
  val pickupAddress by viewModel.pickupAddress.collectAsState()
  val pickupNote by viewModel.pickupNote.collectAsState()
  val pickupDate by viewModel.pickupDate.collectAsState()
  val pickupTime by viewModel.pickupTime.collectAsState()
  val formError by viewModel.formErrorMessage.collectAsState()
  val showSuccessDialog by viewModel.showOrderSuccessDialog.collectAsState()
  val lastCreatedOrder by viewModel.lastCreatedOrder.collectAsState()

  // Handle hardware back to return to Home
  BackHandler {
    viewModel.selectTab(NavigationTab.HOME)
  }

  val dateOptions = listOf("Hari ini", "Besok", "Lusa")
  val timeOptions = listOf("09:00 - 11:00", "13:00 - 15:00", "16:00 - 18:00")

  // Kalkulasi reaktif: dihitung ulang setiap kali selectedService atau weightText berubah
  val weight = weightText.toDoubleOrNull() ?: 0.0
  val subtotal = (selectedService.pricePerKg * weight).toInt()
  val deliveryFee = 5000
  val total = subtotal + deliveryFee

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Formulir Pemesanan",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.selectTab(NavigationTab.HOME) },
            modifier = Modifier.testTag("btn_order_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Kembali ke Home",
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
      // Bottom sticky summary & submit button
      Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Total Estimasi Biaya",
                fontSize = 12.sp,
                color = Color(0xFF64748B),
              )
              Text(
                text = formatRupiah(total),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LaundryBluePrimary,
                modifier = Modifier.testTag("order_total_price"),
              )
            }

            Button(
              onClick = { viewModel.submitOrder() },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
              contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("btn_submit_order"),
            ) {
              Text(
                text = "Buat Pesanan",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }
          }
        }
      }
    },
    modifier = modifier,
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFF8FAFC))
        .padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
      // Error alert if validation failed
      item {
        AnimatedVisibility(visible = formError != null) {
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 16.dp),
          ) {
            Text(
              text = formError ?: "",
              color = Color(0xFFB91C1C),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }

      // 1. Pilihan Jenis Layanan (PRD 5.3)
      item {
        Text(
          text = "1. Pilih Jenis Layanan",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )
        Text(
          text = "Harga dihitung per kilogram atau per satuan item",
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(bottom = 12.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          availableServices.forEach { service ->
            val isSelected = service.id == selectedService.id
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isSelected) LaundryBlueContainer else Color.White
              ),
              border = if (isSelected) {
                androidx.compose.foundation.BorderStroke(2.dp, LaundryBluePrimary)
              } else {
                androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
              },
              modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.setService(service) }
                .testTag("select_service_${service.id}"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) LaundryBluePrimary else Color.Transparent)
                    .border(2.dp, if (isSelected) LaundryBluePrimary else Color(0xFF94A3B8), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = service.name,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = Color(0xFF0F172A),
                    )
                    if (service.isPopular) {
                      Spacer(modifier = Modifier.width(6.dp))
                      Box(
                        modifier = Modifier
                          .clip(RoundedCornerShape(4.dp))
                          .background(Color(0xFFFEF3C7))
                          .padding(horizontal = 4.dp, vertical = 2.dp)
                      ) {
                        Text(
                          text = "Favorit",
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = Color(0xFFB45309),
                        )
                      }
                    }
                  }
                  Text(
                    text = service.description,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                  )
                }

                Text(
                  text = "${formatRupiah(service.pricePerKg)}/${service.unit}",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = LaundryBluePrimary,
                )
              }
            }
          }
        }
      }

      // 2. Input Perkiraan Berat Cucian (PRD 5.3)
      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "2. Perkiraan Berat Cucian (${selectedService.unit})",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )
        Text(
          text = "Cucian akan ditimbang ulang secara akurat saat kurir tiba",
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(bottom = 12.dp),
        )

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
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
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(LaundryBlueContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.Scale,
                  contentDescription = null,
                  tint = LaundryBluePrimary,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Perkiraan Berat",
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                )
                Text(
                  text = "Minimal 0.5 kg",
                  fontSize = 11.sp,
                  color = Color(0xFF64748B),
                )
              }
            }

            // Stepper controls
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              IconButton(
                onClick = { viewModel.decrementWeight(0.5) },
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFF1F5F9))
                  .testTag("btn_weight_minus"),
              ) {
                Icon(
                  imageVector = Icons.Default.Remove,
                  contentDescription = "Kurang berat",
                  tint = Color(0xFF0F172A),
                )
              }

              Box(
                modifier = Modifier
                  .width(64.dp)
                  .height(38.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xFFF8FAFC))
                  .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$weightText kg",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = LaundryBluePrimary,
                  modifier = Modifier.testTag("text_weight_value"),
                )
              }

              IconButton(
                onClick = { viewModel.incrementWeight(0.5) },
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(LaundryBluePrimary)
                  .testTag("btn_weight_plus"),
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Tambah berat",
                  tint = Color.White,
                )
              }
            }
          }
        }
      }

      // FITUR 1: Foto Cucian (Integrasi Kamera & Galeri)
      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "3. Foto Cucian (Kamera / Galeri)",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )
        Text(
          text = "Lampirkan foto pakaian untuk memudahkan verifikasi oleh kurir",
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(bottom = 12.dp),
        )

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            val photoPath by viewModel.orderPhotoPath.collectAsState()
            val context = LocalContext.current

            var tempPhotoFile by remember { mutableStateOf<File?>(null) }

            // Launcher 1: FileProvider Camera Capture (High-Res)
            val cameraFileLauncher = rememberLauncherForActivityResult(
              contract = ActivityResultContracts.TakePicture()
            ) { success ->
              if (success && tempPhotoFile != null && tempPhotoFile!!.exists()) {
                viewModel.setOrderPhotoPath(tempPhotoFile!!.absolutePath)
              }
            }

            // Launcher 2: Bitmap Preview Camera Capture (Fallback)
            val cameraPreviewLauncher = rememberLauncherForActivityResult(
              contract = ActivityResultContracts.TakePicturePreview()
            ) { bitmap ->
              if (bitmap != null) {
                try {
                  val file = File(context.cacheDir, "laundry_photo_${System.currentTimeMillis()}.jpg")
                  file.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                  }
                  viewModel.setOrderPhotoPath(file.absolutePath)
                } catch (e: Exception) {
                  Toast.makeText(context, "Gagal menyimpan foto: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
              }
            }

            // Helper untuk membuka kamera secara aman
            val launchCameraSafely = {
              try {
                val file = File(context.cacheDir, "laundry_photo_${System.currentTimeMillis()}.jpg")
                tempPhotoFile = file
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                cameraFileLauncher.launch(uri)
              } catch (_: Exception) {
                try {
                  cameraPreviewLauncher.launch(null)
                } catch (e2: Exception) {
                  Toast.makeText(context, "Tidak dapat membuka kamera: ${e2.localizedMessage}", Toast.LENGTH_LONG).show()
                }
              }
            }

            // Launcher 3: Permission Request Kamera
            val permissionLauncher = rememberLauncherForActivityResult(
              contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
              if (isGranted) {
                launchCameraSafely()
              } else {
                Toast.makeText(context, "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
              }
            }

            // Fungsi pemicu kamera dengan verifikasi izin
            val triggerCamera = {
              val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
              ) == PackageManager.PERMISSION_GRANTED

              if (isGranted) {
                launchCameraSafely()
              } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
              }
            }

            // Launcher 4: Gallery Picker
            val galleryLauncher = rememberLauncherForActivityResult(
              contract = ActivityResultContracts.GetContent()
            ) { uri ->
              if (uri != null) {
                try {
                  val file = File(context.cacheDir, "laundry_photo_${System.currentTimeMillis()}.jpg")
                  context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                      input.copyTo(output)
                    }
                  }
                  viewModel.setOrderPhotoPath(file.absolutePath)
                } catch (e: Exception) {
                  Toast.makeText(context, "Gagal memuat gambar galeri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
              }
            }

            if (photoPath != null && File(photoPath!!).exists()) {
              val bitmap = remember(photoPath) {
                BitmapFactory.decodeFile(photoPath)
              }
              if (bitmap != null) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, LaundryBluePrimary, RoundedCornerShape(12.dp)),
                ) {
                  Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto Cucian",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                  )
                  IconButton(
                    onClick = { viewModel.setOrderPhotoPath(null) },
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(Color.Red.copy(alpha = 0.8f)),
                  ) {
                    Icon(
                      imageVector = Icons.Default.Delete,
                      contentDescription = "Hapus Foto",
                      tint = Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "✓ Foto berhasil dilampirkan",
                    color = Color(0xFF059669),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "Ganti Foto",
                    color = LaundryBluePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { triggerCamera() },
                  )
                }
              }
            } else {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Default.CameraAlt,
                  contentDescription = null,
                  tint = LaundryBluePrimary,
                  modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Tambahkan Foto Cucian (Opsional)",
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  color = Color(0xFF0F172A),
                )
                Text(
                  text = "Bisa ambil langsung dengan kamera atau dari galeri HP",
                  fontSize = 11.sp,
                  color = Color(0xFF64748B),
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Button(
                    onClick = { triggerCamera() },
                    colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                  ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kamera", fontSize = 12.sp)
                  }
                  Button(
                    onClick = { galleryLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                  ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = LaundryBluePrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Galeri", fontSize = 12.sp, color = LaundryBluePrimary)
                  }
                }
              }
            }
          }
        }
      }

      // 4. Input Alamat Penjemputan (PRD 5.3)
      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "3. Alamat Penjemputan",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )
        Text(
          text = "Pastikan kurir dapat mengakses lokasi dengan mudah",
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(bottom = 12.dp),
        )

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
              value = pickupAddress,
              onValueChange = { viewModel.setPickupAddress(it) },
              label = { Text("Alamat Lengkap / Nama Kos") },
              leadingIcon = {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = LaundryBluePrimary)
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_pickup_address"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = pickupNote,
              onValueChange = { viewModel.setPickupNote(it) },
              label = { Text("Catatan Patokan (Opsional)") },
              placeholder = { Text("Contoh: Kamar lantai 2 atau titip satpam") },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_pickup_note"),
            )
          }
        }
      }

      // 4. Pilihan Jadwal Penjemputan (PRD 5.3)
      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "4. Pilihan Jadwal Penjemputan",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )
        Text(
          text = "Pilih waktu penjemputan cucian yang sesuai",
          fontSize = 12.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(bottom = 12.dp),
        )

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = LaundryBluePrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Pilih Hari",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              dateOptions.forEach { date ->
                val isSelected = date == pickupDate
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) LaundryBluePrimary else Color(0xFFF1F5F9))
                    .clickable { viewModel.setPickupDate(date) }
                    .padding(vertical = 10.dp)
                    .testTag("btn_date_$date"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = date,
                    color = if (isSelected) Color.White else Color(0xFF334155),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                tint = LaundryBluePrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Pilih Jam Penjemputan",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              timeOptions.forEach { time ->
                val isSelected = time == pickupTime
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) LaundryBlueContainer else Color(0xFFF8FAFC))
                    .border(
                      1.dp,
                      if (isSelected) LaundryBluePrimary else Color(0xFFE2E8F0),
                      RoundedCornerShape(10.dp)
                    )
                    .clickable { viewModel.setPickupTime(time) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("btn_time_${time.replace(" ", "_")}"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = time,
                      color = if (isSelected) LaundryBluePrimary else Color(0xFF334155),
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 13.sp,
                    )
                    if (isSelected) {
                      Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = LaundryBluePrimary,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // 5. Ringkasan Biaya (PRD 5.3)
      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "5. Ringkasan Biaya",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF0F172A),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${selectedService.name} ($weightText kg)",
                fontSize = 13.sp,
                color = Color(0xFF64748B),
              )
              Text(
                text = formatRupiah(subtotal),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A),
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Biaya Jemput-Antar",
                fontSize = 13.sp,
                color = Color(0xFF64748B),
              )
              Text(
                text = formatRupiah(deliveryFee),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A),
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Total Pembayaran",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
              )
              Text(
                text = formatRupiah(total),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LaundryBluePrimary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(30.dp))
      }
    }
  }

  // Pesanan Berhasil Dialog
  if (showSuccessDialog && lastCreatedOrder != null) {
    val order = lastCreatedOrder!!
    AlertDialog(
      onDismissRequest = { viewModel.dismissSuccessDialogAndTrack() },
      icon = {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = Color(0xFF16A34A),
          modifier = Modifier.size(48.dp),
        )
      },
      title = {
        Text(
          text = "Pesanan Berhasil Dibuat!",
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = Color(0xFF0F172A),
        )
      },
      text = {
        Column {
          Text(
            text = "Nomor Pesanan: ${order.orderId}",
            fontWeight = FontWeight.Bold,
            color = LaundryBluePrimary,
            fontSize = 15.sp,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Layanan: ${order.service.name} (${order.weightKg} kg)",
            fontSize = 13.sp,
            color = Color(0xFF475569),
          )
          Text(
            text = "Jadwal: ${order.pickupDate}, ${order.pickupTime}",
            fontSize = 13.sp,
            color = Color(0xFF475569),
          )
          Text(
            text = "Total Biaya: ${formatRupiah(order.totalPrice)}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F172A),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Kurir LaundryGo akan segera menuju lokasi Anda. Pantau perkembangan cucian Anda di halaman Tracking.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { viewModel.dismissSuccessDialogAndTrack() },
          colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("btn_confirm_order_dialog"),
        ) {
          Text("Lihat Tracking Pesanan", fontWeight = FontWeight.Bold)
        }
      },
      shape = RoundedCornerShape(16.dp),
      containerColor = Color.White,
    )
  }
}
