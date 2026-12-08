import 'dart:io';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../helpers/db_helper.dart';
import '../models/order_model.dart';

class TrackingPage extends StatefulWidget {
  final String orderId;

  const TrackingPage({super.key, required this.orderId});

  @override
  State<TrackingPage> createState() => _TrackingPageState();
}

class _TrackingPageState extends State<TrackingPage> {
  OrderModel? _order;
  bool _isLoading = true;

  final currencyFormat = NumberFormat.currency(
    locale: 'id_ID',
    symbol: 'Rp ',
    decimalDigits: 0,
  );

  final List<Map<String, String>> _statusSteps = [
    {
      'title': 'Pesanan Dibuat',
      'desc': 'Pesanan telah dikonfirmasi dan menunggu penjemputan',
    },
    {
      'title': 'Dijemput Kurir',
      'desc': 'Pakaian sedang diambil kurir menuju tempat laundry',
    },
    {
      'title': 'Sedang Dicuci',
      'desc': 'Pakaian dicuci dengan deterjen higienis & wangi',
    },
    {
      'title': 'Sedang Disetrika',
      'desc': 'Pakaian disetrika rapi dengan uap pelicin',
    },
    {
      'title': 'Diantar / Selesai',
      'desc': 'Pakaian telah selesai dan diantar ke alamat Anda',
    },
  ];

  @override
  void initState() {
    super.initState();
    _loadOrderData();
  }

  Future<void> _loadOrderData() async {
    final order = await DatabaseHelper.instance.getOrderById(widget.orderId);
    if (mounted) {
      setState(() {
        _order = order;
        _isLoading = false;
      });
    }
  }

  int _getCurrentStepIndex(String status) {
    switch (status) {
      case 'Pesanan Dibuat':
        return 0;
      case 'Dijemput Kurir':
        return 1;
      case 'Sedang Dicuci':
        return 2;
      case 'Sedang Disetrika':
        return 3;
      case 'Diantar / Selesai':
        return 4;
      default:
        return 0;
    }
  }

  Future<void> _advanceStatus() async {
    if (_order == null) return;
    final currentIndex = _getCurrentStepIndex(_order!.status);
    if (currentIndex < _statusSteps.length - 1) {
      final nextStatus = _statusSteps[currentIndex + 1]['title']!;
      await DatabaseHelper.instance.updateOrderStatus(_order!.orderId, nextStatus);
      await _loadOrderData();

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Status diperbarui: $nextStatus'),
            backgroundColor: const Color(0xFF059669),
            duration: const Duration(seconds: 2),
          ),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }

    if (_order == null) {
      return Scaffold(
        appBar: AppBar(title: const Text('Detail Pesanan')),
        body: const Center(child: Text('Pesanan tidak ditemukan')),
      );
    }

    final currentStep = _getCurrentStepIndex(_order!.status);

