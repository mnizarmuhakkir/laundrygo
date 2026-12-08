package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LaundryBlueContainer
import com.example.ui.theme.LaundryBlueDark
import com.example.ui.theme.LaundryBluePrimary
import com.example.data.AccountCreationResult
import com.example.viewmodel.LaundryViewModel
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
  viewModel: LaundryViewModel,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Masuk, 1: Buat Akun

  // Login form state
  var loginIdentifier by remember { mutableStateOf("budi.pratama@email.com") }
  var loginPassword by remember { mutableStateOf("password123") }
  var loginPasswordVisible by remember { mutableStateOf(false) }
  var loginError by remember { mutableStateOf<String?>(null) }

  // Register form state
  var regName by remember { mutableStateOf("") }
  var regIdentifier by remember { mutableStateOf("") }
  var regPassword by remember { mutableStateOf("") }
  var regAddress by remember { mutableStateOf("") }
  var regPasswordVisible by remember { mutableStateOf(false) }
  var regError by remember { mutableStateOf<String?>(null) }
  val coroutineScope = rememberCoroutineScope()

  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            LaundryBlueContainer.copy(alpha = 0.5f),
            Color(0xFFF8FAFC),
          )
        )
      )
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(20.dp))

      // Logo and Branding (PRD 5.1)
      Box(
        modifier = Modifier
          .size(88.dp)
          .clip(CircleShape)
          .background(LaundryBluePrimary)
          .padding(4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_laundry_icon),
          contentDescription = "LaundryGo Logo",
          modifier = Modifier
            .size(76.dp)
            .clip(CircleShape),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "LaundryGo",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        color = LaundryBlueDark,
        fontSize = 28.sp,
      )

      Text(
        text = "Layanan Laundry Jemput-Antar Praktis & Cepat",
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFF64748B),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp),
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Auth Mode Switcher Tab
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFFF1F5F9),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .testTag("auth_tab_row"),
            indicator = {},
            divider = {},
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              modifier = Modifier
                .padding(4.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selectedTab == 0) LaundryBluePrimary else Color.Transparent)
                .testTag("tab_login"),
              text = {
                Text(
                  text = "Masuk",
                  color = if (selectedTab == 0) Color.White else Color(0xFF64748B),
                  fontWeight = FontWeight.Bold,
                )
              },
            )
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              modifier = Modifier
                .padding(4.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selectedTab == 1) LaundryBluePrimary else Color.Transparent)
                .testTag("tab_register"),
              text = {
                Text(
                  text = "Buat Akun",
                  color = if (selectedTab == 1) Color.White else Color(0xFF64748B),
                  fontWeight = FontWeight.Bold,
                )
              },
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          if (selectedTab == 0) {
            // LOGIN FORM
            Text(
              text = "Selamat Datang Kembali!",
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = Color(0xFF1E293B),
            )
            Text(
              text = "Masukkan email atau nomor HP untuk masuk",
              fontSize = 13.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.padding(top = 2.dp, bottom = 16.dp),
            )

            AnimatedVisibility(visible = loginError != null) {
              Text(
                text = loginError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp),
              )
            }

            OutlinedTextField(
              value = loginIdentifier,
              onValueChange = {
                loginIdentifier = it
                loginError = null
              },
              label = { Text("Email atau Nomor HP") },
              leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null, tint = LaundryBluePrimary)
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_login_identifier"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
              value = loginPassword,
              onValueChange = {
                loginPassword = it
                loginError = null
              },
              label = { Text("Password") },
              leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null, tint = LaundryBluePrimary)
              },
              trailingIcon = {
                IconButton(
                  onClick = { loginPasswordVisible = !loginPasswordVisible },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(
                    imageVector = if (loginPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (loginPasswordVisible) "Sembunyikan password" else "Tampilkan password",
                  )
                }
              },
              visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_login_password"),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = {
                if (loginIdentifier.trim().isEmpty() || loginPassword.trim().isEmpty()) {
                  loginError = "Email / nomor HP dan password harus diisi"
                } else {
                  coroutineScope.launch {
                    val success = viewModel.login(loginIdentifier, loginPassword)
                    if (!success) {
                      loginError = "Akun tidak ditemukan atau password salah"
                    }
                  }
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_login_submit"),
            ) {
              Text(
                text = "Masuk",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Demo fill button for quick reviewer access
            OutlinedButton(
              onClick = {
                loginIdentifier = "budi.pratama@email.com"
                loginPassword = "password123"
                coroutineScope.launch {
                  viewModel.login("budi.pratama@email.com", "password123")
                }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_quick_demo"),
            ) {
              Text(
                text = "Masuk Cepat Demo (Budi)",
                color = LaundryBluePrimary,
                fontWeight = FontWeight.Medium,
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Belum punya akun?",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
              )
              TextButton(
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("btn_switch_to_register"),
              ) {
                Text(
                  text = "Buat Akun",
                  color = LaundryBluePrimary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

          } else {
            // REGISTER FORM (PRD 5.1)
            Text(
              text = "Daftar Akun Baru",
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = Color(0xFF1E293B),
            )
            Text(
              text = "Lengkapi data diri untuk memesan laundry dengan mudah",
              fontSize = 13.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.padding(top = 2.dp, bottom = 16.dp),
            )

            AnimatedVisibility(visible = regError != null) {
              Text(
                text = regError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp),
              )
            }

            OutlinedTextField(
              value = regName,
              onValueChange = {
                regName = it
                regError = null
              },
              label = { Text("Nama Lengkap") },
              placeholder = { Text("Contoh: Siti Aisyah") },
              leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null, tint = LaundryBluePrimary)
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_reg_name"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = regIdentifier,
              onValueChange = {
                regIdentifier = it
                regError = null
              },
              label = { Text("Email atau Nomor HP") },
              placeholder = { Text("Contoh: 08123456789 atau nama@email.com") },
              leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null, tint = LaundryBluePrimary)
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_reg_identifier"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = regPassword,
              onValueChange = {
                regPassword = it
                regError = null
              },
              label = { Text("Password") },
              leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null, tint = LaundryBluePrimary)
              },
              trailingIcon = {
                IconButton(
                  onClick = { regPasswordVisible = !regPasswordVisible },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(
                    imageVector = if (regPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (regPasswordVisible) "Sembunyikan password" else "Tampilkan password",
                  )
                }
              },
              visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_reg_password"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = regAddress,
              onValueChange = {
                regAddress = it
                regError = null
              },
              label = { Text("Alamat Penjemputan / Kos") },
              placeholder = { Text("Contoh: Jl. Kaliurang KM 5, Kos Anggrek No. 3") },
              leadingIcon = {
                Icon(Icons.Default.Home, contentDescription = null, tint = LaundryBluePrimary)
              },
              maxLines = 2,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("input_reg_address"),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = {
                if (regName.trim().isEmpty() || regIdentifier.trim().isEmpty() || regPassword.trim().isEmpty()) {
                  regError = "Nama, email/nomor HP, dan password wajib diisi"
                } else {
                  coroutineScope.launch {
                    when (viewModel.register(
                      name = regName,
                      emailOrPhone = regIdentifier,
                      password = regPassword,
                      address = regAddress,
                    )) {
                      AccountCreationResult.CREATED -> {
                        loginIdentifier = regIdentifier
                        loginPassword = ""
                        loginError = "Akun berhasil dibuat. Silakan masuk."
                        regName = ""
                        regPassword = ""
                        regAddress = ""
                        selectedTab = 0
                      }
                      AccountCreationResult.ALREADY_EXISTS -> {
                        regError = "Email atau nomor HP sudah terdaftar"
                      }
                      AccountCreationResult.INVALID_INPUT -> {
                        regError = "Periksa kembali data yang dimasukkan"
                      }
                    }
                  }
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = LaundryBluePrimary),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_register_submit"),
            ) {
              Text(
                text = "Daftar Sekarang",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Sudah memiliki akun?",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
              )
              TextButton(
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("btn_switch_to_login"),
              ) {
                Text(
                  text = "Masuk",
                  color = LaundryBluePrimary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(30.dp))
    }
  }
}
