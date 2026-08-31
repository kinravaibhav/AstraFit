package com.yc.nadalsdkdemo.actota;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;

import com.actions.aticonsota.OTAManager;
import com.actions.aticonsota.OtaStatus;
import com.actions.ibluz.device.bluzdevice.BluzDeviceBle;
import com.actions.ibluz.factory.BluzDeviceFactory;
import com.actions.ibluz.factory.IBluzDevice;
import com.actions.ibluz.util.RemoteStatus;
import com.yc.nadalsdk.bean.DeviceInfo;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.GattCallbackListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdkdemo.MyApplication;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import androidx.annotation.NonNull;

import static com.actions.aticonsota.OtaStatus.STATE_IDLE;
import static com.actions.aticonsota.OtaStatus.STATE_TRANSFERRING;
import static com.actions.ibluz.factory.BluzDeviceFactory.KeyUUIDS.keyReadCharacteristicUUID;
import static com.actions.ibluz.factory.BluzDeviceFactory.KeyUUIDS.keyServiceUUID;
import static com.actions.ibluz.factory.BluzDeviceFactory.KeyUUIDS.keyWriteCharacteristicUUID;

/**
 * 炬芯平台OTA工具类
 */
public class ActsOtaUtil {
    private String TAG = "ActsOtaUtil---";
    private static final String BLE_UUID_SERVICE = "e49a25f8-f69a-11e8-8eb2-f2801f1b9fd1";
    private static final String BLE_UUID_SERVICE_WRITE = "e49a25e0-f69a-11e8-8eb2-f2801f1b9fd1";
    private static final String BLE_UUID_SERVICE_READ = "e49a28e1-f69a-11e8-8eb2-f2801f1b9fd1";
    private static UUID CLIENT_CHARACTERISTIC_CONFIGURATION = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    public static final int OTA_STATE_UNKNOWN = 0;
    public static final int OTA_STATE_IDLE = 1;
    public static final int OTA_STATE_PREPARING = 2;
    public static final int OTA_STATE_PREPARED = 3;
    public static final int OTA_STATE_TRANSFERRING = 4;
    public static final int OTA_STATE_TRANSFERRED = 5;
    private IBluzDevice mBluzConnector;
    private OTAManager mOTAManager;
    private OtaStatus mOTAStatus = STATE_IDLE;

    private Context mContext;
    private static ActsOtaUtil instance;
    private String filePath;

