// This is a basic Flutter integration test.
//
// Since integration tests run in a full Flutter application, they can interact
// with the host side of a plugin implementation, unlike Dart unit tests.
//
// For more information about Flutter integration tests, please see
// https://flutter.dev/to/integration-testing

import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';

import 'package:device_serial_number/device_serial_number.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('getSerialNumber returns without throwing',
      (WidgetTester tester) async {
    // The serial may be null on emulators/unsupported platforms; just verify
    // the call completes.
    await DeviceSerialNumber.getSerialNumber();
  });
}
