package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.MenstrualBloodBean;
import com.yc.nadalsdk.bean.MenstrualCapability;
import com.yc.nadalsdk.bean.MenstrualCycleData;
import com.yc.nadalsdk.bean.MenstrualNotify;
import com.yc.nadalsdk.bean.Notify;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.ble.open.UteBleDevice;
import com.yc.nadalsdk.constants.NotifyType;
import com.yc.nadalsdk.listener.DeviceNotifyListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.CalendarUtils;
import com.yc.nadalsdk.watchface.bean.SingleFileRequired;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityMenstrualBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;

public class MenstrualActivity extends BaseActivity<ActivityMenstrualBinding> {

    private String TAG = "MenstrualActivity--";
    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setMenstrualNotifyAbility, R.id.setAppMenstrualModifyTime, R.id.setMenstrualCycleData,
                R.id.notifyDeviceUpdateMenstrualDataBle, R.id.setAppMenstrualCapability, R.id.setMenstrualFrameData,
                R.id.getMenstrualFrameData, R.id.queryMenstrualNotifyAbility, R.id.queryMenstrualCycleData,
                R.id.queryMenstrualBloodData, R.id.setMenstrualBloodData});
        initHandler();
        setListener();
    }

    @Override
    protected ActivityMenstrualBinding getViewBinding(LayoutInflater inflater) {
        return ActivityMenstrualBinding.inflate(inflater);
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
            case R.id.setMenstrualNotifyAbility:
                List<MenstrualNotify> list = new ArrayList<>();
                MenstrualNotify menstrualNotify = new MenstrualNotify(MenstrualNotify.ACTIVATION_SWITCH, false);
                list.add(menstrualNotify);
                menstrualNotify = new MenstrualNotify(MenstrualNotify.NOTIFY_ON_MENSTRUAL_START, true);
                list.add(menstrualNotify);
                menstrualNotify = new MenstrualNotify(MenstrualNotify.NOTIFY_ON_MENSTRUAL_END, true);
                list.add(menstrualNotify);
                menstrualNotify = new MenstrualNotify(MenstrualNotify.NOTIFY_ON_EASY_TO_PREGNANT_START, true);
                list.add(menstrualNotify);
                menstrualNotify = new MenstrualNotify(MenstrualNotify.NOTIFY_ON_EASY_TO_PREGNANT_END, true);
                list.add(menstrualNotify);
                LogUtils.e("setMenstrualNotifyAbility list =" + new Gson().toJson(list));
                response = mUteBleConnection.setMenstrualNotifyAbility(list);
                LogUtils.e("setMenstrualNotifyAbility response =" + new Gson().toJson(response));
                break;
            case R.id.setAppMenstrualModifyTime:
                int modifyTime = (int) (System.currentTimeMillis() / 1000);
                response = mUteBleConnection.setAppMenstrualModifyTime(modifyTime);
                LogUtils.e("setAppMenstrualModifyTime response =" + new Gson().toJson(response));
                break;
            case R.id.setMenstrualCycleData: {
//                int timeMillis = (int) (System.currentTimeMillis() / 1000);
                String calendar = CalendarUtils.getCalendar(0);
                int timeMillis = (int) (CalendarUtils.dateToStamp(calendar) / 1000);
                MenstrualCycleData menstrualCycleData = new MenstrualCycleData();

                int duration = 5;
                int period = 28;
                menstrualCycleData.setHistoryCycleSize(1);
                menstrualCycleData.setFutureCycleSize(1);
                menstrualCycleData.setModifyTime(timeMillis);
                menstrualCycleData.setManualMenstrualDays(duration);
                menstrualCycleData.setManualCycleDays(period);

                List<MenstrualCycleData.MenstrualData> menstrualDataList = new ArrayList<>();
                MenstrualCycleData.MenstrualData menstrualData = new MenstrualCycleData.MenstrualData();

                menstrualData.setMenstrualStartTime(timeMillis);
                menstrualData.setMenstrualEndTime(timeMillis + duration * 60 * 60 * 24 - 1);
                menstrualData.setEasyToPregnantStartTime(timeMillis + (period - 14 - 5) * 60 * 60 * 24);
                menstrualData.setEasyToPregnantEndTime(timeMillis + (period - 14 + 4) * 60 * 60 * 24 - 1);
                menstrualData.setCycleDays(period);
                menstrualData.setIsManual(true);
                menstrualDataList.add(menstrualData);

                menstrualCycleData.setMenstrualDataList(menstrualDataList);
                LogUtils.e("setMenstrualCycleData menstrualCycleData =" + new Gson().toJson(menstrualCycleData));
                response = mUteBleConnection.setMenstrualCycleData(menstrualCycleData);
                LogUtils.e("setMenstrualCycleData response =" + new Gson().toJson(response));
            }
            break;
            case R.id.notifyDeviceUpdateMenstrualDataBle:
                response = mUteBleConnection.notifyDeviceUpdateMenstrualDataBle(1);
                LogUtils.e("notifyDeviceUpdateMenstrualDataBle response =" + new Gson().toJson(response));
                break;
            case R.id.setAppMenstrualCapability:
                MenstrualCapability capability = new MenstrualCapability();
                capability.setCapability(MenstrualCapability.MENSTRUAL_CAPABILITY_UPDATE);
                response = mUteBleConnection.setAppMenstrualCapability(capability);
                LogUtils.e("setAppMenstrualCapability response =" + new Gson().toJson(response));
                break;
            case R.id.setMenstrualFrameData:
                break;
            case R.id.getMenstrualFrameData:
                break;
            case R.id.queryMenstrualNotifyAbility:
                response = mUteBleConnection.queryMenstrualNotifyAbility();
                LogUtils.e("queryMenstrualNotifyAbility response =" + new Gson().toJson(response));
                break;
            case R.id.queryMenstrualCycleData:
                response = mUteBleConnection.queryMenstrualCycleData();
                LogUtils.e("queryMenstrualCycleData response =" + new Gson().toJson(response));
                break;
            case R.id.queryMenstrualBloodData:
                response = mUteBleConnection.queryMenstrualBloodData();
                LogUtils.e("queryMenstrualBloodData response =" + new Gson().toJson(response));
                break;
            case R.id.setMenstrualBloodData: {
                int timeMillis = (int) (System.currentTimeMillis() / 1000);
                List<MenstrualBloodBean> beans = new ArrayList<>();
                MenstrualBloodBean bean = new MenstrualBloodBean();
                for (int i = 0; i < 5; i++) {
                    bean = new MenstrualBloodBean();
                    bean.setTimestamp(timeMillis + i * (60 * 60 * 24));
                    bean.setBlood(MenstrualBloodBean.BLOOD_LESS);
                    beans.add(bean);
                }
                LogUtils.e("setMenstrualBloodData beans =" + new Gson().toJson(beans));
                response = mUteBleConnection.setMenstrualBloodData(beans);
                LogUtils.e("setMenstrualBloodData response =" + new Gson().toJson(response));
            }
            break;

        }
    }


    private void setListener() {
        mUteBleConnection.setDeviceNotifyListener(mDeviceNotifyListener);
    }

    DeviceNotifyListener mDeviceNotifyListener = new DeviceNotifyListener() {
        @Override
        public void onNotify(@NonNull UteBleDevice device, @NonNull Notify notify) {
            LogUtils.i(TAG, "onNotify notify = " + new Gson().toJson(notify));
            int eventType = notify.getType();
            switch (eventType) {
                case NotifyType.MENSTRUAL_NOTIFY_ABILITY:
                    List<MenstrualNotify> queryMenstrualNotifyList = (List<MenstrualNotify>) notify.getData();
                    break;
                case NotifyType.MENSTRUAL_NOTIFY_CYCLE_DATA:
                    MenstrualCycleData notifyMenstrualCycleData = (MenstrualCycleData) notify.getData();
                    break;
                case NotifyType.MENSTRUAL_NOTIFY_BLOOD_DATA:
                    List<MenstrualBloodBean> notifyMenstrualBloodBeanList = (List<MenstrualBloodBean>) notify.getData();
                    break;
            }
        }
    };
}