    private static boolean isUpgrading = false;
    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    private static final int RELEASE_OTA_MSG = 1;
    private static final int PREPARE_MSG = 2;
    private static final int ON_OTA_STATE_MSG = 3;
    private static final int ON_OTA_PROGRESS_MSG = 4;
    private static final int ON_OTA_ERROR_MSG = 5;
    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case RELEASE_OTA_MSG:
                    LogUtils.i(TAG, "升级成功，关闭通知，releaseOTA");
                    ((BluzDeviceBle) mBluzConnector).closeNotify();
                    releaseOTA();
                    break;
                case PREPARE_MSG:
                    prepare();
                    break;
                case ON_OTA_STATE_MSG:
                    if (mBleOTAListener != null) {
                        mBleOTAListener.onOtaStatus(msg.arg1);
                    }
                    break;
                case ON_OTA_PROGRESS_MSG:
                    if (mBleOTAListener != null) {
                        mBleOTAListener.onOTAProgress(msg.arg1);
                    }
                    break;
                case ON_OTA_ERROR_MSG:
                    if (mBleOTAListener != null) {
                        mBleOTAListener.onOTAError(msg.arg1, (String) msg.obj);
                    }
                    break;
            }
        }
    };

    public static synchronized ActsOtaUtil getInstance(Context context) {
        if (instance == null) {
            if (context == null) {
                LogUtils.i("The provided context must not be null!");
            } else {
                instance = new ActsOtaUtil(context);
            }

        }
        return instance;
    }

    private ActsOtaUtil(Context context) {
        this.mContext = context;
        LogUtils.i(TAG, "升级工具初始化");
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
    }

    private BleOTAListener mBleOTAListener;

    public void startOTA(String file, BleOTAListener listener) {
        String filePath = null;
        if (file != null) {
            if (file.contains(".zip")) {
                LogUtils.i(TAG, "传入文件为ZIP格式");
                int deviceVer = getDeviceInfo();
                filePath = doZip(file, deviceVer);
            } else {
                filePath = file;
            }
            LogUtils.i(TAG, "开始升级 mOTAStatus filePath=" + filePath);
        }
        mBleOTAListener = listener;
        startOTA(file);
    }

    private void startOTA(String path) {
        LogUtils.i(TAG, "开始升级 mOTAStatus=" + mOTAStatus);
        filePath = path;
        if (TextUtils.isEmpty(filePath)) {
            LogUtils.i(TAG, "文件路径为空，返回失败");
            onFail(6, 0, "文件路径为空");
            return;
        }
        LogUtils.i(TAG, "开始升级 filePath=" + filePath);
        mOTAStatus = STATE_IDLE;
        LogUtils.i(TAG, "开始升级");
        initBluzDevice();
        Thread connectThread = new Thread() {
            @Override
            public void run() {
                super.run();
                connectService();
            }
        };
        connectThread.start();
    }

    @SuppressLint("MissingPermission")
    private void connectService() {
        BluetoothGatt mGatt = UteBleClient.getUteBleClient().getBluetoothGatt();
        LogUtils.i(TAG, "connectService mGatt=" + mGatt);
        LogUtils.i(TAG, "connectService mGatt.getServices=" + mGatt.getServices());
        HashMap<String, UUID> uuids = new HashMap<>();
        mUteBleConnection.setOnGattCallbackListener(mCharacteristicChangedListener);
        uuids.put(keyServiceUUID, UUID.fromString(BLE_UUID_SERVICE));
        uuids.put(keyReadCharacteristicUUID, UUID.fromString(BLE_UUID_SERVICE_READ));
        uuids.put(keyWriteCharacteristicUUID, UUID.fromString(BLE_UUID_SERVICE_WRITE));
        mBluzConnector.connectServiceAndCharacteristic(uuids, mGatt, mOnServiceConnectListener);
    }

    public void cancelOTA() {
        if (mOTAStatus == STATE_TRANSFERRING) {
            LogUtils.i(TAG, "取消升级");
            releaseOTA();
        }
    }

    //释放SDK资源，保证连接断开
    private void releaseOTA() {
        LogUtils.i(TAG, "releaseOTA");
        if (mOTAManager != null) {
            mOTAManager.release();
            mOTAManager = null;
        }

        if (mBluzConnector != null) {
            mBluzConnector = null;
        }
        mOTAStatus = STATE_IDLE;
        isUpgrading = false;
        mUteBleConnection.setOnGattCallbackListener(null);
//        instance = null;
    }

    private void initBluzDevice() {
        if (mBluzConnector != null) {
            mBluzConnector.release();
        }
        if (mOTAManager != null) {
            mOTAManager.cancel();
            mOTAManager.release();
        }

        mBluzConnector = BluzDeviceFactory.getDevice(mContext, BluzDeviceFactory.ConnectionType.BLE);

        mBluzConnector.setAutoConnectDataChanel(false);
        mOTAManager = new OTAManager(mContext, mBluzConnector.getIO());
        mOTAManager.setOTAListener(mOTAListener);
    }

    //准备
    private void prepare() {
        if (mOTAStatus == STATE_IDLE) {
            LogUtils.i(TAG, "Prepare path=" + filePath);
            if (filePath.length() == 0) {
                LogUtils.i(TAG, "请先设置OTA文件，再开始！");
                return;
            }
            boolean readFile = mOTAManager.setOTAFile(filePath);
            LogUtils.i(TAG, "Prepare readFile=" + readFile);
            if (!readFile) {
                LogUtils.i(TAG, "无法读取OTA文件！");
            }
            mOTAManager.prepare();
        } else {
            LogUtils.i(TAG, "状态异常，请稍后！");

        }
    }

    private void upgrade() {
        if (mOTAManager != null) {
            mOTAManager.upgrade();
        }
    }

    private void onFail(int where, int errCode, String errMsg) {
        LogUtils.e(TAG, "onFail " + where + "," + mBleOTAListener);
        Message message = new Message();
        message.what = ON_OTA_ERROR_MSG;
        message.arg1 = errCode;
        message.obj = errMsg;
        mHandler.sendMessage(message);
    }


    private final OTAManager.OTAListener mOTAListener = new OTAManager.OTAListener() {

        @Override
        public void onStatus(OtaStatus state) {
            LogUtils.i(TAG, "OTAListener-- onStatus= " + state);
            mOTAStatus = state;
            int mState = OTA_STATE_UNKNOWN;
            switch (state) {
                case STATE_IDLE:
                    LogUtils.i(TAG, "OTA status---待机");
                    mState = OTA_STATE_IDLE;
                    break;
                case STATE_PREPARED:
                    LogUtils.i(TAG, "OTA status---已准备完成,可以升级");
                    mState = OTA_STATE_PREPARED;
                    isUpgrading = true;
                    mHandler.postDelayed(() -> {
                        upgrade();
                    }, 1000);
                    break;
                case STATE_PREPARING:
                    LogUtils.i(TAG, "OTA status---准备中");
                    mState = OTA_STATE_PREPARING;
                    break;
                case STATE_TRANSFERRING:
                    LogUtils.i(TAG, "OTA status---升级中");
                    mState = OTA_STATE_TRANSFERRING;
                    break;
                case STATE_UNKNOWN:
                    LogUtils.i(TAG, "OTA status---未知");
                    mState = OTA_STATE_UNKNOWN;
                    onFail(1, 0, "UNKNOWN");
                    releaseOTA();
                    break;
                case STATE_TRANSFERRED:
                    LogUtils.i(TAG, "OTA status---升级完成");
                    mState = OTA_STATE_TRANSFERRED;
                    mHandler.sendEmptyMessageDelayed(RELEASE_OTA_MSG, 200);
                    break;
                default:
                    break;
            }
            Message message = new Message();
            message.what = ON_OTA_STATE_MSG;
            message.arg1 = mState;
            mHandler.sendMessage(message);
        }

        @Override
        public void onAudioDataReceived(int psn, int len, byte[] data) {
//             LogUtils.i(TAG, "OTAListener-- onAudioDataReceived: " + psn + ", " + len + ", " + Utils.hexBuffer2String(data));
        }


        @Override
        public void onRemoteStatusReceived(RemoteStatus status) {
            LogUtils.i(TAG, "OTAListener-- onRemoteStatusReceived status" + status);
        }

        @Override
        public void onProgress(int progress, int total) {
            int pro = (int) (((double) progress / total) * 100);
            float prof = (float) progress / total;
            if (prof >= 0.999f) {
                progress = total;
                pro = 100;
            }
            LogUtils.i(TAG, "OTAListener-- onProgress progress=" + progress + ",total=" + total + "，百分之" + pro + ",prof=" + prof);
            if (total > 0) {
                Message message = new Message();
                message.what = ON_OTA_PROGRESS_MSG;
                message.arg1 = pro;
                mHandler.sendMessage(message);
            }
        }

        @Override
        public void onError(int errorCode, String errorMsg) {
            LogUtils.i(TAG, "OTAListener-- onError errorCode" + errorCode + ",errorMsg=" + errorMsg);
            releaseOTA();
            onFail(2, errorCode, errorMsg);
        }

        @Override
        public void onWriteBytes(int count) {
//            LogUtils.debug(TAG, "OTAListener-- onWriteBytes count" + count);
        }
    };

    private final IBluzDevice.OnServiceConnectListener mOnServiceConnectListener = new IBluzDevice.OnServiceConnectListener() {
        @Override
        public void onServiceConnected() {
            LogUtils.i(TAG, "OTA SDK 设置通知成功 onServiceConnected. mtu=" + SPUtil.getInstance().getPhoneMtu());
            mBluzConnector.setMtu(SPUtil.getInstance().getPhoneMtu());
            mHandler.sendEmptyMessageDelayed(PREPARE_MSG, 1500);
        }

        @Override
        public void onServiceConnectFail() {
            LogUtils.i(TAG, "OTA SDK 设置通知失败 onServiceConnectFail");
            if (mOTAManager != null) {
                mOTAManager.release();
                mOTAManager = null;
            }
            mOTAStatus = STATE_IDLE;
            releaseOTA();
            onFail(3, 0, "onServiceConnectFail");
        }
    };

    public GattCallbackListener mCharacteristicChangedListener = new GattCallbackListener() {
        @Override
        public void onConnectionStateChange(int status) {

        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic characteristic) {
            if (mBluzConnector != null && characteristic.getUuid().equals(UUID.fromString(BLE_UUID_SERVICE_READ))) {
                mBluzConnector.readIndicator(characteristic);
            }
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic characteristic, int status) {
//            LogUtils.debug(TAG, "OTA onCharacteristicWrite status = " + status);
            if (mBluzConnector != null) {
                mBluzConnector.onWrite(bluetoothGatt, characteristic, status);
            }
        }
    };

    public void registerBroadcastReceiver() {
        LogUtils.i(TAG, "注册广播" + mReceiver);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        mContext.registerReceiver(mReceiver, intentFilter);
    }

    public void unregisterBroadcastReceiver() {
        LogUtils.i(TAG, "注销广播 " + mReceiver);
        try {
            if (mReceiver != null) {
                mContext.unregisterReceiver(mReceiver);
            }
        } catch (Exception e) {
            LogUtils.e(TAG, "注销广播 e=" + e);
        }
    }

    private BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            LogUtils.i(TAG, "action =" + action);
            if (action.equals(BluetoothAdapter.ACTION_STATE_CHANGED)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                LogUtils.i(TAG, "state =" + state);
                switch (state) {
                    case BluetoothAdapter.STATE_OFF:
                        releaseOTA();
                        onFail(4, 0, "Bluetooth OFF");
                        break;
                    case BluetoothAdapter.STATE_TURNING_OFF:
                    case BluetoothAdapter.STATE_ON:
                    case BluetoothAdapter.STATE_TURNING_ON:
                        break;
                }
            }

        }
    };


    private String doZip(String file, int deviceVer) {
        String filePath = "";
        String outPath = mContext.getExternalCacheDir() + "/OtaZipPath";
        try {
            List<File> fileList = ZipUtils.UnZipFolder(file, outPath);
            for (File file1 : fileList) {
                LogUtils.i(TAG, "file1 :" + file1);
                if (file1.getAbsolutePath().contains(".txt")) {
                    InputStream inputStream = new FileInputStream(file1);
                    String txt = ZipUtils.readTextFromSDcard(inputStream);
//                    LogUtils.i(TAG, "txt :" + txt);
                    JSONObject jsonObject = new JSONObject(txt);
//                    LogUtils.i(TAG, "jsonObject :" + jsonObject);
                    String stepsStr = jsonObject.getString("steps");
//                    LogUtils.i(TAG, "stepsStr :" + stepsStr);
                    JSONArray stepsAar = new JSONArray(stepsStr);
//                    LogUtils.i(TAG, "stepsAar :" + stepsAar);
                    for (int i = 0; i < stepsAar.length(); i++) {
                        String dataArr = stepsAar.get(i).toString();
                        JSONObject objData = new JSONObject(dataArr);
                        String flS = objData.getString("fileslist");
                        JSONArray flSAar = new JSONArray(flS);
//                        LogUtils.i(TAG, "flSAar :" + flSAar);
                        for (int j = 0; j < flSAar.length(); j++) {
                            String fileInfo = flSAar.get(j).toString();
                            JSONObject infoObj = new JSONObject(fileInfo);
                            String path = infoObj.getString("path");
                            int MAX = Integer.parseInt(infoObj.getString("maxVersion"));
                            int MIN = Integer.parseInt(infoObj.getString("minVersion"));
                            LogUtils.i(TAG, "MAX =" + MAX + ",MIN=" + MIN + ",deviceVer=" + deviceVer);

                            if (deviceVer >= MIN && deviceVer <= MAX) {
                                filePath = outPath + "/" + path;
//                                LogUtils.e(TAG, "filePath =" + filePath);
                                break;
                            }
                        }
                    }

                }
            }
        } catch (Exception e) {
            LogUtils.e(TAG, "file_sel e:" + e);
        }

        return filePath;
    }

    private int getDeviceInfo() {
        Response<DeviceInfo> response = MyApplication.getBleClient().getUteBleConnection().getDeviceInfo(null);
        int ver = 0;
        if (response.isSuccess()) {
            DeviceInfo info = response.getData();
            String version = info.getSystemVersion();
            try {
                ver = Integer.valueOf(version.substring(version.length() - 6, version.length()));
            } catch (Exception e) {

            }
            LogUtils.i(TAG, "当前已连接设备的版本号=" + ver);
        }
        return ver;
    }


}
