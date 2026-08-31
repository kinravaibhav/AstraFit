package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.TemperatureParams;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityTemperatureModuleBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class TemperatureModuleActivity extends BaseActivity<ActivityTemperatureModuleBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.queryTemperatureParams, R.id.setTemperatureParams, R.id.startTemperatureTest, R.id.syncTemperatureHistoryData});
        initHandler();
    }

    @Override
    protected ActivityTemperatureModuleBinding getViewBinding(LayoutInflater inflater) {
        return ActivityTemperatureModuleBinding.inflate(inflater);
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

            case R.id.queryTemperatureParams: {
                response = mUteBleConnection.queryTemperatureParams();
                LogUtils.e("queryTemperatureParams response =" + new Gson().toJson(response));
            }
            break;

            case R.id.setTemperatureParams: {
                TemperatureParams params = new TemperatureParams();
                params.setAutoTestEnable(true);
                params.setAutoTestInterval(20);
                params.setScheduledTestEnable(false);
                params.setStartTime(495);//08:15 =8*60+15 = 495;
                params.setEndTime(1095);//18:15 =18*60+15 = 495;
                params.setTemperatureAlertEnable(false);
                params.setLowTemperatureValue(35.6f);
                params.setHighTemperatureValue(38.5f);
                response = mUteBleConnection.setTemperatureParams(params);
                LogUtils.e("setTemperatureParams response =" + new Gson().toJson(response));
            }
            break;
            case R.id.startTemperatureTest: {
                response = mUteBleConnection.startTemperatureTest();
                LogUtils.e("startTemperatureTest response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncTemperatureHistoryData: {
                response = mUteBleConnection.syncTemperatureHistoryData();
                LogUtils.e("syncTemperatureHistoryData response =" + new Gson().toJson(response));
            }
            break;


            default:
                break;

        }
    }
}