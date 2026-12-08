import 'dart:async';
import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';
import '../models/order_model.dart';

class DatabaseHelper {
  static final DatabaseHelper instance = DatabaseHelper._init();
  static Database? _database;

  DatabaseHelper._init();

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDB('laundrygo.db');
    return _database!;
  }

  Future<Database> _initDB(String filePath) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, filePath);

    return await openDatabase(
      path,
      version: 2,
      onCreate: _createDB,
      onUpgrade: _onUpgradeDB,
    );
  }

  Future _createDB(Database db, int version) async {
    await db.execute('''
      CREATE TABLE orders (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        orderId TEXT NOT NULL UNIQUE,
        serviceName TEXT NOT NULL,
        weightKg REAL NOT NULL,
        pickupAddress TEXT NOT NULL,
        pickupNote TEXT,
        pickupDate TEXT NOT NULL,
        pickupTime TEXT NOT NULL,
        totalPrice INTEGER NOT NULL,
        status TEXT NOT NULL,
        orderDate TEXT NOT NULL,
        courierName TEXT,
        courierPhone TEXT,
        imagePath TEXT
      )
    ''');

    // Menambahkan contoh data awal (Seed demo)
    await db.insert('orders', {
      'orderId': 'LG-8041',
      'serviceName': 'Cuci + Setrika',
      'weightKg': 3.5,
      'pickupAddress': 'Jl. Pogung Kidul No. 42, Sleman (Kamar 204)',
      'pickupNote': 'Pakaian putih dipisah',
      'pickupDate': 'Hari ini',
      'pickupTime': '13:00 - 15:00',
      'totalPrice': 33000,
      'status': 'Sedang Dicuci',
      'orderDate': '24 Nov 2026, 09:30',
      'courierName': 'Rian Pratama (Kurir)',
      'courierPhone': '0812-3456-7890',
      'imagePath': null,
    });
  }

  Future _onUpgradeDB(Database db, int oldVersion, int newVersion) async {
    if (oldVersion < 2) {
      // Migrasi penambahan kolom imagePath untuk Fitur 1 Tugas 5
      await db.execute('ALTER TABLE orders ADD COLUMN imagePath TEXT;');
    }
  }

  Future<int> insertOrder(OrderModel order) async {
    final db = await instance.database;
    return await db.insert(
      'orders',
      order.toMap(),
      conflictAlgorithm: ConflictAlgorithm.replace,
    );
  }

  Future<List<OrderModel>> getAllOrders() async {
    final db = await instance.database;
    final result = await db.query('orders', orderBy: 'id DESC');
    return result.map((json) => OrderModel.fromMap(json)).toList();
  }

  Future<OrderModel?> getOrderById(String orderId) async {
    final db = await instance.database;
    final maps = await db.query(
      'orders',
      where: 'orderId = ?',
      whereArgs: [orderId],
    );

    if (maps.isNotEmpty) {
      return OrderModel.fromMap(maps.first);
    }
    return null;
  }

  Future<int> updateOrderStatus(String orderId, String newStatus) async {
    final db = await instance.database;
    return await db.update(
      'orders',
      {'status': newStatus},
      where: 'orderId = ?',
      whereArgs: [orderId],
    );
  }

  Future<int> deleteOrder(String orderId) async {
    final db = await instance.database;
    return await db.delete(
      'orders',
      where: 'orderId = ?',
      whereArgs: [orderId],
    );
  }

  Future close() async {
    final db = await instance.database;
    db.close();
  }
}
