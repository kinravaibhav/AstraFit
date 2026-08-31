import 'package:flutter/foundation.dart';

import 'band_service.dart';
import 'mock_band_service.dart';
import 'ute_band_service.dart';

/// Picks the band implementation for the current platform.
///
/// Browsers have no route to a BLE peripheral, and the UTE SDK is an Android
/// AAR, so the web preview always runs on the mock. This is the single place
/// that decision is made.
BandService createBandService() {
  if (kIsWeb) return MockBandService();
  if (defaultTargetPlatform == TargetPlatform.android) return UteBandService();
  return MockBandService();
}

/// True when the running platform can talk to real hardware. The UI uses this
/// to label the preview honestly rather than pretending a band could pair.
bool get supportsRealBand =>
    !kIsWeb && defaultTargetPlatform == TargetPlatform.android;
