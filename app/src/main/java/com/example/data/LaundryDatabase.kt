package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [LaundryOrderEntity::class, LaundryServiceEntity::class, UserProfileEntity::class],
  version = 6,
  exportSchema = false,
)
abstract class LaundryDatabase : RoomDatabase() {
  abstract fun laundryOrderDao(): LaundryOrderDao

  companion object {
    @Volatile
    private var instance: LaundryDatabase? = null

    fun databaseBuilder(context: Context, databaseName: String): RoomDatabase.Builder<LaundryDatabase> =
      Room.databaseBuilder(
        context.applicationContext,
        LaundryDatabase::class.java,
        databaseName,
      ).addMigrations(
        CLEAR_V1_TO_V2,
        CLEAR_ORDERS_V2_TO_V3,
        SCOPE_ACCOUNTS_V3_TO_V4,
        RESTORE_DEMO_ACCOUNT_V4_TO_V5,
        ADD_IMAGE_PATH_V5_TO_V6,
      )

    fun getInstance(context: Context): LaundryDatabase =
      instance ?: synchronized(this) {
        instance ?: databaseBuilder(context, "laundrygo.db")
          .build().also { instance = it }
      }

    private val CLEAR_V1_TO_V2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS laundry_orders")
        db.execSQL("DROP TABLE IF EXISTS laundry_services")
        db.execSQL("DROP TABLE IF EXISTS user_profiles")
        db.execSQL(
          """CREATE TABLE IF NOT EXISTS laundry_orders (
            orderId TEXT NOT NULL,
            serviceId TEXT NOT NULL,
            serviceName TEXT NOT NULL,
            servicePricePerKg INTEGER NOT NULL,
            serviceUnit TEXT NOT NULL,
            serviceEstimatedDuration TEXT NOT NULL,
            serviceDescription TEXT NOT NULL,
            serviceIsPopular INTEGER NOT NULL,
            serviceIconName TEXT NOT NULL,
            weightKg REAL NOT NULL,
            pickupAddress TEXT NOT NULL,
            pickupNote TEXT NOT NULL,
            pickupDate TEXT NOT NULL,
            pickupTime TEXT NOT NULL,
            orderDate TEXT NOT NULL,
            status TEXT NOT NULL,
            deliveryFee INTEGER NOT NULL,
            discount INTEGER NOT NULL,
            totalPrice INTEGER NOT NULL,
            courierName TEXT NOT NULL,
            courierPhone TEXT NOT NULL,
            createdAtMillis INTEGER NOT NULL,
            PRIMARY KEY(orderId)
          )""".trimIndent(),
        )
        db.execSQL(
          """CREATE TABLE IF NOT EXISTS laundry_services (
            id TEXT NOT NULL,
            name TEXT NOT NULL,
            pricePerKg INTEGER NOT NULL,
            unit TEXT NOT NULL,
            estimatedDuration TEXT NOT NULL,
            description TEXT NOT NULL,
            isPopular INTEGER NOT NULL,
            iconName TEXT NOT NULL,
            displayOrder INTEGER NOT NULL,
            PRIMARY KEY(id)
          )""".trimIndent(),
        )
        db.execSQL(
          """CREATE TABLE IF NOT EXISTS user_profiles (
            profileId INTEGER NOT NULL,
            name TEXT NOT NULL,
            email TEXT NOT NULL,
            phone TEXT NOT NULL,
            address TEXT NOT NULL,
            totalOrders INTEGER NOT NULL,
            totalWeightKg REAL NOT NULL,
            points INTEGER NOT NULL,
            PRIMARY KEY(profileId)
          )""".trimIndent(),
        )
      }
    }

    private val CLEAR_ORDERS_V2_TO_V3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DELETE FROM laundry_orders")
        db.execSQL(
          "UPDATE user_profiles SET totalOrders = 0, totalWeightKg = 0, points = 0 WHERE profileId = 1",
        )
      }
    }

    private val SCOPE_ACCOUNTS_V3_TO_V4 = object : Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        val demoCredentials = PasswordHasher.create("password123")
        db.execSQL("DROP TABLE IF EXISTS laundry_orders")
        db.execSQL("ALTER TABLE user_profiles RENAME TO user_profiles_v3")
        db.execSQL(
          """CREATE TABLE IF NOT EXISTS laundry_orders (
            orderId TEXT NOT NULL,
            accountId TEXT NOT NULL,
            serviceId TEXT NOT NULL,
            serviceName TEXT NOT NULL,
            servicePricePerKg INTEGER NOT NULL,
            serviceUnit TEXT NOT NULL,
            serviceEstimatedDuration TEXT NOT NULL,
            serviceDescription TEXT NOT NULL,
            serviceIsPopular INTEGER NOT NULL,
            serviceIconName TEXT NOT NULL,
            weightKg REAL NOT NULL,
            pickupAddress TEXT NOT NULL,
            pickupNote TEXT NOT NULL,
            pickupDate TEXT NOT NULL,
            pickupTime TEXT NOT NULL,
            orderDate TEXT NOT NULL,
            status TEXT NOT NULL,
            deliveryFee INTEGER NOT NULL,
            discount INTEGER NOT NULL,
            totalPrice INTEGER NOT NULL,
            courierName TEXT NOT NULL,
            courierPhone TEXT NOT NULL,
            createdAtMillis INTEGER NOT NULL,
            PRIMARY KEY(orderId)
          )""".trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_laundry_orders_accountId ON laundry_orders(accountId)")
        db.execSQL(
          """CREATE TABLE IF NOT EXISTS user_profiles (
            accountId TEXT NOT NULL,
            loginIdentifier TEXT NOT NULL,
            passwordSalt TEXT NOT NULL,
            passwordHash TEXT NOT NULL,
            name TEXT NOT NULL,
            email TEXT NOT NULL,
            phone TEXT NOT NULL,
            address TEXT NOT NULL,
            totalOrders INTEGER NOT NULL,
            totalWeightKg REAL NOT NULL,
            points INTEGER NOT NULL,
            PRIMARY KEY(accountId)
          )""".trimIndent(),
        )
        db.execSQL(
          "CREATE UNIQUE INDEX IF NOT EXISTS index_user_profiles_loginIdentifier ON user_profiles(loginIdentifier)",
        )
        db.execSQL(
          """INSERT INTO user_profiles (
            accountId, loginIdentifier, passwordSalt, passwordHash, name, email, phone, address,
            totalOrders, totalWeightKg, points
          ) SELECT 'demo', lower(email), ?, ?, name, email, phone, address, 0, 0.0, 0
            FROM user_profiles_v3 WHERE profileId = 1""",
          arrayOf(demoCredentials.salt, demoCredentials.hash),
        )
        db.execSQL("DROP TABLE user_profiles_v3")
      }
    }

    private val RESTORE_DEMO_ACCOUNT_V4_TO_V5 = object : Migration(4, 5) {
      override fun migrate(db: SupportSQLiteDatabase) {
        val demoCredentials = PasswordHasher.create("password123")
        db.execSQL("DELETE FROM laundry_orders WHERE accountId = 'demo'")
        db.execSQL(
          """UPDATE user_profiles SET
            loginIdentifier = 'budi.pratama@email.com',
            passwordSalt = ?,
            passwordHash = ?,
            name = 'Budi Pratama',
            email = 'budi.pratama@email.com',
            phone = '0812-9876-5432',
            address = 'Jl. Pogung Kidul No. 42, Sleman, Yogyakarta (Kos Melati Kamar 204)',
            totalOrders = 0,
            totalWeightKg = 0.0,
            points = 0
            WHERE accountId = 'demo'""",
          arrayOf(demoCredentials.salt, demoCredentials.hash),
        )
      }
    }

    private val ADD_IMAGE_PATH_V5_TO_V6 = object : Migration(5, 6) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE laundry_orders ADD COLUMN imagePath TEXT")
      }
    }
  }

  abstract fun laundryServiceDao(): LaundryServiceDao
  abstract fun userProfileDao(): UserProfileDao
}