class OrderModel {
  final int? id;
  final String orderId;
  final String serviceName;
  final double weightKg;
  final String pickupAddress;
  final String pickupNote;
  final String pickupDate;
  final String pickupTime;
  final int totalPrice;
  final String status;
  final String orderDate;
  final String courierName;
  final String courierPhone;
  final String? imagePath; // FITUR 1: Path foto cucian (kamera/galeri)

  OrderModel({
    this.id,
    required this.orderId,
    required this.serviceName,
    required this.weightKg,
    required this.pickupAddress,
    this.pickupNote = '',
    required this.pickupDate,
    required this.pickupTime,
    required this.totalPrice,
    this.status = 'Pesanan Dibuat',
    required this.orderDate,
    this.courierName = 'Rian Pratama (Kurir LaundryGo)',
    this.courierPhone = '0812-3456-7890',
    this.imagePath,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'orderId': orderId,
      'serviceName': serviceName,
      'weightKg': weightKg,
      'pickupAddress': pickupAddress,
      'pickupNote': pickupNote,
      'pickupDate': pickupDate,
      'pickupTime': pickupTime,
      'totalPrice': totalPrice,
      'status': status,
      'orderDate': orderDate,
      'courierName': courierName,
      'courierPhone': courierPhone,
      'imagePath': imagePath,
    };
  }

  factory OrderModel.fromMap(Map<String, dynamic> map) {
    return OrderModel(
      id: map['id'],
      orderId: map['orderId'] ?? '',
      serviceName: map['serviceName'] ?? '',
      weightKg: (map['weightKg'] as num?)?.toDouble() ?? 0.0,
      pickupAddress: map['pickupAddress'] ?? '',
      pickupNote: map['pickupNote'] ?? '',
      pickupDate: map['pickupDate'] ?? '',
      pickupTime: map['pickupTime'] ?? '',
      totalPrice: map['totalPrice'] ?? 0,
      status: map['status'] ?? 'Pesanan Dibuat',
      orderDate: map['orderDate'] ?? '',
      courierName: map['courierName'] ?? 'Rian Pratama',
      courierPhone: map['courierPhone'] ?? '0812-3456-7890',
      imagePath: map['imagePath'],
    );
  }

  OrderModel copyWith({
    int? id,
    String? orderId,
    String? serviceName,
    double? weightKg,
    String? pickupAddress,
    String? pickupNote,
    String? pickupDate,
    String? pickupTime,
    int? totalPrice,
    String? status,
    String? orderDate,
    String? courierName,
    String? courierPhone,
    String? imagePath,
  }) {
    return OrderModel(
      id: id ?? this.id,
      orderId: orderId ?? this.orderId,
      serviceName: serviceName ?? this.serviceName,
      weightKg: weightKg ?? this.weightKg,
      pickupAddress: pickupAddress ?? this.pickupAddress,
      pickupNote: pickupNote ?? this.pickupNote,
      pickupDate: pickupDate ?? this.pickupDate,
      pickupTime: pickupTime ?? this.pickupTime,
      totalPrice: totalPrice ?? this.totalPrice,
      status: status ?? this.status,
      orderDate: orderDate ?? this.orderDate,
      courierName: courierName ?? this.courierName,
      courierPhone: courierPhone ?? this.courierPhone,
      imagePath: imagePath ?? this.imagePath,
    );
  }
}
