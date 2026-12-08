package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LaundryDatabase
import com.example.data.LaundryRepository
import com.example.model.OrderStatus
import com.example.viewmodel.LaundryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `verify app name resource is LaundryGo`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LaundryGo", appName)
  }

  @Test
  fun `verify available services and pricing rules`() = runBlocking {
    val database = createInMemoryDatabase()
    val repository = LaundryRepository(database)
    repository.initializeData()
    val services = repository.availableServices.first()
    assertTrue(services.isNotEmpty())

    val washOnly = services.find { it.id == "wash_only" }
    assertNotNull(washOnly)
    assertEquals(6000, washOnly?.pricePerKg)

    val washIron = services.find { it.id == "wash_iron" }
    assertNotNull(washIron)
    assertEquals(8000, washIron?.pricePerKg)
    assertTrue(washIron?.isPopular == true)
    database.close()
  }

  @Test
  fun `verify order creation and status advance`() = runBlocking {
    val database = createInMemoryDatabase()
    val repository = LaundryRepository(database)
    repository.initializeData()
    val accountId = LaundryRepository.DEMO_ACCOUNT_ID
    val service = repository.availableServices.first()[0]
    val order = repository.addOrder(
      accountId = accountId,
      service = service,
      weightKg = 3.0,
      pickupAddress = "Jl. Melati No. 10",
      pickupNote = "Kamar 201",
      pickupDate = "Hari ini",
      pickupTime = "13:00 - 15:00"
    )

    assertEquals(OrderStatus.CREATED, order.status)
    // 3.0 * 8000 + 5000 = 29000
    assertEquals(29000, order.totalPrice)

    repository.advanceOrderStatus(order.orderId, accountId)
    val updatedOrder = repository.observeOrders(accountId).first().find { it.orderId == order.orderId }
    assertEquals(OrderStatus.PICKED_UP, updatedOrder?.status)
    database.close()
  }

  @Test
  fun `verify empty orders and new orders persist in sqlite`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val databaseName = "laundrygo-test-${System.nanoTime()}.db"
    val firstDatabase = LaundryDatabase.databaseBuilder(context, databaseName).build()
    val repository = LaundryRepository(firstDatabase)
    val accountId = LaundryRepository.DEMO_ACCOUNT_ID

    repository.initializeData()
    repository.initializeData()
    val initialOrders = repository.observeOrders(accountId).first()
    assertTrue(initialOrders.isEmpty())
    assertEquals(5, repository.availableServices.first().size)
    assertEquals("Budi Pratama", repository.observeUserProfile(accountId).first()?.name)
    assertEquals(0, repository.observeUserProfile(accountId).first()?.totalOrders)

    repository.updateProfile(
      accountId = accountId,
      name = "Nizar Test",
      email = "nizar@example.com",
      phone = "08123456789",
      address = "Jl. Melati No. 10",
    )

    val createdOrder = repository.addOrder(
      accountId = accountId,
      service = repository.availableServices.first()[0],
      weightKg = 2.5,
      pickupAddress = "Jl. Melati No. 10",
      pickupNote = "Kamar 201",
      pickupDate = "Besok",
      pickupTime = "13:00 - 15:00",
    )
    firstDatabase.close()

    val reopenedDatabase = LaundryDatabase.databaseBuilder(context, databaseName).build()
    val reopenedRepository = LaundryRepository(reopenedDatabase)
    val persistedOrders = reopenedRepository.observeOrders(accountId).first()
    assertTrue(persistedOrders.any { it.orderId == createdOrder.orderId })
    assertEquals(1, persistedOrders.size)
    assertEquals(5, reopenedRepository.availableServices.first().size)
    assertEquals("Nizar Test", reopenedRepository.observeUserProfile(accountId).first()?.name)
    assertEquals(1, reopenedRepository.observeUserProfile(accountId).first()?.totalOrders)
    assertEquals(2.5, reopenedRepository.observeUserProfile(accountId).first()?.totalWeightKg ?: 0.0, 0.0)
    assertEquals(25, reopenedRepository.observeUserProfile(accountId).first()?.points)
    reopenedDatabase.close()
    context.deleteDatabase(databaseName)
    Unit
  }

  @Test
  fun `verify upgrading database clears old rows before demo data is initialized`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val databaseName = "laundrygo-migration-test-${System.nanoTime()}.db"
    val legacyDatabase = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
    legacyDatabase.execSQL(
      "CREATE TABLE laundry_orders (orderId TEXT NOT NULL PRIMARY KEY)",
    )
    legacyDatabase.execSQL("INSERT INTO laundry_orders (orderId) VALUES ('LG-OLD')")
    legacyDatabase.version = 1
    legacyDatabase.close()

    val database = LaundryDatabase.databaseBuilder(context, databaseName).build()
    val repository = LaundryRepository(database)
    repository.initializeData()

    val orderIds = repository.observeOrders(LaundryRepository.DEMO_ACCOUNT_ID).first().map { it.orderId }
    assertTrue(orderIds.isEmpty())
    assertFalse(orderIds.contains("LG-OLD"))
    assertEquals(5, repository.availableServices.first().size)
    assertEquals("Budi Pratama", repository.observeUserProfile(LaundryRepository.DEMO_ACCOUNT_ID).first()?.name)
    assertEquals(0, repository.observeUserProfile(LaundryRepository.DEMO_ACCOUNT_ID).first()?.totalOrders)

    database.close()
    context.deleteDatabase(databaseName)
    Unit
  }

  @Test
  fun `verify version 3 migration clears orders and retains demo profile`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val databaseName = "laundrygo-v3-reset-test-${System.nanoTime()}.db"
    val oldDatabase = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
    oldDatabase.execSQL(
      """CREATE TABLE laundry_services (
        id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, pricePerKg INTEGER NOT NULL,
        unit TEXT NOT NULL, estimatedDuration TEXT NOT NULL, description TEXT NOT NULL,
        isPopular INTEGER NOT NULL, iconName TEXT NOT NULL, displayOrder INTEGER NOT NULL
      )""",
    )
    oldDatabase.execSQL("CREATE TABLE laundry_orders (orderId TEXT NOT NULL PRIMARY KEY)")
    oldDatabase.execSQL("INSERT INTO laundry_orders (orderId) VALUES ('LG-OLD')")
    oldDatabase.execSQL(
      """CREATE TABLE user_profiles (
        profileId INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, email TEXT NOT NULL,
        phone TEXT NOT NULL, address TEXT NOT NULL, totalOrders INTEGER NOT NULL,
        totalWeightKg REAL NOT NULL, points INTEGER NOT NULL
      )""",
    )
    oldDatabase.execSQL(
      """INSERT INTO user_profiles VALUES (
        1, 'm', '0987654321@laundrygo.id', '0987654321',
        'jalan p', 2, 4.5, 80
      )""",
    )
    oldDatabase.version = 3
    oldDatabase.close()

    val newDatabase = LaundryDatabase.databaseBuilder(context, databaseName).build()
    val newRepository = LaundryRepository(newDatabase)
    newRepository.initializeData()

    val demoAccountId = newRepository.authenticate("budi.pratama@email.com", "password123")
    assertEquals(LaundryRepository.DEMO_ACCOUNT_ID, demoAccountId)
    assertTrue(newRepository.observeOrders(LaundryRepository.DEMO_ACCOUNT_ID).first().isEmpty())
    val profile = newRepository.observeUserProfile(LaundryRepository.DEMO_ACCOUNT_ID).first()
    assertEquals("Budi Pratama", profile?.name)
    assertEquals(0, profile?.totalOrders)
    assertEquals(0.0, profile?.totalWeightKg ?: -1.0, 0.0)
    assertEquals(0, profile?.points)

    newDatabase.close()
    context.deleteDatabase(databaseName)
    Unit
  }

  @Test
  fun `verify new accounts have isolated orders and profile data`() = runBlocking {
    val database = createInMemoryDatabase()
    val repository = LaundryRepository(database)
    repository.initializeData()
    val demoAccountId = repository.authenticate("budi.pratama@email.com", "password123")!!

    assertEquals(
      com.example.data.AccountCreationResult.CREATED,
      repository.createAccount(
        name = "Siti Aisyah",
        emailOrPhone = "siti@example.com",
        password = "siti-password",
        address = "Jl. Mawar No. 2",
      ),
    )
    val sitiAccountId = repository.authenticate("SITI@example.com", "siti-password")!!
    assertNotEquals(demoAccountId, sitiAccountId)
    assertNull(repository.authenticate("siti@example.com", "password-salah"))

    val service = repository.availableServices.first()[0]
    val demoOrder = repository.addOrder(
      demoAccountId,
      service,
      1.0,
      "Alamat Budi",
      "",
      "Hari ini",
      "09:00 - 11:00",
    )
    val sitiOrder = repository.addOrder(
      sitiAccountId,
      service,
      2.0,
      "Alamat Siti",
      "",
      "Besok",
      "13:00 - 15:00",
    )

    assertEquals(listOf(demoOrder.orderId), repository.observeOrders(demoAccountId).first().map { it.orderId })
    assertEquals(listOf(sitiOrder.orderId), repository.observeOrders(sitiAccountId).first().map { it.orderId })
    assertEquals("Budi Pratama", repository.observeUserProfile(demoAccountId).first()?.name)
    assertEquals("Siti Aisyah", repository.observeUserProfile(sitiAccountId).first()?.name)
    assertEquals(1, repository.observeUserProfile(demoAccountId).first()?.totalOrders)
    assertEquals(1, repository.observeUserProfile(sitiAccountId).first()?.totalOrders)
    assertEquals(
      com.example.data.AccountCreationResult.ALREADY_EXISTS,
      repository.createAccount("Siti Lain", "siti@example.com", "another-password", "Alamat"),
    )
    database.close()
  }

  @Test
  fun `verify viewModel registration returns to login and switches accounts`() = runBlocking {
    val database = createInMemoryDatabase()
    val repository = LaundryRepository(database)
    repository.initializeData()
    val viewModel = LaundryViewModel(repository)
    viewModel.setWeight("4.0")
    // Subtotal with first service (Cuci + Setrika = 8000): 4.0 * 8000 = 32000
    assertEquals(32000, viewModel.calculateSubtotal())
    // Total with delivery fee 5000 = 37000
    assertEquals(37000, viewModel.calculateTotal())

    // Test logout and login
    viewModel.logout()
    assertEquals(false, viewModel.isLoggedIn.value)

    val demoLoginSuccess = viewModel.login("budi.pratama@email.com", "password123")
    assertTrue(demoLoginSuccess)
    assertEquals(true, viewModel.isLoggedIn.value)

    assertEquals(
      com.example.data.AccountCreationResult.CREATED,
      viewModel.register("Siti Aisyah", "siti@example.com", "siti-password", "Alamat Siti"),
    )
    assertFalse(viewModel.isLoggedIn.value)
    assertFalse(viewModel.login("siti@example.com", "password-salah"))
    assertTrue(viewModel.login("siti@example.com", "siti-password"))
    assertTrue(viewModel.isLoggedIn.value)
    database.close()
  }

  private fun createInMemoryDatabase(): LaundryDatabase =
    Room.inMemoryDatabaseBuilder(
      ApplicationProvider.getApplicationContext(),
      LaundryDatabase::class.java,
    ).build()
}
