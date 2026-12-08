package com.example.model

/**
 * Representasi layanan laundry yang tersedia di LaundryGo.
 */
data class LaundryService(
  val id: String,
  val name: String,
  val pricePerKg: Int,
  val unit: String = "kg",
  val estimatedDuration: String,
  val description: String,
  val isPopular: Boolean = false,
  val iconName: String = "wash",
)

/**
 * 5 Tahapan status pesanan sesuai PRD Seksi 5.4:
 * 1. Pesanan dibuat
 * 2. Dijemput
 * 3. Dicuci
 * 4. Disetrika
 * 5. Diantar atau selesai
 */
enum class OrderStatus(
  val stepNumber: Int,
  val title: String,
  val description: String,
) {
  CREATED(1, "Pesanan Dibuat", "Pesanan telah dikonfirmasi dan menunggu jadwal penjemputan"),
  PICKED_UP(2, "Dijemput Kurir", "Cucian telah diambil oleh kurir menuju tempat laundry"),
  WASHING(3, "Sedang Dicuci", "Pakaian sedang dicuci dengan deterjen premium & higienis"),
  IRONING(4, "Sedang Disetrika", "Pakaian disetrika rapi, wangi, dan dikemas higienis"),
  DELIVERED(5, "Diantar / Selesai", "Cucian telah selesai dan diantarkan kembali ke alamat Anda");

  fun next(): OrderStatus? {
    return when (this) {
      CREATED -> PICKED_UP
      PICKED_UP -> WASHING
      WASHING -> IRONING
      IRONING -> DELIVERED
      DELIVERED -> null
    }
  }
}

/**
 * Data model pesanan laundry
 */
data class LaundryOrder(
  val orderId: String,
  val service: LaundryService,
  val weightKg: Double,
  val pickupAddress: String,
  val pickupNote: String = "",
  val pickupDate: String,
  val pickupTime: String,
  val orderDate: String,
  val status: OrderStatus = OrderStatus.CREATED,
  val deliveryFee: Int = 5000,
  val discount: Int = 0,
  val totalPrice: Int,
  val courierName: String = "Rian Pratama (Kurir LaundryGo)",
  val courierPhone: String = "0812-3456-7890",
  val imagePath: String? = null,
)

/**
 * Profil pengguna LaundryGo
 */
data class UserProfile(
  val name: String,
  val email: String,
  val phone: String,
  val address: String,
  val totalOrders: Int = 4,
  val totalWeightKg: Double = 14.5,
  val points: Int = 240,
)

/**
 * Navigasi tab utama
 */
enum class NavigationTab(val label: String) {
  HOME("Home"),
  ORDER("Pesanan"),
  HISTORY("Riwayat"),
  PROFILE("Profil"),
}
