/// Connection lifecycle, mirrored from UTE's `BleConnectStateListener`.
enum BandConnectionState { disconnected, connecting, connected, syncing }

extension BandConnectionStateX on BandConnectionState {
  String get label => switch (this) {
        BandConnectionState.disconnected => 'Disconnected',
        BandConnectionState.connecting => 'Connecting…',
        BandConnectionState.connected => 'Connected',
        BandConnectionState.syncing => 'Syncing…',
      };

  bool get isUsable =>
      this == BandConnectionState.connected || this == BandConnectionState.syncing;
}

/// A band seen during a scan, before it is bound.
class DiscoveredBand {
  const DiscoveredBand({
    required this.name,
    required this.address,
    this.rssi = 0,
  });

  final String name;
  final String address;
  final int rssi;

  /// Rough signal buckets — screenless bands give the user no other cue about
  /// which physical device they are looking at.
  int get signalBars {
    if (rssi >= -55) return 4;
    if (rssi >= -67) return 3;
    if (rssi >= -80) return 2;
    return 1;
  }

  Map<String, dynamic> toJson() => {
        'name': name,
        'address': address,
        'rssi': rssi,
      };

  factory DiscoveredBand.fromJson(Map<String, dynamic> json) => DiscoveredBand(
        name: (json['name'] as String?)?.trim().isNotEmpty == true
            ? json['name'] as String
            : 'Unnamed band',
        address: json['address'] as String,
        rssi: (json['rssi'] as num?)?.toInt() ?? 0,
      );
}

/// The band this phone is bound to. Persisted so the app can auto-reconnect.
class BoundBand {
  const BoundBand({
    required this.name,
    required this.address,
    required this.boundAt,
    this.firmwareVersion,
    this.model,
    this.serialNumber,
    this.batteryPercent,
    this.batteryCharging = false,
    this.lastSyncedAt,
  });

  final String name;
  final String address;
  final DateTime boundAt;

  final String? firmwareVersion;
  final String? model;
  final String? serialNumber;

  final int? batteryPercent;
  final bool batteryCharging;
  final DateTime? lastSyncedAt;

  BoundBand copyWith({
    String? name,
    String? firmwareVersion,
    String? model,
    String? serialNumber,
    int? batteryPercent,
    bool? batteryCharging,
    DateTime? lastSyncedAt,
  }) {
    return BoundBand(
      name: name ?? this.name,
      address: address,
      boundAt: boundAt,
      firmwareVersion: firmwareVersion ?? this.firmwareVersion,
      model: model ?? this.model,
      serialNumber: serialNumber ?? this.serialNumber,
      batteryPercent: batteryPercent ?? this.batteryPercent,
      batteryCharging: batteryCharging ?? this.batteryCharging,
      lastSyncedAt: lastSyncedAt ?? this.lastSyncedAt,
    );
  }

  Map<String, dynamic> toJson() => {
        'name': name,
        'address': address,
        'boundAt': boundAt.millisecondsSinceEpoch,
        'firmwareVersion': firmwareVersion,
        'model': model,
        'serialNumber': serialNumber,
        'batteryPercent': batteryPercent,
        'batteryCharging': batteryCharging,
        'lastSyncedAt': lastSyncedAt?.millisecondsSinceEpoch,
      };

  factory BoundBand.fromJson(Map<String, dynamic> json) => BoundBand(
        name: json['name'] as String? ?? 'Band',
        address: json['address'] as String,
        boundAt: DateTime.fromMillisecondsSinceEpoch(
          (json['boundAt'] as num?)?.toInt() ??
              DateTime.now().millisecondsSinceEpoch,
        ),
        firmwareVersion: json['firmwareVersion'] as String?,
        model: json['model'] as String?,
        serialNumber: json['serialNumber'] as String?,
        batteryPercent: (json['batteryPercent'] as num?)?.toInt(),
        batteryCharging: json['batteryCharging'] as bool? ?? false,
        lastSyncedAt: json['lastSyncedAt'] == null
            ? null
            : DateTime.fromMillisecondsSinceEpoch(
                (json['lastSyncedAt'] as num).toInt(),
              ),
      );
}

/// Hardware/firmware identity read back after connecting.
class BandDeviceInfo {
  const BandDeviceInfo({
    this.firmwareVersion,
    this.model,
    this.serialNumber,
    this.protocolVersion,
  });

  final String? firmwareVersion;
  final String? model;
  final String? serialNumber;
  final String? protocolVersion;

  factory BandDeviceInfo.fromJson(Map<String, dynamic> json) => BandDeviceInfo(
        firmwareVersion: json['deviceVersion'] as String? ??
            json['firmwareVersion'] as String?,
        model: json['model'] as String?,
        serialNumber: json['serialNumber'] as String?,
        protocolVersion: json['protocolVersion'] as String?,
      );
}

class BandBattery {
  const BandBattery({required this.percent, required this.charging});

  final int percent;
  final bool charging;

  /// UTE `BatteryInfo.status`: 0 idle, 1 charging, 2 full.
  factory BandBattery.fromJson(Map<String, dynamic> json) => BandBattery(
        percent: (json['percents'] as num?)?.toInt() ??
            (json['percent'] as num?)?.toInt() ??
            0,
        charging: ((json['status'] as num?)?.toInt() ?? 0) == 1,
      );
}
