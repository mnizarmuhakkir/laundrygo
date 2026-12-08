import 'dart:io';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:intl/intl.dart';
import '../helpers/db_helper.dart';
import '../models/order_model.dart';
import 'tracking_page.dart';

class OrderPage extends StatefulWidget {
  final String? initialService;

  const OrderPage({super.key, this.initialService});

  @override
  State<OrderPage> createState() => _OrderPageState();
}

class _OrderPageState extends State<OrderPage> {
  final _formKey = GlobalKey<FormState>();

  String _selectedService = 'Cuci + Setrika';
  int _pricePerKg = 8000;
  double _weight = 3.0;

  final TextEditingController _weightController = TextEditingController(text: '3.0');
  final TextEditingController _addressController = TextEditingController(
    text: 'Jl. Pogung Kidul No. 42, Sleman (Kos Melati Kamar 204)',
  );
  final TextEditingController _noteController = TextEditingController();

  String _pickupDate = 'Hari ini';
  String _pickupTime = '13:00 - 15:00';

  // ====================================================
  // FITUR 1: INTEGRASI FITUR KAMERA & GALERI
  // ====================================================
  XFile? _selectedImage;
  final ImagePicker _picker = ImagePicker();

  final currencyFormat = NumberFormat.currency(
    locale: 'id_ID',
    symbol: 'Rp ',
    decimalDigits: 0,
  );

  @override
  void initState() {
    super.initState();
    if (widget.initialService != null) {
      _selectedService = widget.initialService!;
      _updateServicePrice(_selectedService);
    }
  }

  void _updateServicePrice(String service) {
    switch (service) {
      case 'Cuci + Setrika':
        _pricePerKg = 8000;
        break;
      case 'Cuci Saja':
        _pricePerKg = 6000;
        break;
      case 'Express Kilat':
        _pricePerKg = 12000;
        break;
      case 'Setrika Saja':
        _pricePerKg = 5000;
        break;
      case 'Bedcover & Selimut':
        _pricePerKg = 25000;
        break;
    }
  }

  int get _totalPrice {
    return (_weight * _pricePerKg).round() + 5000; // Ongkir tetap Rp 5.000
  }

  // Fungsi untuk memilih sumber foto (Kamera atau Galeri)
  Future<void> _pickImage(ImageSource source) async {
    try {
      final pickedFile = await _picker.pickImage(
        source: source,
        imageQuality: 80,
      );

      if (pickedFile != null) {
        setState(() {
          _selectedImage = pickedFile;
        });
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Gagal mengambil foto: $e')),
      );
    }
  }

