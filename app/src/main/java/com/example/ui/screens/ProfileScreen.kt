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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.viewmodel.LaundryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  val userProfile by viewModel.userProfile.collectAsState()
  val showEditDialog by viewModel.showEditProfileDialog.collectAsState()
  val showAboutDialog by viewModel.showAboutDialog.collectAsState()
  val showHelpDialog by viewModel.showHelpDialog.collectAsState()

  var showLogoutConfirmDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Profil Pengguna",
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
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFF8FAFC))
        .padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
      // 1. User Avatar & Header (PRD 5.6)
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card"),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(LaundryBluePrimary),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = userProfile.name.take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = userProfile.name,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = Color(0xFF0F172A),
              modifier = Modifier.testTag("profile_user_name"),
            )

            Text(
              text = userProfile.email,
              fontSize = 13.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.testTag("profile_user_email"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = null,
                tint = LaundryBluePrimary,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = userProfile.phone,
                fontSize = 13.sp,
                color = Color(0xFF475569),
                fontWeight = FontWeight.Medium,
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tombol Edit Profil (PRD 5.6)
            OutlinedButton(
              onClick = { viewModel.openEditProfile() },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("btn_edit_profile"),
            ) {
              Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                tint = LaundryBluePrimary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Edit Profil",
                color = LaundryBluePrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
            }
          }
        }
      }

      // 2. Statistics Grid
      item {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatCard(
            title = "Total Pesanan",
            value = "${userProfile.totalOrders}x",
            icon = Icons.Default.ShoppingBag,
            modifier = Modifier.weight(1f),
          )
          StatCard(
            title = "Total Cucian",
            value = "${userProfile.totalWeightKg} kg",
            icon = Icons.Default.Scale,
            modifier = Modifier.weight(1f),
          )
          StatCard(
            title = "Poin Reward",
            value = "${userProfile.points}",
            icon = Icons.Default.Star,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 3. Saved Address Info
      item {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = LaundryBluePrimary,
              modifier = Modifier
                .size(22.dp)
                .padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Alamat Pengiriman Utama",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF0F172A),
              )
              Text(
                text = userProfile.address,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 2.dp),
              )
            }
          }
        }
      }

      // 4. Menu List: Bantuan, Tentang LaundryGo, Keluar (PRD 5.6)
      item {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
          text = "Pengaturan & Info",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = Color(0xFF0F172A),
          modifier = Modifier.padding(bottom = 10.dp),
        )

        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            ProfileMenuItem(
              icon = Icons.AutoMirrored.Filled.HelpOutline,
              title = "Pusat Bantuan & FAQ",
              subtitle = "Pertanyaan seputar pemesanan & layanan",
              onClick = { viewModel.openHelp() },
              tag = "menu_help",
            )
            HorizontalDivider(color = Color(0xFFF1F5F9))
            ProfileMenuItem(
              icon = Icons.Default.Info,
              title = "Tentang LaundryGo",
              subtitle = "Informasi versi 1.0 & Tugas 3",
              onClick = { viewModel.openAbout() },
              tag = "menu_about",
            )
            HorizontalDivider(color = Color(0xFFF1F5F9))
            ProfileMenuItem(
              icon = Icons.AutoMirrored.Filled.Logout,
              title = "Keluar dari Akun",
              subtitle = "Kembali ke halaman login",
              onClick = { showLogoutConfirmDialog = true },
              isDestructive = true,
              tag = "menu_logout",
            )
          }
        }

        Spacer(modifier = Modifier.height(30.dp))
      }
    }
  }

  // Dialog Edit Profil
  if (showEditDialog) {
    EditProfileDialog(
      currentName = userProfile.name,
      currentEmail = userProfile.email,
      currentPhone = userProfile.phone,
      currentAddress = userProfile.address,
      onDismiss = { viewModel.closeEditProfile() },
      onSave = { name, email, phone, address ->
        viewModel.saveProfile(name, email, phone, address)
      },
    )
  }

  // Dialog Tentang LaundryGo (PRD 5.6)
  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { viewModel.closeAbout() },
      icon = {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = LaundryBluePrimary,
          modifier = Modifier.size(36.dp),
        )
      },
      title = {
        Text("Tentang LaundryGo", fontWeight = FontWeight.Bold)
      },
      text = {
        Column {
          Text(
            text = "LaundryGo Mobile v1.0",
            fontWeight = FontWeight.Bold,
            color = LaundryBluePrimary,
            fontSize = 14.sp,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Aplikasi pemesanan laundry jemput-antar yang praktis, cepat, dan higienis untuk mahasiswa, anak kos, dan pekerja.",
            fontSize = 13.sp,
            color = Color(0xFF475569),
            lineHeight = 18.sp,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Implementasi Antarmuka & Navigasi (Tugas 3):",
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Color(0xFF1E293B),
          )
          Text(
            text = "• Halaman Login & Registrasi\n• Halaman Home (Beranda)\n• Halaman Pemesanan Laundry\n• Halaman Tracking Pesanan (5 Tahapan)\n• Halaman Riwayat Pesanan\n• Halaman Profil Pengguna",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            lineHeight = 18.sp,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { viewModel.closeAbout() },
          colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
        ) {
          Text("Tutup")
        }
      },
      shape = RoundedCornerShape(16.dp),
      containerColor = Color.White,
    )
  }

  // Dialog Bantuan & FAQ (PRD 5.6)
  if (showHelpDialog) {
    AlertDialog(
      onDismissRequest = { viewModel.closeHelp() },
      icon = {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.HelpOutline,
          contentDescription = null,
          tint = LaundryBluePrimary,
          modifier = Modifier.size(36.dp),
        )
      },
      title = {
        Text("Bantuan & FAQ", fontWeight = FontWeight.Bold)
      },
      text = {
        Column {
          Text(
            text = "1. Bagaimana cara memesan?",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF1E293B),
          )
          Text(
            text = "Pilih jenis layanan di Home atau tab Pesanan, tentukan perkiraan berat, alamat, dan jadwal jemput.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 8.dp),
          )
          Text(
            text = "2. Berapa biaya jemput-antar?",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF1E293B),
          )
          Text(
            text = "Biaya jemput-antar Rp5.000 flat untuk radius hingga 5km.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 8.dp),
          )
          Text(
            text = "3. Apakah status pesanan dapat dipantau?",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF1E293B),
          )
          Text(
            text = "Ya, Anda dapat memantau 5 tahapan laundry secara langsung dari tab Riwayat atau banner aktif.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { viewModel.closeHelp() },
          colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
        ) {
          Text("Mengerti")
        }
      },
      shape = RoundedCornerShape(16.dp),
      containerColor = Color.White,
    )
  }

  // Dialog Konfirmasi Keluar (PRD 5.6)
  if (showLogoutConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirmDialog = false },
      title = {
        Text("Keluar dari Akun?", fontWeight = FontWeight.Bold)
      },
      text = {
        Text("Anda akan diarahkan kembali ke halaman login. Apakah Anda yakin?")
      },
      confirmButton = {
        Button(
          onClick = {
            showLogoutConfirmDialog = false
            viewModel.logout()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
          modifier = Modifier.testTag("btn_confirm_logout"),
        ) {
          Text("Ya, Keluar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirmDialog = false }) {
          Text("Batal", color = Color(0xFF64748B))
        }
      },
      shape = RoundedCornerShape(16.dp),
      containerColor = Color.White,
    )
  }
}

