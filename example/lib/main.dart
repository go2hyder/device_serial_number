import 'package:flutter/material.dart';

import 'package:device_serial_number/device_serial_number.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  String _serialNumber = 'Unknown';

  @override
  void initState() {
    super.initState();
    _loadSerialNumber();
  }

  Future<void> _loadSerialNumber() async {
    final serial =
        await DeviceSerialNumber.getSerialNumber() ?? 'Unavailable';
    if (!mounted) return;
    setState(() {
      _serialNumber = serial;
    });
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Device serial number')),
        body: Center(child: Text('Serial: $_serialNumber\n')),
      ),
    );
  }
}
