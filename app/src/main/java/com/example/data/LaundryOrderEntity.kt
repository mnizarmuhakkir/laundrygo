package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Index
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.model.LaundryOrder
import com.example.model.LaundryService
import com.example.model.OrderStatus
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "laundry_orders", indices = [Index(value = ["accountId"])])
data class LaundryOrderEntity(
  @PrimaryKey val orderId: String,
  val accountId: String,
  val serviceId: String,
  val serviceName: String,
  val servicePricePerKg: Int,
  val serviceUnit: String,
  val serviceEstimatedDuration: String,
  val serviceDescription: String,
  val serviceIsPopular: Boolean,
  val serviceIconName: String,
  val weightKg: Double,
  val pickupAddress: String,
  val pickupNote: String,
  val pickupDate: String,
  val pickupTime: String,
  val orderDate: String,
  val status: String,
  val deliveryFee: Int,
  val discount: Int,
  val totalPrice: Int,
  val courierName: String,
  val courierPhone: String,
  val createdAtMillis: Long,
  val imagePath: String? = null,
)

@Dao
interface LaundryOrderDao {
  @Query("SELECT * FROM laundry_orders WHERE accountId = :accountId ORDER BY createdAtMillis DESC")
  fun observeAll(accountId: String): Flow<List<LaundryOrderEntity>>

  @Query("SELECT COUNT(*) FROM laundry_orders")
  suspend fun count(): Int

  @Query("SELECT * FROM laundry_orders WHERE orderId = :orderId AND accountId = :accountId LIMIT 1")
  suspend fun findById(orderId: String, accountId: String): LaundryOrderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(order: LaundryOrderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(orders: List<LaundryOrderEntity>)

  @Query("UPDATE laundry_orders SET status = :status WHERE orderId = :orderId AND accountId = :accountId")
  suspend fun updateStatus(orderId: String, accountId: String, status: String)
}

fun LaundryOrderEntity.toLaundryOrder(): LaundryOrder = LaundryOrder(
  orderId = orderId,
  service = LaundryService(
    id = serviceId,
    name = serviceName,
    pricePerKg = servicePricePerKg,
    unit = serviceUnit,
    estimatedDuration = serviceEstimatedDuration,
    description = serviceDescription,
    isPopular = serviceIsPopular,
    iconName = serviceIconName,
  ),
  weightKg = weightKg,
  pickupAddress = pickupAddress,
  pickupNote = pickupNote,
  pickupDate = pickupDate,
  pickupTime = pickupTime,
  orderDate = orderDate,
  status = OrderStatus.valueOf(status),
  deliveryFee = deliveryFee,
  discount = discount,
  totalPrice = totalPrice,
  courierName = courierName,
  courierPhone = courierPhone,
  imagePath = imagePath,
)

fun LaundryOrder.toLaundryOrderEntity(
  accountId: String,
  createdAtMillis: Long = System.currentTimeMillis(),
) =
  LaundryOrderEntity(
    orderId = orderId,
    accountId = accountId,
    serviceId = service.id,
    serviceName = service.name,
    servicePricePerKg = service.pricePerKg,
    serviceUnit = service.unit,
    serviceEstimatedDuration = service.estimatedDuration,
    serviceDescription = service.description,
    serviceIsPopular = service.isPopular,
    serviceIconName = service.iconName,
    weightKg = weightKg,
    pickupAddress = pickupAddress,
    pickupNote = pickupNote,
    pickupDate = pickupDate,
    pickupTime = pickupTime,
    orderDate = orderDate,
    status = status.name,
    deliveryFee = deliveryFee,
    discount = discount,
    totalPrice = totalPrice,
    courierName = courierName,
    courierPhone = courierPhone,
    createdAtMillis = createdAtMillis,
    imagePath = imagePath,
  )