  void _showImagePickerOptions() {
    showModalBottomSheet(
      context: context,
      shape: const RoundedCornerShape(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (context) {
        return SafeArea(
          child: Padding(
            padding: const EdgeInsets.symmetric(vertical: 20, horizontal: 16),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text(
                  'Lampirkan Foto Cucian',
                  style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 16),
                ListTile(
                  leading: const CircleAvatar(
                    backgroundColor: Color(0xFFEFF6FF),
                    child: Icon(Icons.camera_alt, color: Color(0xFF195391)),
                  ),
                  title: const Text('Ambil dari Kamera', style: TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: const Text('Gunakan kamera ponsel untuk memotret pakaian'),
                  onTap: () {
                    Navigator.pop(context);
                    _pickImage(ImageSource.camera);
                  },
                ),
                ListTile(
                  leading: const CircleAvatar(
                    backgroundColor: Color(0xFFEFF6FF),
                    child: Icon(Icons.photo_library, color: Color(0xFF195391)),
                  ),
                  title: const Text('Pilih dari Galeri', style: TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: const Text('Ambil foto pakaian yang tersimpan di galeri'),
                  onTap: () {
                    Navigator.pop(context);
                    _pickImage(ImageSource.gallery);
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _submitOrder() async {
    if (!_formKey.currentState!.validate()) return;

    final String generatedId = 'LG-${DateTime.now().millisecondsSinceEpoch.toString().substring(8)}';
    final String nowFormatted = DateFormat('dd MMM yyyy, HH:mm').format(DateTime.now());

    final newOrder = OrderModel(
      orderId: generatedId,
      serviceName: _selectedService,
      weightKg: _weight,
      pickupAddress: _addressController.text.trim(),
      pickupNote: _noteController.text.trim(),
      pickupDate: _pickupDate,
      pickupTime: _pickupTime,
      totalPrice: _totalPrice,
      status: 'Pesanan Dibuat',
      orderDate: nowFormatted,
      courierName: 'Rian Pratama (Kurir)',
      courierPhone: '0812-3456-7890',
      imagePath: _selectedImage?.path, // FITUR 1: Simpan path foto ke database
    );

    await DatabaseHelper.instance.insertOrder(newOrder);

    if (!mounted) return;

    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        shape: RoundedCornerShape(borderRadius: BorderRadius.circular(16)),
        title: const Row(
          children: [
            Icon(Icons.check_circle, color: Color(0xFF059669), size: 28),
            SizedBox(width: 8),
            Text('Pesanan Berhasil!'),
          ],
        ),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Nomor Pesanan: $generatedId', style: const TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 6),
            Text('Layanan: $_selectedService ($_weight kg)'),
            Text('Total: ${currencyFormat.format(_totalPrice)}'),
            if (_selectedImage != null) ...[
              const SizedBox(height: 6),
              const Row(
                children: [
                  Icon(Icons.image, size: 16, color: Color(0xFF195391)),
                  SizedBox(width: 4),
                  Text('Foto cucian berhasil dilampirkan', style: TextStyle(fontSize: 12, color: Color(0xFF059669))),
                ],
              ),
            ],
            const SizedBox(height: 10),
            const Text(
              'Data pesanan telah disimpan di basis data lokal SQLite (Room).',
              style: TextStyle(fontSize: 12, color: Color(0xFF64748B)),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context); // Tutup dialog
              Navigator.pop(context); // Kembali ke Home
            },
            child: const Text('Ke Beranda'),
          ),
          ElevatedButton(
            onPressed: () {
              Navigator.pop(context); // Tutup dialog
              Navigator.pushReplacement(
                context,
                MaterialPageRoute(
                  builder: (context) => TrackingPage(orderId: generatedId),
                ),
              );
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: const Color(0xFF195391),
              foregroundColor: Colors.white,
            ),
            child: const Text('Lacak Pesanan'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8FAFC),
      appBar: AppBar(
        title: const Text('Form Pemesanan', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
        backgroundColor: Colors.white,
        foregroundColor: const Color(0xFF0F172A),
        elevation: 1,
      ),
      body: Form(
        key: _formKey,
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            // Pilih Layanan
            const Text('Pilih Layanan Laundry', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
            const SizedBox(height: 8),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 14),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: const Color(0xFFCBD5E1)),
              ),
              child: DropdownButtonHideUnderline(
                child: DropdownButton<String>(
                  value: _selectedService,
                  isExpanded: true,
                  items: [
                    'Cuci + Setrika',
                    'Cuci Saja',
                    'Express Kilat',
                    'Setrika Saja',
                    'Bedcover & Selimut',
                  ].map((s) => DropdownMenuItem(value: s, child: Text(s))).toList(),
                  onChanged: (val) {
                    if (val != null) {
                      setState(() {
                        _selectedService = val;
                        _updateServicePrice(val);
                      });
                    }
                  },
                ),
              ),
            ),
            const SizedBox(height: 16),

            // Input Berat
            const Text('Estimasi Berat Cucian (kg / item)', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
            const SizedBox(height: 8),
            Row(
              children: [
                IconButton.filledTonal(
                  onPressed: () {
                    if (_weight > 1.0) {
                      setState(() {
                        _weight = (_weight - 0.5);
                        _weightController.text = _weight.toStringAsFixed(1);
                      });
                    }
                  },
                  icon: const Icon(Icons.remove),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: TextFormField(
                    controller: _weightController,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    textAlign: TextAlign.center,
                    decoration: InputDecoration(
                      filled: true,
                      fillColor: Colors.white,
                      suffixText: 'kg',
                      border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                    ),
                    onChanged: (val) {
                      final parsed = double.tryParse(val);
                      if (parsed != null && parsed > 0) {
                        setState(() => _weight = parsed);
                      }
                    },
                    validator: (val) {
                      if (val == null || val.isEmpty) return 'Wajib diisi';
                      final parsed = double.tryParse(val);
                      if (parsed == null || parsed <= 0) return 'Berat tidak valid';
                      return null;
                    },
                  ),
                ),
                const SizedBox(width: 8),
                IconButton.filledTonal(
                  onPressed: () {
                    setState(() {
                      _weight = (_weight + 0.5);
                      _weightController.text = _weight.toStringAsFixed(1);
                    });
                  },
                  icon: const Icon(Icons.add),
                ),
              ],
            ),
            const SizedBox(height: 16),

            // ====================================================
            // FITUR 1: WIDGET PREVIEW DAN TOMBOL KAMERA / GALERI
            // ====================================================
            const Text(
              'Foto Cucian (Integrasi Kamera / Galeri)',
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14),
            ),
            const SizedBox(height: 4),
            const Text(
              'Foto pakaian membantu kurir & petugas laundry memverifikasi barang',
              style: TextStyle(color: Color(0xFF64748B), fontSize: 12),
            ),
            const SizedBox(height: 8),

            if (_selectedImage != null)
              Stack(
                children: [
                  Container(
                    height: 180,
                    width: double.infinity,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(color: const Color(0xFF195391), width: 1.5),
                    ),
                    clipBehavior: Clip.antiAlias,
                    child: Image.file(
                      File(_selectedImage!.path),
                      fit: BoxFit.cover,
                    ),
                  ),
                  Positioned(
                    top: 8,
                    right: 8,
                    child: Row(
                      children: [
                        ElevatedButton.icon(
                          onPressed: _showImagePickerOptions,
                          icon: const Icon(Icons.refresh, size: 16),
                          label: const Text('Ganti', style: TextStyle(fontSize: 12)),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.white.withOpacity(0.9),
                            foregroundColor: Colors.black87,
                            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                          ),
                        ),
                        const SizedBox(width: 6),
                        IconButton.filled(
                          onPressed: () => setState(() => _selectedImage = null),
                          icon: const Icon(Icons.delete, size: 18),
                          style: IconButton.styleFrom(backgroundColor: Colors.redAccent),
                        ),
                      ],
                    ),
                  ),
                ],
              )
            else
              InkWell(
                onTap: _showImagePickerOptions,
                borderRadius: BorderRadius.circular(14),
                child: Container(
                  height: 120,
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: const Color(0xFFCBD5E1), style: BorderStyle.solid),
                  ),
                  child: const Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.add_a_photo, color: Color(0xFF195391), size: 36),
                        SizedBox(height: 8),
                        Text(
                          'Ambil Foto Cucian / Pilih dari Galeri',
                          style: TextStyle(color: Color(0xFF195391), fontWeight: FontWeight.bold, fontSize: 13),
                        ),
                        SizedBox(height: 2),
                        Text(
                          'Ketuk di sini untuk menyalakan Kamera atau Galeri',
                          style: TextStyle(color: Color(0xFF64748B), fontSize: 11),
                        ),
                      ],
                    ),
                  ),
                ),
              ),

            const SizedBox(height: 16),

            // Alamat Penjemputan
            const Text('Alamat Penjemputan', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
            const SizedBox(height: 8),
            TextFormField(
              controller: _addressController,
              maxLines: 2,
              decoration: InputDecoration(
                filled: true,
                fillColor: Colors.white,
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
              ),
              validator: (val) => val == null || val.isEmpty ? 'Alamat penjemputan wajib diisi' : null,
            ),
            const SizedBox(height: 16),

            // Catatan
            const Text('Catatan Tambahan (Opsional)', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
            const SizedBox(height: 8),
            TextFormField(
              controller: _noteController,
              decoration: InputDecoration(
                hintText: 'Contoh: Pisahkan kemeja putih, jangan terlalu wangi',
                filled: true,
                fillColor: Colors.white,
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
              ),
            ),
            const SizedBox(height: 16),

            // Jadwal
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Tanggal Jemput', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                      const SizedBox(height: 6),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 10),
                        decoration: BoxDecoration(
                          color: Colors.white,
                          borderRadius: BorderRadius.circular(10),
                          border: Border.all(color: const Color(0xFFCBD5E1)),
                        ),
                        child: DropdownButtonHideUnderline(
                          child: DropdownButton<String>(
                            value: _pickupDate,
                            isExpanded: true,
                            items: ['Hari ini', 'Besok', 'Lusa']
                                .map((d) => DropdownMenuItem(value: d, child: Text(d, style: const TextStyle(fontSize: 13))))
                                .toList(),
                            onChanged: (val) => setState(() => _pickupDate = val!),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Slot Waktu', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                      const SizedBox(height: 6),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 10),
                        decoration: BoxDecoration(
                          color: Colors.white,
                          borderRadius: BorderRadius.circular(10),
                          border: Border.all(color: const Color(0xFFCBD5E1)),
                        ),
                        child: DropdownButtonHideUnderline(
                          child: DropdownButton<String>(
                            value: _pickupTime,
                            isExpanded: true,
                            items: ['09:00 - 11:00', '13:00 - 15:00', '16:00 - 18:00']
                                .map((t) => DropdownMenuItem(value: t, child: Text(t, style: const TextStyle(fontSize: 13))))
                                .toList(),
                            onChanged: (val) => setState(() => _pickupTime = val!),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: 20),

            // Rincian Pembayaran
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: const Color(0xFFE2E8F0)),
              ),
              child: Column(
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text('Tarif ($_selectedService)', style: const TextStyle(color: Color(0xFF64748B))),
                      Text('${currencyFormat.format(_pricePerKg)} x $_weight kg'),
                    ],
                  ),
                  const SizedBox(height: 6),
                  const Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text('Ongkos Antar-Jemput', style: TextStyle(color: Color(0xFF64748B))),
                      Text('Rp 5.000'),
                    ],
                  ),
                  const Divider(height: 18),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      const Text('Total Pembayaran', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),
                      Text(
                        currencyFormat.format(_totalPrice),
                        style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: Color(0xFF195391)),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),

            ElevatedButton(
              onPressed: _submitOrder,
              style: ElevatedButton.styleFrom(
                backgroundColor: const Color(0xFF195391),
                foregroundColor: Colors.white,
                padding: const EdgeInsets.symmetric(vertical: 16),
                shape: RoundedCornerShape(12),
              ),
              child: const Text('Konfirmasi & Buat Pesanan', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),
            ),
            const SizedBox(height: 30),
          ],
        ),
      ),
    );
  }
}
