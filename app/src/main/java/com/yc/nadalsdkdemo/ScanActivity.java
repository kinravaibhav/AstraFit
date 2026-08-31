package com.yc.nadalsdkdemo;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.core.app.ActivityCompat;

import com.tbruyelle.rxpermissions.RxPermissions;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.scan.UteScanCallback;
import com.yc.nadalsdk.scan.UteScanDevice;
import com.yc.nadalsdkdemo.jl.SPDao;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;

import rx.functions.Action1;

public class ScanActivity extends Activity implements AdapterView.OnItemClickListener {
    /**
     * 扫描设备时间ms。30S内最多只能扫描5次，否则扫描不出设备，系统提示is scanning too frequently
     */
    private final int SCAN_TIME = 10000;
    private ListView mListView;
    private ScanListAdapter mScanListAdapter;
    private UteBleClient mUteBleClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);
        mUteBleClient = MyApplication.getBleClient();
        mListView = findViewById(R.id.mListView);
        mListView.setOnItemClickListener(this);
        mScanListAdapter = new ScanListAdapter(MyApplication.getContext());
        mListView.setAdapter(mScanListAdapter);
        scanDevice();
    }

    public void onClickScanDevice(View view) {
        LogUtils.i("onClickScanDevice");
        scanDevice();
    }

    public void onClickCancelScan(View view) {
        LogUtils.i("onClickCancelScan");
        cancelScan();
    }

    private void cancelScan() {
        if (isAndroid_12() && ActivityCompat.checkSelfPermission(ScanActivity.this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            ToastUtil.showToast("Please allow APP to access BLUETOOTH_SCAN permission");
        } else {
            mUteBleClient.cancelScan();
        }
    }

    private void scanDevice() {
        mScanListAdapter.clearScanDevice();
        if (!mUteBleClient.isBluetoothEnable()) {
            ToastUtil.showToast("Please turn on your phone's bluetooth");
            return;
        }
        String[] permissions;
        if (isAndroid_12()) {
            //把BLUETOOTH_CONNECT也申请了，因为搜索出来时需要获取蓝牙名称来显示，而获取蓝牙名称需要用到这个权限
            permissions = new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION
                    , Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT};
        } else {
            permissions = new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION};
        }

        new RxPermissions(this).request(permissions).subscribe(new Action1<Boolean>() {
            @Override
            public void call(Boolean aBoolean) {
                if (!aBoolean) {
                    ToastUtil.showToast("Please allow APP to access location ,BLUETOOTH_SCAN,BLUETOOTH_CONNECT permission");
                    return;
                }
                mUteBleClient.scanDevice(new UteScanCallback() {
                    @Override
                    public void onScanning(UteScanDevice device) {//每扫描到一个就回调一个
                        if (filterDevice(device)) {
                            mScanListAdapter.addScanDevice(device);
                        }
                    }

                    @Override
                    public void onScanComplete(List<UteScanDevice> scanDeviceList) {//扫描结束，回调全部
                        LogUtils.i("onScanComplete UteScanDevice =" + scanDeviceList.size());
                        List<UteScanDevice> filterDeviceList = new ArrayList<>();
                        for (int i = 0; i < scanDeviceList.size(); i++) {
                            UteScanDevice device = scanDeviceList.get(i);
                            if (filterDevice(device)) {
                                filterDeviceList.add(device);
                            }
                        }
                        mScanListAdapter.addScanDeviceAll(filterDeviceList);
                    }

                    @Override
                    public void onScanFailed(int errorCode) {
                        LogUtils.i("onScanFailed errorCode =" + errorCode);
                    }
                }, SCAN_TIME);
            }

        });

    }

    private boolean filterDevice(UteScanDevice device) {
        byte[] scanRecord = device.getScanRecord();
        if (TextUtils.isEmpty(device.getDevice().getName())){
            return false;
        }
        StringBuilder stringBuilder = new StringBuilder(scanRecord.length);
        for (byte byteChar : scanRecord) {
            stringBuilder.append(String.format("%02X ", byteChar));
        }
        boolean filterJx = (stringBuilder.toString().contains("55 55"));
        boolean filterGlasses = (stringBuilder.toString().contains("3A 55"));
        filterJx = filterGlasses || filterJx || (device.getDevice().getName().startsWith("AT"));
        boolean glasses = (device.getDevice().getName().startsWith("ABA002"));
        boolean clip = (device.getDevice().getName().startsWith("Tic"));
        boolean finalFilter = filterJx || clip || glasses;
//        finalFilter = glasses;
        return finalFilter;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (isAndroid_12()) {
            String[] permissions = new String[]{Manifest.permission.BLUETOOTH_CONNECT};
            new RxPermissions(this).request(permissions).subscribe(new Action1<Boolean>() {
                @Override
                public void call(Boolean aBoolean) {
                    if (aBoolean) {
                        startDeviceActivity(position);
                    } else {
                        ToastUtil.showToast("Please allow APP to access BLUETOOTH_CONNECT permission");
                    }
                }
            });
        } else {
            startDeviceActivity(position);
        }
    }

    private void startDeviceActivity(int position) {
        UteScanDevice device = mScanListAdapter.getScanDevice(position);
        String deviceName = "";
        if (isAndroid_12() &&
                ActivityCompat.checkSelfPermission(ScanActivity.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ToastUtil.showToast("Please allow APP to access BLUETOOTH_CONNECT permission");
        } else {
            deviceName = device.getDevice().getName();
        }

        final String deviceAddress = device.getDevice().getAddress();
        LogUtils.i("onItemClick deviceName =" + deviceName + ",deviceAddress =" + deviceAddress);
        cancelScan();
        isJLOtaSecondStage(device);
        final Intent intent = new Intent(this, BleDeviceActivity.class);
        intent.putExtra(BleDeviceActivity.DEVICE_NAME, deviceName);
        intent.putExtra(BleDeviceActivity.DEVICE_ADDRESS, deviceAddress);
        startActivity(intent);
    }

    private boolean isAndroid_12() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }
    private void isJLOtaSecondStage( UteScanDevice device) {
        byte[] scanRecord = device.getScanRecord();
        StringBuilder stringBuilder = new StringBuilder(scanRecord.length);
        for (byte byteChar : scanRecord) {
            stringBuilder.append(String.format("%02X ", byteChar));
        }
        if (stringBuilder.toString().contains("55 55 34 12")) {//JL ota 第二阶段
            SPDao.getInstance().setJLOtaSecondStage(true);
            mUteBleClient.setSupportUserIdPair(false);
        } else {
            SPDao.getInstance().setJLOtaSecondStage(false);
        }
    }
}