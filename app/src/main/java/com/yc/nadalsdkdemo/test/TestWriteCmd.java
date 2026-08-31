package com.yc.nadalsdkdemo.test;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.BatteryInfo;
import com.yc.nadalsdk.bean.DeviceInfoRequest;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.TimeClock;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.MyApplication;

public class TestWriteCmd {
    private static TestWriteCmd instance = null;
    private Handler childHandler;
    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private final int WRITE_CMD_MSG = 1;

    public static synchronized TestWriteCmd getInstance() {
        if (instance == null) {
            instance = new TestWriteCmd();
        }
        return instance;
    }

    public TestWriteCmd() {
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
//        mUteBleConnection.setDelayCallBack(true,1000);
        initHandler();
    }

    int times =0;
    int times2 =0;
    private void sendCmdToBle() {

        DeviceInfoRequest info = new DeviceInfoRequest();
        info.setAddress(true);
        info.setDeviceBtModel(true);
        info.setDeviceVersionType(true);
        mUteBleConnection.getDeviceInfo(info);
        times =0;
        for (times = 1; times < 100; times++) {
            LogUtils.e("我的 11111111");

            Response<BatteryInfo> response = mUteBleConnection.getBatteryInfo();
            LogUtils.e("getBatteryInfo  response = " + new Gson().toJson(response));

            BatteryInfo mBatteryInfo =   response.getData();

            LogUtils.e("getBatteryInfo  mBatteryInfo = " + new Gson().toJson(mBatteryInfo));

            LogUtils.e("我的 22222222");
            Response<?> response2 = mUteBleConnection.getTimeClock();
            LogUtils.e("getTimeClock  response2 = " + new Gson().toJson(response2));
            TimeClock mTimeClock = (TimeClock) response2.getData();
            LogUtils.e("getTimeClock  mTimeClock = " + new Gson().toJson(mTimeClock));
        }




    }
    public void callInterface() {
        childHandler.sendEmptyMessage(WRITE_CMD_MSG);

    }

    private void initHandler() {
        HandlerThread handlerThread = new HandlerThread("HandlerThread");
        handlerThread.start();
        childHandler = new Handler(handlerThread.getLooper()) {
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case WRITE_CMD_MSG:
                        LogUtils.e("222222222");
                        sendCmdToBle();
                        break;
                }
            }

        };
    }


}
