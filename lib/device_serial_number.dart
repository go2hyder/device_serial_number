import 'dart:async';

import 'package:flutter/services.dart';

/// Reads the hardware serial number of the current device.
///
/// On Android this returns `Build.getSerial()` / `Build.SERIAL`, falling back
/// to OEM/SUNMI system properties (e.g. `ro.sunmi.serial`, `ro.serialno`) when
/// those report "unknown" — common on SUNMI POS terminals. On unsupported
/// platforms, or when no serial can be determined, it returns `null`.
class DeviceSerialNumber {
  DeviceSerialNumber._();

  static const MethodChannel _channel = MethodChannel('device_serial_number');

  /// Returns the device hardware serial, or `null` when unavailable.
  ///
  /// On Android 8+ (API 26) the OS requires the `READ_PHONE_STATE` permission
  /// to be granted at runtime before `Build.getSerial()` succeeds; request it
  /// from the host app before calling this.
  static Future<String?> getSerialNumber() async {
    try {
      final serial = await _channel.invokeMethod<String>('getSerialNumber');
      if (serial == null || serial.trim().isEmpty) return null;
      return serial.trim();
    } on PlatformException {
      return null;
    } on MissingPluginException {
      return null;
    }
  }
}
