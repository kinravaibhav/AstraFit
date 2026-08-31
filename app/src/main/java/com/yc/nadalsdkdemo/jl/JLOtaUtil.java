package com.yc.nadalsdkdemo.jl;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothProfile;

import com.jieli.jl_bt_ota.constant.ErrorCode;
import com.jieli.jl_bt_ota.constant.StateCode;
import com.jieli.jl_bt_ota.interfaces.BtEventCallback;
import com.jieli.jl_bt_ota.interfaces.IActionCallback;
import com.jieli.jl_bt_ota.interfaces.IUpgradeCallback;
import com.jieli.jl_bt_ota.model.BluetoothOTAConfigure;
import com.jieli.jl_bt_ota.model.base.BaseError;
import com.jieli.jl_bt_ota.model.response.TargetInfoResponse;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.listener.GattCallbackListener;
import com.yc.nadalsdk.log.LogUtils;

import java.util.UUID;

/**
 * @author jc.huang
 * @date 2023/11/17
 */
public class JLOtaUtil {
    private JlOtaManager mJlOtaManager;
    public static final String  ONLY_WRITE_UUID_JLOTA = "0000ae01-0000-1000-8000-00805f9b34fb";
    public static final String ONLY_READ_UUID_JLOTA = "0000ae02-0000-1000-8000-00805f9b34fb";
    private String mFilePath;
    private JLOTAListener mJLOTAListener;
    public static boolean isJLOtaInit = false;
    public void setJLOTAListener(JLOTAListener listener) {
        mJLOTAListener = listener;
    }

    public JLOtaUtil() {
        isJLOtaInit = true;
        UteBleClient.getUteBleClient().getUteBleConnection().setOnGattCallbackListener(mCharacteristicChangedListener);
        mJlOtaManager = new JlOtaManager();

    }

    public void initOTA(String filePath) {

        LogUtils.e("jlOTA 初始化 OTA");
        mFilePath = filePath;
        BluetoothOTAConfigure bluetoothOption = BluetoothOTAConfigure.createDefault();
        bluetoothOption.setPriority(BluetoothOTAConfigure.PREFER_BLE) //请按照项目需要选择
                .setUseAuthDevice(false) //具体根据固件的配置选择
//                .setUseAuthDevice(!SPDao.getInstance().getJlWatchFaceAuthPass()) //具体根据固件的配置选择
                .setBleIntervalMs(500) //默认是500毫秒
                .setTimeoutMs(3000) //超时时间
                .setMtu(500) //BLE底层通讯MTU值，会影响BLE传输数据的速率。建议用500 或者 270。该MTU值会使OTA库在BLE连接时改变MTU，所以用户SDK需要对此处理。
                .setNeedChangeMtu(false) //不需要调整MTU，建议客户连接时调整好BLE的MTU
                .setUseReconnect(false); //是否自定义回连方式，默认为false，走SDK默认回连方式，客户可以根据需求进行变更
//        bluetoothOption.setFirmwareFilePath(firmwarePath); //设置本地存储OTA文件的路径
//        otaManager.getBluetoothOption().setFirmwareFilePath(firmwarePath);
//        bluetoothOption.setFirmwareFileData(firmwareData);//设置本地存储OTA文件的数据
        mJlOtaManager.configure(bluetoothOption); //设置OTA参数

        mJlOtaManager.registerBluetoothCallback(mBtEventCallback);
    }

    public void OtaFirmware(final String filePath) {
        //1.构建OTAManager对象

        //2.注册事件监听器

        //2.进行OTA升级
        //* 需要先设置升级文件路径 - filePath
        mJlOtaManager.getBluetoothOption().setFirmwareFilePath(filePath);
        //* 进行OTA升级，然后根据回调进行UI更新
        mJlOtaManager.startOTA(new IUpgradeCallback() {
            @Override
            public void onStartOTA() {
                //回调开始OTA
                LogUtils.i("jlOTA 回调开始OTA");
                if (mJLOTAListener != null) {
                    mJLOTAListener.onStartOTA();
                }

            }

            @Override
            public void onNeedReconnect(String addr, boolean isNewReconnectWay) {
                //回调需要回连的设备地址
                LogUtils.i("jlOTA onNeedReconnect addr = " + addr + ",isNewReconnectWay = " + isNewReconnectWay);
                //如果客户设置了BluetoothOTAConfigure#setUseReconnect()为true，则需要在此处回调进行自定义回连设备流程
                if (mJlOtaManager.getBluetoothOption().isUseReconnect()) {
                    //2-1 进行自定义回连流程
                }
                if (mJLOTAListener != null) {
                    mJLOTAListener.onNeedReconnect(addr, isNewReconnectWay);
                }
            }

            @Override
            public void onProgress(int type, float progress) {
                //回调OTA进度
                //type : 0 --- 下载loader  1 --- 升级固件
                LogUtils.i("jlOTA onProgress type = " + type + ",progress = " + progress);
                if (mJLOTAListener != null) {
                    mJLOTAListener.onProgress(type, progress + 0.1f);
                }
            }

            @Override
            public void onStopOTA() {
                //回调OTA升级完成
                LogUtils.i("jlOTA 回调OTA升级完成");
                SPDao.getInstance().setJLOtaSecondStage(false);
                if (mJLOTAListener != null) {
                    mJLOTAListener.onStopOTA();
                }
            }

            @Override
            public void onCancelOTA() {
                //回调OTA升级被取消
                //双备份OTA才允许OTA流程取消
                LogUtils.i("jlOTA 回调OTA升级被取消");
                if (mJLOTAListener != null) {
                    mJLOTAListener.onCancelOTA();
                }
            }

            @Override
            public void onError(BaseError error) {
                //回调OTA升级发生的错误事件
                LogUtils.i("jlOTA 回调OTA升级发生的错误事件 Code = " + error.getCode() + ",errorMessage" + error.getMessage());
                if (mJLOTAListener != null) {
                    mJLOTAListener.onError(error);
                }
            }
        });
        //...

    }

