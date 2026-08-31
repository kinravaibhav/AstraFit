package com.yc.nadalsdkdemo;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.MorningNewsContentSwitch;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityMorningNewsBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class MorningNewsActivity extends BaseActivity<ActivityMorningNewsBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setMorningNewsEnable, R.id.queryMorningNewsEnable, R.id.setMorningNewsContentSwitch, R.id.queryMorningNewsContentSwitch});
        initHandler();
    }

    @Override
    protected ActivityMorningNewsBinding getViewBinding(LayoutInflater inflater) {
        return ActivityMorningNewsBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        if (!mUteBleClient.isConnected()) {
            ToastUtil.showToast("Please connect the device first");
            return;
        }
        childHandler.sendEmptyMessage(v.getId());
    }

    private Handler childHandler;

    private void initHandler() {
        HandlerThread handlerThread = new HandlerThread("HandlerThread");
        handlerThread.start();
        childHandler = new Handler(handlerThread.getLooper()) {
            public void handleMessage(Message msg) {
                callInterface(msg.what);
            }
        };
    }

    public void callInterface(int what) {
        Response<?> response;
        switch (what) {

            case R.id.setMorningNewsEnable:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MORNING_NEWS)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.setMorningNewsEnable(false);
                LogUtils.e("setMorningNewsEnable response =" + new Gson().toJson(response));
                break;
            case R.id.queryMorningNewsEnable:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MORNING_NEWS)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryMorningNewsEnable();
                LogUtils.e("queryMorningNewsEnable response =" + new Gson().toJson(response));

                break;
            case R.id.setMorningNewsContentSwitch:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MORNING_NEWS)) {
                    showToastNoSupport();
                    return;
                }
                MorningNewsContentSwitch content = new MorningNewsContentSwitch();
                content.setBatteryEnable(true);
                content.setSleepEnable(false);
                content.setStepEnable(true);
                content.setYesterdayActivityEnable(false);
                content.setMenstrualEnable(true);
                content.setScheduleEnable(true);
                response = mUteBleConnection.setMorningNewsContentSwitch(content);
                LogUtils.e("setMorningNewsContentSwitch response =" + new Gson().toJson(response));

                break;
            case R.id.queryMorningNewsContentSwitch:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MORNING_NEWS)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryMorningNewsContentSwitch();
                LogUtils.e("queryMorningNewsContentSwitch response =" + new Gson().toJson(response));
                break;


            default:
                break;

        }
    }


}