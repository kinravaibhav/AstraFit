package com.yc.nadalsdkdemo.utils;


import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadset;
import android.bluetooth.BluetoothProfile;
import android.content.Context;


import com.yc.nadalsdk.log.LogUtils;

import java.lang.reflect.Method;

/**
 * 一键连接流程
 * 1、连上ble 4.0
 * 2、查询bt3.0状态
 * 3、搜索BT3.0
 * 4、发起配对bt3.0 createBond
 * 5、连接Headset  connectBondDeviceHeadset
 * 6、连接A2dp  connectBondDeviceA2dp
 *
 * 一键解绑流程：
 * 1、先断开耳机（Headset）disconnectBondDeviceHeadset；
 * 2、再断开音频（A2dp）disconnectBondDeviceA2dp；
 * 3、收到A2dp断连广播后，发送关闭BT3.0
 * 4、收到回调后断开BLE4.0
 * 5、removeband
 */
public class BT3DeviceUtils {
    private static BT3DeviceUtils instance = null;
    private Context mContext;

    public static BT3DeviceUtils getInstance(Context context) {
        if (instance == null) {
            instance = new BT3DeviceUtils(context);
        }
        return instance;
    }

    private BT3DeviceUtils(Context context) {
        mContext = context;
    }

    /**
     * 发起配对
     * @param device
     * @param a 请赋值1  即BluetoothDevice.TRANSPORT_BREDR;
     * @return
     * @throws Exception
     */
    public boolean createBond(BluetoothDevice device, int a) throws Exception {
        Class btClass = device.getClass();

        Method createBondMethod = btClass.getMethod("createBond", int.class);
        Boolean returnValue = (Boolean) createBondMethod.invoke(device, a);
        return returnValue.booleanValue();
    }

    /**
     * 解除配对
     * @param device
     * @return
     * @throws Exception
     */
    public boolean removeBond(BluetoothDevice device) throws Exception {
        Class<?> btClass = device.getClass();
        Method removeBondMethod = btClass.getMethod("removeBond");
        Boolean returnValue = (Boolean) removeBondMethod.invoke(device);
        return returnValue.booleanValue();
    }

