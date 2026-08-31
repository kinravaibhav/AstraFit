package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.AutoBloodSugar;
import com.yc.nadalsdk.bean.AutoBloodSugarInterval;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.bean.BloodSugarUnit;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityBloodSugareBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class BloodSugarActivity extends BaseActivity<ActivityBloodSugareBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setBloodSugarUnit, R.id.queryBloodSugarUnit, R.id.setBloodSugarAutoTestEnable,
                R.id.queryBloodSugarAutoTestEnable, R.id.setBloodSugarTimedTestInterval, R.id.queryBloodSugarTimedTestInterval});
        initHandler();
    }

    @Override
    protected ActivityBloodSugareBinding getViewBinding(LayoutInflater inflater) {
        return ActivityBloodSugareBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        if (!mUteBleClient.isConnected()) {
            ToastUtil.showToast("Please connect the device first");
            return;
        }
        if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_BLOOD_SUGAR)) {
            showToastNoSupport();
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
            case R.id.setBloodSugarUnit:
                response = mUteBleConnection.setBloodSugarUnit(new BloodSugarUnit(BloodSugarUnit.BS_UNIT_MG));
                LogUtils.e("setBloodSugarUnit response =" + new Gson().toJson(response));
                break;
            case R.id.queryBloodSugarUnit:
                response = mUteBleConnection.queryBloodSugarUnit();
                LogUtils.e("queryBloodSugarUnit response =" + new Gson().toJson(response));
                break;
                case R.id.setBloodSugarAutoTestEnable:
                response = mUteBleConnection.setBloodSugarAutoTestEnable(new AutoBloodSugar(true));
                LogUtils.e("setBloodSugarAutoTestEnable response =" + new Gson().toJson(response));
                break;
            case R.id.queryBloodSugarAutoTestEnable:
                response = mUteBleConnection.queryBloodSugarAutoTestEnable();
                LogUtils.e("queryBloodSugarAutoTestEnable response =" + new Gson().toJson(response));
                break;
            case R.id.setBloodSugarTimedTestInterval:
                response = mUteBleConnection.setBloodSugarTimedTestInterval(new AutoBloodSugarInterval(10));
                LogUtils.e("setBloodSugarTimedTestInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryBloodSugarTimedTestInterval:
                response = mUteBleConnection.queryBloodSugarTimedTestInterval();
                LogUtils.e("queryBloodSugarTimedTestInterval response =" + new Gson().toJson(response));
                break;
            default:
                break;

        }
    }

}