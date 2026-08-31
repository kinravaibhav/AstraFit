package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.AutoBpIntervalInfo;
import com.yc.nadalsdk.bean.AutoMoodIntervalInfo;
import com.yc.nadalsdk.bean.AutoStressConfig;
import com.yc.nadalsdk.bean.HeartRateIntervalConfig;
import com.yc.nadalsdk.bean.HeartRateZonConfig;
import com.yc.nadalsdk.bean.RemindConfig;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.StressFileRequest;
import com.yc.nadalsdk.bean.WarningEventRequest;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.CalendarUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityHeartrateBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.concurrent.Future;

public class HeartRateActivity extends BaseActivity<ActivityHeartrateBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setAutoHeartRate, R.id.setContinuousHeartRate, R.id.setHighestRemind, R.id.getWarningEvent, R.id.setHeartRateZone, R.id.setLowestRemind
                , R.id.setRestHeartRateMeasureType, R.id.setRestHeartRateMeasureType2, R.id.setAutoStress, R.id.downloadStressDataFile
                , R.id.syncStressHistoryData, R.id.setAutoStressInterval, R.id.queryAutoStressInterval, R.id.setHeartRateInterval, R.id.queryHeartRateInterval
                , R.id.setAutoMoodEnable, R.id.setAutoMoodInterval, R.id.queryAutoMoodInterval, R.id.setAutoBpEnable, R.id.setAutoBpInterval, R.id.queryAutoBpInterval
                , R.id.queryContinuousHeartRate, R.id.queryAutoStress, R.id.queryAutoMoodEnable, R.id.queryAutoBpEnable, R.id.queryHeartRateHighestRemind, R.id.queryHeartRateLowestRemind});
        initHandler();
    }

    @Override
    protected ActivityHeartrateBinding getViewBinding(LayoutInflater inflater) {
        return ActivityHeartrateBinding.inflate(inflater);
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
            case R.id.setAutoHeartRate:
                response = mUteBleConnection.setAutoHeartRate(true);
                LogUtils.e("setAutoHeartRate response =" + new Gson().toJson(response));
                break;
            case R.id.setContinuousHeartRate:
                response = mUteBleConnection.setContinuousHeartRate(true);
                LogUtils.e("setContinuousHeartRate response =" + new Gson().toJson(response));
                break;
            case R.id.setHighestRemind:
                RemindConfig remindConfig = new RemindConfig();
                remindConfig.setEnable(true);
                remindConfig.setWarningLimit(140);
                response = mUteBleConnection.setHighestRemind(remindConfig);
                LogUtils.e("setHighestRemind response =" + new Gson().toJson(response));
                break;
            case R.id.getWarningEvent:
                int startTime = (int) (System.currentTimeMillis() / 1000 - 1420);
                int endTime = (int) (System.currentTimeMillis() / 1000);
                WarningEventRequest warningEventRequest = new WarningEventRequest();
                warningEventRequest.setStartTime(startTime);
                warningEventRequest.setEndTime(endTime);
                warningEventRequest.setType(WarningEventRequest.HIGH_THRESHOLD);//0:心率升高 1:心率降低
                response = mUteBleConnection.getWarningEvent(warningEventRequest);
                LogUtils.e("getWarningEvent response =" + new Gson().toJson(response));
                break;
            case R.id.setHeartRateZone:
                HeartRateZonConfig config = new HeartRateZonConfig();
                config.setWarmUpRate(97);
                config.setFatBurnRate(116);
                config.setAerobicRate(135);
                config.setAnaerobicRate(154);
                config.setLowerLimitRate(174);
                config.setUpperLimitRate(193);
                config.setRateWarnSwitch(true);
                config.setRateWarnMaxRate(195);
                config.setHeartRateType(HeartRateZonConfig.TYPE_RESERVE);//or HeartRateZonConfig.TYPE_MAX
                config.setMaxHeartRate(193);
                config.setRestHeartRate(61);
                config.setAerobicBase(139);
                config.setAerobicAdvance(151);
                config.setLacticAcid(172);
                config.setAnaerobicBase(177);
                config.setAnaerobicAdvance(186);
                response = mUteBleConnection.setHeartRateZone(config);
                LogUtils.e("setHeartRateZone response =" + new Gson().toJson(response));
                break;
            case R.id.setLowestRemind:
                RemindConfig remindConfig1 = new RemindConfig();
                remindConfig1.setEnable(true);
                remindConfig1.setWarningLimit(40);
                response = mUteBleConnection.setLowestRemind(remindConfig1);
                LogUtils.e("setLowestRemind response =" + new Gson().toJson(response));
                break;
            case R.id.setRestHeartRateMeasureType:
                int measureType = 1;//0:静息心率1.0方案 1:静息心率2.0方案
                response = mUteBleConnection.setRestHeartRateMeasureType(measureType);
                LogUtils.e("setRestHeartRateMeasureType response =" + new Gson().toJson(response));
                break;
            case R.id.setRestHeartRateMeasureType2:
                int measureState = 1;//1:实时心率开 2:实时心率关 3:实时RRI心率开 4:实时RRI心率关
                int speakerState = 2;//1:静音 2:非静音
                response = mUteBleConnection.setRestHeartRateMeasureType(measureState, speakerState);
                LogUtils.e("setRestHeartRateMeasureType2 response =" + new Gson().toJson(response));
                break;
            case R.id.setAutoStress:
                response = mUteBleConnection.setAutoStress(true);
                LogUtils.e("setAutoStress response =" + new Gson().toJson(response));
                break;
            case R.id.downloadStressDataFile:
                int startTime1 = (int) (System.currentTimeMillis() / 1000) - 60 * 60 * 24 * 7;
                int endTime1 = (int) (System.currentTimeMillis() / 1000);
                String path = MyApplication.getContext().getExternalCacheDir() + "/nadalsdk/data/stressFile";
                File folder = new File(path);
                if (!folder.exists()) {
                    folder.mkdirs();
                }
                File stressFile = new File(path, "myStressFile.bin");
                StressFileRequest stressFileRequest = new StressFileRequest();
                stressFileRequest.setStartTime(startTime1);
                stressFileRequest.setEndTime(endTime1);
                FileService.Callback mCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
                        LogUtils.e("downloadStressDataFile onProgress = " + progress + ",total = " + total);
                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("downloadStressDataFile onCompleted ");
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {

                    }
                };
                Future<?> future = mUteBleConnection.downloadStressDataFile(stressFile, stressFileRequest, mCallback);
                LogUtils.e("downloadStressDataFile future =" + new Gson().toJson(future));
                break;
            case R.id.syncStressHistoryData:
                startTime = CalendarUtils.getSeconds(7 * 24);
                endTime = CalendarUtils.getSeconds(0);
                mUteBleConnection.syncStressHistoryData(startTime, endTime);
                break;
            case R.id.setAutoStressInterval:
                AutoStressConfig autoStressConfig = new AutoStressConfig();
                autoStressConfig.setEnable(true);
                autoStressConfig.setInterval(30);
                response = mUteBleConnection.setAutoStress(autoStressConfig);
                LogUtils.e("setAutoStress response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoStressInterval:
                response = mUteBleConnection.queryAutoStressInterval();
                LogUtils.e("queryAutoStressInterval response =" + new Gson().toJson(response));
                break;
            case R.id.setHeartRateInterval:
                HeartRateIntervalConfig heartRateIntervalConfig = new HeartRateIntervalConfig();
                heartRateIntervalConfig.setEnable(true);
                heartRateIntervalConfig.setInterval(15);
                response = mUteBleConnection.setHeartRateInterval(heartRateIntervalConfig);
                LogUtils.e("setHeartRateInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryHeartRateInterval:
                response = mUteBleConnection.queryHeartRateInterval();
                LogUtils.e("queryHeartRateInterval response =" + new Gson().toJson(response));
                break;
            case R.id.setAutoMoodEnable:
                response = mUteBleConnection.setAutoMoodEnable(true);
                LogUtils.e("setAutoMoodEnable response =" + new Gson().toJson(response));
                break;
            case R.id.setAutoMoodInterval:
                AutoMoodIntervalInfo autoMoodIntervalInfo =new AutoMoodIntervalInfo();
                autoMoodIntervalInfo.setInterval(123);
                response = mUteBleConnection.setAutoMoodInterval(autoMoodIntervalInfo);
                LogUtils.e("setAutoMoodInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoMoodInterval:
                response = mUteBleConnection.queryAutoMoodInterval();
                LogUtils.e("queryAutoMoodInterval response =" + new Gson().toJson(response));
                break;
            case R.id.setAutoBpEnable:
                response = mUteBleConnection.setAutoBpEnable(true);
                LogUtils.e("setAutoBpEnable response =" + new Gson().toJson(response));
                break;
            case R.id.setAutoBpInterval:
                AutoBpIntervalInfo autoBpIntervalInfo =new AutoBpIntervalInfo();
                autoBpIntervalInfo.setInterval(56);
                response = mUteBleConnection.setAutoBpInterval(autoBpIntervalInfo);
                LogUtils.e("setAutoBpInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoBpInterval:
                response = mUteBleConnection.queryAutoBpInterval();
                LogUtils.e("queryAutoBpInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryContinuousHeartRate:
                response = mUteBleConnection.queryContinuousHeartRate();
                LogUtils.e("queryContinuousHeartRate response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoStress:
                response = mUteBleConnection.queryAutoStress();
                LogUtils.e("queryAutoStress response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoMoodEnable:
                response = mUteBleConnection.queryAutoMoodEnable();
                LogUtils.e("queryAutoMoodEnable response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoBpEnable:
                response = mUteBleConnection.queryAutoBpEnable();
                LogUtils.e("queryAutoBpEnable response =" + new Gson().toJson(response));
                break;
            case R.id.queryHeartRateHighestRemind:
                response = mUteBleConnection.queryHeartRateHighestRemind();
                LogUtils.e("queryHeartRateHighestRemind response =" + new Gson().toJson(response));
                break;
            case R.id.queryHeartRateLowestRemind:
                response = mUteBleConnection.queryHeartRateLowestRemind();
                LogUtils.e("queryHeartRateLowestRemind response =" + new Gson().toJson(response));
                break;
            default:
                break;

        }
    }

}