package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Index
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.model.LaundryService
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "laundry_services")
data class LaundryServiceEntity(
  @PrimaryKey val id: String,
  val name: String,
  val pricePerKg: Int,
  val unit: String,
  val estimatedDuration: String,
  val description: String,
  val isPopular: Boolean,
  val iconName: String,
  val displayOrder: Int,
)

@Dao
interface LaundryServiceDao {
  @Query("SELECT * FROM laundry_services ORDER BY displayOrder ASC")
  fun observeAll(): Flow<List<LaundryServiceEntity>>

  @Query("SELECT COUNT(*) FROM laundry_services")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(services: List<LaundryServiceEntity>)
}

fun LaundryServiceEntity.toLaundryService() = LaundryService(
  id = id,
  name = name,
  pricePerKg = pricePerKg,
  unit = unit,
  estimatedDuration = estimatedDuration,
  description = description,
  isPopular = isPopular,
  iconName = iconName,
)

fun LaundryService.toLaundryServiceEntity(displayOrder: Int) = LaundryServiceEntity(
  id = id,
  name = name,
  pricePerKg = pricePerKg,
  unit = unit,
  estimatedDuration = estimatedDuration,
  description = description,
  isPopular = isPopular,
  iconName = iconName,
  displayOrder = displayOrder,
)

@Entity(
  tableName = "user_profiles",
  indices = [Index(value = ["loginIdentifier"], unique = true)],
)
data class UserProfileEntity(
  @PrimaryKey val accountId: String,
  val loginIdentifier: String,
  val passwordSalt: String,
  val passwordHash: String,
  val name: String,
  val email: String,
  val phone: String,
  val address: String,
  val totalOrders: Int,
  val totalWeightKg: Double,
  val points: Int,
)

@Dao
interface UserProfileDao {
  @Query("SELECT * FROM user_profiles WHERE accountId = :accountId LIMIT 1")
  fun observe(accountId: String): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profiles WHERE accountId = :accountId LIMIT 1")
  suspend fun find(accountId: String): UserProfileEntity?

  @Query("SELECT * FROM user_profiles WHERE loginIdentifier = :identifier LIMIT 1")
  suspend fun findByLoginIdentifier(identifier: String): UserProfileEntity?

  @Query("SELECT COUNT(*) FROM user_profiles")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertNew(profile: UserProfileEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(profile: UserProfileEntity)
}

fun UserProfileEntity.toUserProfile() = UserProfile(
  name = name,
  email = email,
  phone = phone,
  address = address,
  totalOrders = totalOrders,
  totalWeightKg = totalWeightKg,
  points = points,
)

fun UserProfile.toUserProfileEntity(
  accountId: String,
  loginIdentifier: String,
  passwordSalt: String,
  passwordHash: String,
) = UserProfileEntity(
  accountId = accountId,
  loginIdentifier = loginIdentifier,
  passwordSalt = passwordSalt,
  passwordHash = passwordHash,
  name = name,
  email = email,
  phone = phone,
  address = address,
  totalOrders = totalOrders,
  totalWeightKg = totalWeightKg,
  points = points,
)