   private final BtEventCallback mBtEventCallback = new BtEventCallback() {
        @Override
        public void onConnection(BluetoothDevice device, int status) {
            //必须等待库回调连接成功才可以开始OTA操作
            LogUtils.i("jlOTA onConnection status = " + status+",isOTA = "+mJlOtaManager.isOTA());
            if (status == StateCode.CONNECTION_OK) {
                if (mJlOtaManager.isOTA()) {
                    return; //如果已经在OTA流程，则不需要处理
                }
                LogUtils.i("jlOTA 开始固件升级 mFilePath = " + mFilePath);
                OtaFirmware(mFilePath);
                //1.可以查询是否需要强制升级
                mJlOtaManager.queryMandatoryUpdate(new IActionCallback<TargetInfoResponse>() {
                    @Override
                    public void onSuccess(TargetInfoResponse deviceInfo) {
                        //TODO:说明设备需要强制升级，请跳转到OTA界面，引导用户升级固件
                        deviceInfo.getVersionCode(); //设备版本号
                        deviceInfo.getVersionName();  //设备版本名
                        deviceInfo.getProjectCode(); //设备产品ID(默认是0，如果设备支持会改变)
                        //需要看固件是否支持
                        deviceInfo.getUid();  //客户ID
                        deviceInfo.getPid();  //产品ID
                        //进行步骤2
                        LogUtils.i("jlOTA queryMandatoryUpdate onSuccess");
                    }

                    @Override
                    public void onError(BaseError baseError) {
                        LogUtils.i("jlOTA queryMandatoryUpdate onError = " + baseError.getMessage());
                        /*
                         *可以不用处理，也可以获取设备信息
                         */
                        if (baseError.getCode() == ErrorCode.ERR_NONE && baseError.getSubCode() == ErrorCode.ERR_NONE) {//没有错误，可以获取设备信息
                            TargetInfoResponse deviceInfo = mJlOtaManager.getDeviceInfo();
                            deviceInfo.getVersionCode(); //设备版本号
                            deviceInfo.getVersionName();  //设备版本名
                            deviceInfo.getProjectCode(); //设备产品ID(默认是0，如果设备支持会改变)
                            //需要看固件是否支持
                            deviceInfo.getUid();  //客户ID
                            deviceInfo.getPid();  //产品ID
                            //进行步骤2
                        }
                    }
                });
            }
        }
    };

    public void OtaFinish() {
        //3.OTA操作完成后，需要注销事件监听器和释放资源
        mJlOtaManager.release();
        UteBleClient.getUteBleClient().getUteBleConnection().isJLUpgrade(false);
    }

    public void myOnBtDeviceConnection(int status) {
        mJlOtaManager.myOnBtDeviceConnection(status);
    }

    public void myOnReceiveDeviceData(byte[] data) {
        mJlOtaManager.myOnReceiveDeviceData(data);
    }

    public GattCallbackListener mCharacteristicChangedListener = new GattCallbackListener() {
        @Override
        public void onConnectionStateChange(int status) {
            LogUtils.i("JLOTA onConnectionStateChange status = " + status);
            myOnBtDeviceConnection(status);

        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic characteristic) {
            final byte[] data = characteristic.getValue();
            if (characteristic.getUuid().equals(UUID.fromString(ONLY_READ_UUID_JLOTA))) {
                myOnReceiveDeviceData(data);
            }

        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic characteristic, int status) {
            LogUtils.i("JLOTA onCharacteristicWrite status = " + status);
            if (ONLY_WRITE_UUID_JLOTA.equals(characteristic.getUuid().toString())) {
                mJlOtaManager.wakeupSendThread();
            }
        }
    };
}