@Composable
private fun StatCard(
  title: String,
  value: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(LaundryBlueContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = LaundryBluePrimary,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = value,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        color = Color(0xFF0F172A),
      )
      Text(
        text = title,
        fontSize = 11.sp,
        color = Color(0xFF64748B),
      )
    }
  }
}

@Composable
private fun ProfileMenuItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  isDestructive: Boolean = false,
  tag: String = "",
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(if (isDestructive) Color(0xFFFEE2E2) else Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isDestructive) Color(0xFFDC2626) else LaundryBluePrimary,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column {
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = if (isDestructive) Color(0xFFDC2626) else Color(0xFF0F172A),
        )
        Text(
          text = subtitle,
          fontSize = 12.sp,
          color = Color(0xFF64748B),
        )
      }
    }

    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
      contentDescription = null,
      tint = Color(0xFFCBD5E1),
      modifier = Modifier.size(14.dp),
    )
  }
}

@Composable
private fun EditProfileDialog(
  currentName: String,
  currentEmail: String,
  currentPhone: String,
  currentAddress: String,
  onDismiss: () -> Unit,
  onSave: (name: String, email: String, phone: String, address: String) -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  var email by remember { mutableStateOf(currentEmail) }
  var phone by remember { mutableStateOf(currentPhone) }
  var address by remember { mutableStateOf(currentAddress) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Edit Profil Pengguna", fontWeight = FontWeight.Bold)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nama Lengkap") },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_input_name"),
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email") },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_input_email"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Nomor HP") },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_input_phone"),
        )
        OutlinedTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text("Alamat Utama") },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_input_address"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, email, phone, address) },
        colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("btn_save_profile"),
      ) {
        Text("Simpan Perubahan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal", color = Color(0xFF64748B))
      }
    },
    shape = RoundedCornerShape(16.dp),
    containerColor = Color.White,
  )
}
