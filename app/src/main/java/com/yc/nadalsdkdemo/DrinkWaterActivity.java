package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.DrinkWaterRemindInfo;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityDrinkWaterBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;


public class DrinkWaterActivity extends BaseActivity<ActivityDrinkWaterBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setDrinkWaterRemind,R.id.setLunchBreakNoRemind,R.id.setDrinkWaterAndNoRemind
                ,R.id.queryDrinkWaterRemind,R.id.queryLunchBreakNoRemind
        });
        initHandler();
    }

    @Override
    protected ActivityDrinkWaterBinding getViewBinding(LayoutInflater inflater) {
        return ActivityDrinkWaterBinding.inflate(inflater);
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
            case R.id.setDrinkWaterRemind:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_DRINK_WATER_REMIND)) {
                    showToastNoSupport();
                    return;
                }
                DrinkWaterRemindInfo drinkWaterRemindInfo1 = new DrinkWaterRemindInfo();
                drinkWaterRemindInfo1.setRemindSwitch(true);
                drinkWaterRemindInfo1.setFromTimeHour(9);
                drinkWaterRemindInfo1.setFromTimeMinute(19);
                drinkWaterRemindInfo1.setToTimeHour(18);
                drinkWaterRemindInfo1.setToTimeMinute(29);
                drinkWaterRemindInfo1.setRemindInterval(35);
                response = mUteBleConnection.setDrinkWaterRemind(drinkWaterRemindInfo1);
                LogUtils.e("setDrinkWaterRemind response =" + new Gson().toJson(response));
                break;
            case R.id.setLunchBreakNoRemind:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_DRINK_WATER_REMIND)) {
                    showToastNoSupport();
                    return;
                }
                DrinkWaterRemindInfo drinkWaterRemindInfo2 = new DrinkWaterRemindInfo();
                drinkWaterRemindInfo2.setLunchBreakSwitch(true);
                drinkWaterRemindInfo2.setNoRemindFromTimeHour(12);
                drinkWaterRemindInfo2.setNoRemindFromTimeMinute(10);
                drinkWaterRemindInfo2.setNoRemindToTimeHour(14);
                drinkWaterRemindInfo2.setNoRemindToTimeMinute(5);

                response = mUteBleConnection.setLunchBreakNoRemind(drinkWaterRemindInfo2);
                LogUtils.e("setLunchBreakNoRemind response =" + new Gson().toJson(response));
                break;

            case R.id.setDrinkWaterAndNoRemind:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_DRINK_WATER_REMIND)) {
                    showToastNoSupport();
                    return;
                }
                DrinkWaterRemindInfo drinkWaterRemindInfo3 = new DrinkWaterRemindInfo();
                drinkWaterRemindInfo3.setRemindSwitch(true);
                drinkWaterRemindInfo3.setFromTimeHour(9);
                drinkWaterRemindInfo3.setFromTimeMinute(19);
                drinkWaterRemindInfo3.setToTimeHour(18);
                drinkWaterRemindInfo3.setToTimeMinute(29);
                drinkWaterRemindInfo3.setRemindInterval(35);
                drinkWaterRemindInfo3.setLunchBreakSwitch(true);
                drinkWaterRemindInfo3.setNoRemindFromTimeHour(12);
                drinkWaterRemindInfo3.setNoRemindFromTimeMinute(10);
                drinkWaterRemindInfo3.setNoRemindToTimeHour(14);
                drinkWaterRemindInfo3.setNoRemindToTimeMinute(5);
                response = mUteBleConnection.setDrinkWaterAndNoRemind(drinkWaterRemindInfo3);
                LogUtils.e("setDrinkWaterAndNoRemind response =" + new Gson().toJson(response));
                break;
            case R.id.queryDrinkWaterRemind:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_DRINK_WATER_REMIND)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryDrinkWaterRemind();
                LogUtils.e("queryDrinkWaterRemind response =" + new Gson().toJson(response));
                break;
            case R.id.queryLunchBreakNoRemind:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_DRINK_WATER_REMIND)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryLunchBreakNoRemind();
                LogUtils.e("queryLunchBreakNoRemind response =" + new Gson().toJson(response));
                break;
            default:
                break;
        }
    }
}