    /**
     * 获取BluetoothHeadset对象并连接DeviceHeadset
     * @param device
     * @param bluetoothAdapter
     */
    public void connectBondDeviceHeadset(BluetoothDevice device, BluetoothAdapter bluetoothAdapter) {
        bluetoothAdapter.getProfileProxy(mContext, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                BluetoothHeadset mHeadsetService = (BluetoothHeadset) proxy;
                boolean isConnect2 = connectBondDeviceHeadset(device, mHeadsetService);
                LogUtils.i("BT 3.0 连接结果 HEADSET=" + isConnect2);
            }

            @Override
            public void onServiceDisconnected(int profile) {
            }
        }, BluetoothProfile.HEADSET);
    }

    /**
     * 连接DeviceHeadset
     * @param device
     * @param bluetoothHeadset
     * @return
     */
    private boolean connectBondDeviceHeadset(BluetoothDevice device, BluetoothHeadset bluetoothHeadset) {
        setPriority(bluetoothHeadset, device, 100); //设置priority
        try {
            bluetoothHeadset.getClass().getMethod("connect", BluetoothDevice.class).invoke(bluetoothHeadset, device);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取BluetoothHeadset对象并断开连接DeviceHeadset
     * @param device
     * @param bluetoothAdapter
     */
    public void disconnectBondDeviceHeadset(BluetoothDevice device, BluetoothAdapter bluetoothAdapter) {
        bluetoothAdapter.getProfileProxy(mContext, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                BluetoothHeadset bluetoothHeadset = (BluetoothHeadset) proxy;
                int state = bluetoothHeadset.getConnectionState(device);//android 12 need BLUETOOTH_CONNECT permision
                LogUtils.i("连接状态 Headset =" + state);
                if (state == BluetoothHeadset.STATE_CONNECTED) {
                    disconnectBondDeviceHeadset(device, bluetoothHeadset);
                }

            }

            @Override
            public void onServiceDisconnected(int profile) {
            }
        }, BluetoothProfile.HEADSET);
    }

    /**
     * 断开连接BluetoothHeadset
     * @param device
     * @param bluetoothHeadset
     */
    private void disconnectBondDeviceHeadset(BluetoothDevice device, BluetoothHeadset bluetoothHeadset) {
        try {
            bluetoothHeadset.getClass().getMethod("disconnect", BluetoothDevice.class).invoke(bluetoothHeadset, device);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 获取BluetoothA2dp对象并连接BluetoothA2dp
     * @param device
     * @param bluetoothAdapter
     */
    public void connectBondDeviceA2dp(BluetoothDevice device, BluetoothAdapter bluetoothAdapter) {
        bluetoothAdapter.getProfileProxy(mContext, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                BluetoothA2dp mA2dpService = (BluetoothA2dp) proxy;
                boolean isConnect = connectBondDeviceA2dp(device, mA2dpService);
                LogUtils.i("BT 3.0 连接结果 A2DP=" + isConnect);
            }

            @Override
            public void onServiceDisconnected(int profile) {
            }
        }, BluetoothProfile.A2DP);
    }

    /**
     * 连接BluetoothA2dp
     * @param device
     * @param bluetoothA2dp
     * @return
     */
    private boolean connectBondDeviceA2dp(BluetoothDevice device, BluetoothA2dp bluetoothA2dp) {
        setPriority(bluetoothA2dp, device, 100); //设置priority
        try {
            bluetoothA2dp.getClass().getMethod("connect", BluetoothDevice.class)
                    .invoke(bluetoothA2dp, device);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取BluetoothA2dp对象并断开连接BluetoothA2dp
     * @param device
     * @param bluetoothAdapter
     */
    public void disconnectBondDeviceA2dp(BluetoothDevice device, BluetoothAdapter bluetoothAdapter) {
        bluetoothAdapter.getProfileProxy(mContext, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                BluetoothA2dp bluetoothA2dp = (BluetoothA2dp) proxy;
                int state = bluetoothA2dp.getConnectionState(device);//android 12 need BLUETOOTH_CONNECT permision
                LogUtils.i("连接状态 Headset =" + state);
                if (state == BluetoothA2dp.STATE_CONNECTED) {
                    disconnectBondDeviceA2dp(device, bluetoothA2dp);
                }
            }

            @Override
            public void onServiceDisconnected(int profile) {
            }
        }, BluetoothProfile.A2DP);
    }

    /**
     * 断开连接BluetoothA2dp
     * @param device
     * @param bluetoothA2dp
     */
    private void disconnectBondDeviceA2dp(BluetoothDevice device, BluetoothA2dp bluetoothA2dp) {
        setPriority(bluetoothA2dp, device, 100); //设置priority
        try {
            bluetoothA2dp.getClass().getMethod("disconnect", BluetoothDevice.class).invoke(bluetoothA2dp, device);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setPriority(BluetoothA2dp mA2dpService, BluetoothDevice device, int priority) {
        if (mA2dpService == null) return;
        try {//通过反射获取BluetoothA2dp中setPriority方法（hide的），设置优先级
            Method connectMethod = BluetoothA2dp.class.getMethod("setPriority",
                    BluetoothDevice.class, int.class);
            connectMethod.setAccessible(true);
            connectMethod.invoke(mA2dpService, device, priority);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setPriority(BluetoothHeadset mHeadsetService, BluetoothDevice device, int priority) {
        if (mHeadsetService == null) return;
        try {//通过反射获取BluetoothA2dp中setPriority方法（hide的），设置优先级
            Method connectMethod = BluetoothHeadset.class.getMethod("setPriority",
                    BluetoothDevice.class, int.class);
            connectMethod.setAccessible(true);
            connectMethod.invoke(mHeadsetService, device, priority);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
