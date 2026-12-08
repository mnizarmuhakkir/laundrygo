package com.example.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.model.LaundryOrder
import com.example.model.LaundryService
import com.example.model.OrderStatus
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class LaundryRepository(
  private val database: LaundryDatabase,
) {
  companion object {
    const val DEMO_ACCOUNT_ID = "demo"
    private const val DEMO_PASSWORD = "password123"
  }

  private val orderDao = database.laundryOrderDao()
  private val serviceDao = database.laundryServiceDao()
  private val profileDao = database.userProfileDao()

  val defaultServices: List<LaundryService> = listOf(
    LaundryService(
      id = "wash_iron",
      name = "Cuci + Setrika",
      pricePerKg = 8000,
      unit = "kg",
      estimatedDuration = "2 Hari",
      description = "Pakaian dicuci higienis, disetrika rapi, dan dikemas harum siap pakai",
      isPopular = true,
      iconName = "iron",
    ),
    LaundryService(
      id = "wash_only",
      name = "Cuci Saja",
      pricePerKg = 6000,
      unit = "kg",
      estimatedDuration = "2 Hari",
      description = "Pakaian dicuci bersih, wangi segar, dikeringkan dan dilipat rapi",
      isPopular = false,
      iconName = "wash",
    ),
    LaundryService(
      id = "express",
      name = "Express Kilat",
      pricePerKg = 12000,
      unit = "kg",
      estimatedDuration = "6-12 Jam",
      description = "Layanan super cepat prioritas untuk kebutuhan mendesak anak kos & pekerja",
      isPopular = false,
      iconName = "flash",
    ),
    LaundryService(
      id = "iron_only",
      name = "Setrika Saja",
      pricePerKg = 5000,
      unit = "kg",
      estimatedDuration = "1 Hari",
      description = "Pakaian disetrika dengan uap pelicin berkualitas agar licin & rapi seketika",
      isPopular = false,
      iconName = "iron_only",
    ),
    LaundryService(
      id = "bedcover",
      name = "Bedcover & Selimut",
      pricePerKg = 25000,
      unit = "item",
      estimatedDuration = "3 Hari",
      description = "Pencucian mendalam khusus bedcover tebal, sprei besar, dan selimut wol",
      isPopular = false,
      iconName = "bed",
    ),
  )

  val defaultUserProfile = UserProfile(
    name = "Budi Pratama",
    email = "budi.pratama@email.com",
    phone = "0812-9876-5432",
    address = "Jl. Pogung Kidul No. 42, Sleman, Yogyakarta (Kos Melati Kamar 204)",
    totalOrders = 0,
    totalWeightKg = 0.0,
    points = 0,
  )

  val availableServices: Flow<List<LaundryService>> = serviceDao.observeAll().map { services ->
    services.map(LaundryServiceEntity::toLaundryService)
  }

  fun observeUserProfile(accountId: String): Flow<UserProfile?> =
    profileDao.observe(accountId).map { it?.toUserProfile() }

  fun observeOrders(accountId: String): Flow<List<LaundryOrder>> =
    orderDao.observeAll(accountId).map { entities ->
      entities.map(LaundryOrderEntity::toLaundryOrder)
    }

  suspend fun initializeData() {
    val demoCredentials = if (profileDao.find(DEMO_ACCOUNT_ID) == null) {
      withContext(Dispatchers.Default) { PasswordHasher.create(DEMO_PASSWORD) }
    } else {
      null
    }

    database.withTransaction {
      if (serviceDao.count() == 0) {
        serviceDao.insertAll(defaultServices.mapIndexed { index, service ->
          service.toLaundryServiceEntity(index)
        })
      }
      if (profileDao.find(DEMO_ACCOUNT_ID) == null) {
        val credentials = demoCredentials ?: PasswordHasher.create(DEMO_PASSWORD)
        profileDao.insertNew(
          defaultUserProfile.toUserProfileEntity(
            accountId = DEMO_ACCOUNT_ID,
            loginIdentifier = defaultUserProfile.email.trim().lowercase(),
            passwordSalt = credentials.salt,
            passwordHash = credentials.hash,
          ),
        )
      }
    }
  }

  suspend fun createAccount(
    name: String,
    emailOrPhone: String,
    password: String,
    address: String,
  ): AccountCreationResult {
    initializeData()
    val identifier = normalizeLoginIdentifier(emailOrPhone)
    if (identifier.isEmpty() || password.isEmpty()) return AccountCreationResult.INVALID_INPUT
    if (profileDao.findByLoginIdentifier(identifier) != null) {
      return AccountCreationResult.ALREADY_EXISTS
    }

    val credentials = withContext(Dispatchers.Default) { PasswordHasher.create(password) }
    val isEmail = identifier.contains('@')
    val account = UserProfile(
      name = name.trim(),
      email = if (isEmail) identifier else "$identifier@laundrygo.id",
      phone = if (isEmail) "Belum diisi" else emailOrPhone.trim(),
      address = address.trim().ifEmpty { defaultUserProfile.address },
      totalOrders = 0,
      totalWeightKg = 0.0,
      points = 0,
    )
    val entity = account.toUserProfileEntity(
      accountId = UUID.randomUUID().toString(),
      loginIdentifier = identifier,
      passwordSalt = credentials.salt,
      passwordHash = credentials.hash,
    )

    return try {
      profileDao.insertNew(entity)
      AccountCreationResult.CREATED
    } catch (_: SQLiteConstraintException) {
      AccountCreationResult.ALREADY_EXISTS
    }
  }

  suspend fun authenticate(emailOrPhone: String, password: String): String? {
    initializeData()
    val identifier = normalizeLoginIdentifier(emailOrPhone)
    val account = profileDao.findByLoginIdentifier(identifier) ?: return null
    val valid = withContext(Dispatchers.Default) {
      PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)
    }
    return account.accountId.takeIf { valid }
  }

  suspend fun addOrder(
    accountId: String,
    service: LaundryService,
    weightKg: Double,
    pickupAddress: String,
    pickupNote: String,
    pickupDate: String,
    pickupTime: String,
    imagePath: String? = null,
  ): LaundryOrder {
    val randomId = "LG-" + Random.nextInt(10000, 99999)
    val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
    val orderDate = sdf.format(Date())
    val deliveryFee = 5000
    val rawPrice = (service.pricePerKg * weightKg).toInt()
    val totalPrice = rawPrice + deliveryFee

    val newOrder = LaundryOrder(
      orderId = randomId,
      service = service,
      weightKg = weightKg,
      pickupAddress = pickupAddress,
      pickupNote = pickupNote,
      pickupDate = pickupDate,
      pickupTime = pickupTime,
      orderDate = orderDate,
      status = OrderStatus.CREATED,
      deliveryFee = deliveryFee,
      discount = 0,
      totalPrice = totalPrice,
      courierName = "Bambang Santoso (Kurir LaundryGo)",
      courierPhone = "0819-2233-4455",
      imagePath = imagePath,
    )

    initializeData()
    database.withTransaction {
      orderDao.insert(newOrder.toLaundryOrderEntity(accountId))
      val current = profileDao.find(accountId)
        ?: throw IllegalStateException("Akun tidak ditemukan")
      profileDao.upsert(
        current.copy(
          totalOrders = current.totalOrders + 1,
          totalWeightKg = current.totalWeightKg + weightKg,
          points = current.points + (weightKg * 10).toInt(),
        ),
      )
    }

    return newOrder
  }

  suspend fun advanceOrderStatus(orderId: String, accountId: String) {
    val currentStatus = orderDao.findById(orderId, accountId)?.status?.let(OrderStatus::valueOf) ?: return
    val nextStatus = currentStatus.next() ?: return
    orderDao.updateStatus(orderId, accountId, nextStatus.name)
  }

  suspend fun updateProfile(accountId: String, name: String, email: String, phone: String, address: String) {
    initializeData()
    val current = profileDao.find(accountId) ?: return
    profileDao.upsert(
      current.copy(
        name = name,
        email = email,
        phone = phone,
        address = address,
      ),
    )
  }

  private fun normalizeLoginIdentifier(value: String): String =
    if (value.contains('@')) value.trim().lowercase() else value.filter { it.isDigit() || it == '+' }

}

enum class AccountCreationResult {
  CREATED,
  ALREADY_EXISTS,
  INVALID_INPUT,
}