    return Scaffold(
      backgroundColor: const Color(0xFFF8FAFC),
      appBar: AppBar(
        title: Text('Pelacakan ${_order!.orderId}', style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 17)),
        backgroundColor: Colors.white,
        foregroundColor: const Color(0xFF0F172A),
        elevation: 1,
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          // Kartu Header Ringkasan
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              gradient: const LinearGradient(
                colors: [Color(0xFF195391), Color(0xFF2563EB)],
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
              ),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      _order!.orderId,
                      style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 16),
                    ),
                    Container(
                      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.25),
                        borderRadius: BorderRadius.circular(20),
                      ),
                      child: Text(
                        _order!.status,
                        style: const TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.bold),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 10),
                Text(
                  '${_order!.serviceName} • ${_order!.weightKg} kg',
                  style: const TextStyle(color: Colors.white, fontSize: 14, fontWeight: FontWeight.w500),
                ),
                const SizedBox(height: 4),
                Text(
                  'Waktu Pesan: ${_order!.orderDate}',
                  style: TextStyle(color: Colors.white.withOpacity(0.8), fontSize: 12),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),

          // ====================================================
          // FITUR 1: MENAMPILKAN FOTO CUCIAN DI TRACKING
          // ====================================================
          if (_order!.imagePath != null && _order!.imagePath!.isNotEmpty) ...[
            const Text(
              'Foto Cucian (Bukti Kamera/Galeri)',
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15, color: Color(0xFF1E293B)),
            ),
            const SizedBox(height: 8),
            Container(
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: const Color(0xFFE2E8F0)),
              ),
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  ClipRRect(
                    borderRadius: BorderRadius.circular(12),
                    child: File(_order!.imagePath!).existsSync()
                        ? Image.file(
                            File(_order!.imagePath!),
                            height: 200,
                            width: double.infinity,
                            fit: BoxFit.cover,
                          )
                        : Container(
                            height: 120,
                            color: const Color(0xFFF1F5F9),
                            child: const Center(
                              child: Text('Foto tersimpan (path terdaftar di SQLite)'),
                            ),
                          ),
                  ),
                  const SizedBox(height: 8),
                  Row(
                    children: [
                      const Icon(Icons.check_circle, size: 16, color: Color(0xFF059669)),
                      const SizedBox(width: 6),
                      Expanded(
                        child: Text(
                          'File: ${_order!.imagePath!.split(Platform.pathSeparator).last}',
                          style: const TextStyle(fontSize: 11, color: Color(0xFF64748B)),
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 20),
          ],

          // Timeline Status
          const Text(
            'Tahapan Status Laundry',
            style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15, color: Color(0xFF1E293B)),
          ),
          const SizedBox(height: 12),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: const Color(0xFFE2E8F0)),
            ),
            child: Column(
              children: List.generate(_statusSteps.length, (index) {
                final isDone = index <= currentStep;
                final isCurrent = index == currentStep;
                final isLast = index == _statusSteps.length - 1;

                return Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Column(
                      children: [
                        Container(
                          width: 28,
                          height: 28,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: isDone ? const Color(0xFF195391) : const Color(0xFFE2E8F0),
                          ),
                          child: Icon(
                            isDone ? Icons.check : Icons.circle,
                            size: 14,
                            color: isDone ? Colors.white : const Color(0xFF94A3B8),
                          ),
                        ),
                        if (!isLast)
                          Container(
                            width: 2,
                            height: 40,
                            color: index < currentStep ? const Color(0xFF195391) : const Color(0xFFE2E8F0),
                          ),
                      ],
                    ),
                    const SizedBox(width: 14),
                    Expanded(
                      child: Padding(
                        padding: const EdgeInsets.only(bottom: 20),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              _statusSteps[index]['title']!,
                              style: TextStyle(
                                fontWeight: isCurrent ? FontWeight.bold : FontWeight.w600,
                                fontSize: 14,
                                color: isDone ? const Color(0xFF0F172A) : const Color(0xFF94A3B8),
                              ),
                            ),
                            const SizedBox(height: 2),
                            Text(
                              _statusSteps[index]['desc']!,
                              style: const TextStyle(fontSize: 12, color: Color(0xFF64748B)),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                );
              }),
            ),
          ),
          const SizedBox(height: 20),

          // Info Kurir & Alamat
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: const Color(0xFFE2E8F0)),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text('Informasi Penjemputan', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                const SizedBox(height: 10),
                Row(
                  children: [
                    const Icon(Icons.person, size: 18, color: Color(0xFF195391)),
                    const SizedBox(width: 8),
                    Text(_order!.courierName, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13)),
                  ],
                ),
                const SizedBox(height: 6),
                Row(
                  children: [
                    const Icon(Icons.phone, size: 18, color: Color(0xFF195391)),
                    const SizedBox(width: 8),
                    Text(_order!.courierPhone, style: const TextStyle(fontSize: 13, color: Color(0xFF64748B))),
                  ],
                ),
                const SizedBox(height: 6),
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Icon(Icons.location_on, size: 18, color: Color(0xFF195391)),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(_order!.pickupAddress, style: const TextStyle(fontSize: 13, color: Color(0xFF64748B))),
                    ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 20),

          // Tombol Simulasi Majukan Status
          if (currentStep < _statusSteps.length - 1)
            ElevatedButton.icon(
              onPressed: _advanceStatus,
              icon: const Icon(Icons.fast_forward),
              label: const Text('Simulasi Majukan Status (Demonstrasi)'),
              style: ElevatedButton.styleFrom(
                backgroundColor: const Color(0xFF0284C7),
                foregroundColor: Colors.white,
                padding: const EdgeInsets.symmetric(vertical: 14),
                shape: RoundedCornerShape(12),
              ),
            ),
          const SizedBox(height: 30),
        ],
      ),
    );
  }
}
