package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.ActivityRemind;
import com.yc.nadalsdk.bean.BloodOxygenRemind;
import com.yc.nadalsdk.bean.ControlDeviceHealthConfig;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.constants.ControlDeviceHealthState;
import com.yc.nadalsdk.bean.FitnessData;
import com.yc.nadalsdk.bean.MotionFrame;
import com.yc.nadalsdk.bean.MotionFrameIndexRequest;
import com.yc.nadalsdk.bean.MotionGoalConfig;
import com.yc.nadalsdk.bean.PaceZoneConfig;
import com.yc.nadalsdk.bean.PhoneState;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.SciSleepData;
import com.yc.nadalsdk.bean.SciSleepFileRequest;
import com.yc.nadalsdk.bean.SleepData;
import com.yc.nadalsdk.bean.StateFrameIndex;
import com.yc.nadalsdk.bean.StatusFrameCountRequest;
import com.yc.nadalsdk.bean.UserPhysicalInfo;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.ControlDeviceHealthTestType;
import com.yc.nadalsdk.constants.MotionTypes;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.CalendarUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityFitnessBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.List;
import java.util.concurrent.Future;


public class FitnessActivity extends BaseActivity<ActivityFitnessBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setMotionGoal, R.id.setUserPhysicalInfo, R.id.getMotionSummaryData, R.id.getActivityRemind, R.id.setActivityRemind, R.id.getMotionFrameIndex, R.id.getMotionFrame, R.id.getStatusFrameCount, R.id.getStatusFrame
                , R.id.setSciSleep, R.id.getStateFrameIndex, R.id.getStateFrame, R.id.setContinuousBloodOxygen, R.id.setBloodOxygenRemind, R.id.setPaceZoneConfig, R.id.setPhoneState, R.id.downloadSciSleepFile
                , R.id.syncFitnessHistoryData, R.id.getSleep , R.id.setAutoOxygenInterval, R.id.queryAutoOxygenInterval, R.id.queryContinuousBloodOxygen, R.id.queryBloodOxygenLowestRemind
                , R.id.oneClickMeasurement, R.id.controlDeviceHealthTesting});
        initHandler();
    }


    @Override
    protected ActivityFitnessBinding getViewBinding(LayoutInflater inflater) {
        return ActivityFitnessBinding.inflate(inflater);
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

    int mStartTime = 0x643350AE;
    int mEndTime = 0x64336CCE;

    public void callInterface(int what) {
        Response<?> response;
        switch (what) {
            case R.id.setMotionGoal:
                MotionGoalConfig mMotionGoalConfig = new MotionGoalConfig();
                mMotionGoalConfig.setMotionType(MotionTypes.MOTION_TYPE_WALK);
                mMotionGoalConfig.setGoalType(MotionGoalConfig.GOAL_DAY);
                mMotionGoalConfig.setGoalStep(10000);
                mMotionGoalConfig.setGoalCalorie(253);
                mMotionGoalConfig.setGoalDistance(2400);
                mMotionGoalConfig.setGoalDuration(60 * 10);
                response = mUteBleConnection.setMotionGoal(mMotionGoalConfig);
                LogUtils.e("setMotionGoal response =" + new Gson().toJson(response));
                break;
            case R.id.setUserPhysicalInfo:
                UserPhysicalInfo mUserPhysicalInfo = new UserPhysicalInfo();
                mUserPhysicalInfo.setGender(UserPhysicalInfo.GENDER_FEMALE);
                mUserPhysicalInfo.setAge(23);
                mUserPhysicalInfo.setBirthday(2000, 7, 1);
                mUserPhysicalInfo.setHeight(175);
                mUserPhysicalInfo.setWeight(65);
                mUserPhysicalInfo.setRunStepLength(80);
                mUserPhysicalInfo.setWalkStepLength(60);
                mUserPhysicalInfo.setMaximalOxygenUptake(30);
                mUserPhysicalInfo.setMaximalOxygenUptakeTime((int) (System.currentTimeMillis() / 1000));
                response = mUteBleConnection.setUserPhysicalInfo(mUserPhysicalInfo);
                LogUtils.e("setUserPhysicalInfo response =" + new Gson().toJson(response));
                break;
            case R.id.getMotionSummaryData:
                response = mUteBleConnection.getMotionSummaryData();
                LogUtils.e("getMotionSummaryData response =" + new Gson().toJson(response));
                break;
            case R.id.getActivityRemind:
                response = mUteBleConnection.getActivityRemind();
                LogUtils.e("getActivityRemind response =" + new Gson().toJson(response));
                break;
            case R.id.setActivityRemind:
                ActivityRemind activityRemind = new ActivityRemind();
                activityRemind.setEnable(true);
                response = mUteBleConnection.setActivityRemind(activityRemind);
                LogUtils.e("setActivityRemind response =" + new Gson().toJson(response));
                break;
            case R.id.getMotionFrameIndex: {

                int startTime = (int) (System.currentTimeMillis() / 1000) - 3600 * 2;
                int endTime = (int) (System.currentTimeMillis() / 1000) + 3600 * 2;
                mStartTime = startTime;
                mEndTime = endTime;
                MotionFrameIndexRequest motionFrameIndexRequest = new MotionFrameIndexRequest();
                motionFrameIndexRequest.setStartTime(startTime);
                motionFrameIndexRequest.setEndTime(endTime);
                response = mUteBleConnection.getMotionFrameIndex(motionFrameIndexRequest);
                LogUtils.e("getMotionFrameIndex response =" + new Gson().toJson(response));
            }
            break;
            case R.id.getMotionFrame: {
                new Thread(() -> {
                    LogUtils.e("当前线程 0 =" + Thread.currentThread().getId());
                    mStartTime = 1686835920;
                    mEndTime = 1686839855;
                    int index = 0;
                    Response<MotionFrame> response0 = mUteBleConnection.getMotionFrame(mStartTime, mEndTime, index);
                    LogUtils.e("getMotionFrame response 0 =" + new Gson().toJson(response0));
//                mHandler.sendEmptyMessage(0);
                }).start();
//                mHandler.sendEmptyMessage(1);
            }
            break;
            case R.id.getStatusFrameCount: {
                int startTime = (int) (System.currentTimeMillis() / 1000) - 3600 * 2;
                int endTime = (int) (System.currentTimeMillis() / 1000) + 3600 * 2;
                mStartTime = startTime;
                mEndTime = endTime;
                StatusFrameCountRequest statusFrameCountRequest = new StatusFrameCountRequest();
                statusFrameCountRequest.setStartTime(startTime);
                statusFrameCountRequest.setEndTime(endTime);
                response = mUteBleConnection.getStatusFrameCount(statusFrameCountRequest);
                LogUtils.e("getStatusFrameCount response =" + new Gson().toJson(response));
            }
            break;
            case R.id.getStatusFrame: {
                int index = 0;
                response = mUteBleConnection.getStatusFrame(mStartTime, mEndTime, index);
                LogUtils.e("getStatusFrame response =" + new Gson().toJson(response));
            }
            break;
            case R.id.setSciSleep:
                response = mUteBleConnection.setSciSleep(true);
                LogUtils.e("setSciSleep response =" + new Gson().toJson(response));
                break;
            case R.id.getStateFrameIndex: {
                int startTime = (int) (System.currentTimeMillis() / 1000) - 3600 * 2;
                int endTime = (int) (System.currentTimeMillis() / 1000) + 3600 * 2;
                mStartTime = startTime;
                mEndTime = endTime;
                int frameType = 1;
                StateFrameIndex stateFrameIndex = new StateFrameIndex();
                stateFrameIndex.setStartTime(startTime);
                stateFrameIndex.setEndTime(endTime);
                stateFrameIndex.setFrameType(frameType);
                response = mUteBleConnection.getStateFrameIndex(stateFrameIndex);
                LogUtils.e("getStateFrameIndex response =" + new Gson().toJson(response));
            }
            break;
            case R.id.getStateFrame: {
                int index = 0;
                response = mUteBleConnection.getStateFrame(mStartTime, mEndTime, index);
                LogUtils.e("getStateFrame response =" + new Gson().toJson(response));
            }
            break;
            case R.id.setContinuousBloodOxygen:
                response = mUteBleConnection.setContinuousBloodOxygen(true);
                LogUtils.e("setContinuousBloodOxygen response =" + new Gson().toJson(response));
                break;
            case R.id.setBloodOxygenRemind:
                boolean remindEnable = true;
                int remindLimit = 80;
                BloodOxygenRemind bloodOxygenRemind = new BloodOxygenRemind();
                bloodOxygenRemind.setEnable(remindEnable);
                bloodOxygenRemind.setLimit(remindLimit);
                response = mUteBleConnection.setBloodOxygenLowestRemind(bloodOxygenRemind);
                LogUtils.e("setBloodOxygenRemind response =" + new Gson().toJson(response));
                break;
            case R.id.setPaceZoneConfig:
                PaceZoneConfig config = new PaceZoneConfig();
                config.setEasyRunPace(10);
                config.setMarathonPace(20);
                config.setLacticAcidPace(30);
                config.setAnaerobicEndurancePace(40);
                config.setHighIntensityPace(50);
                config.setUpperHighIntensityPace(60);
                response = mUteBleConnection.setPaceZoneConfig(config);
                LogUtils.e("setPaceZoneConfig response =" + new Gson().toJson(response));
                break;
            case R.id.setPhoneState:
                int state = 1;
                PhoneState phoneState = new PhoneState();
                phoneState.setState(state);
                response = mUteBleConnection.setPhoneState(phoneState);
                LogUtils.e("setPhoneState response =" + new Gson().toJson(response));
                break;
            case R.id.downloadSciSleepFile:

                String mRootPath = MyApplication.getContext().getExternalCacheDir() + "/nadalsdk/data/sleep";
                File folder = new File(mRootPath);
                if (!folder.exists()) {
                    folder.mkdirs();
                }
                final String[] lastFileName = {""};
                FileService.MultiCallback mMultiCallback = new FileService.MultiCallback() {
                    @Override
                    public void onFound(String[] fileNames) {
                        LogUtils.e("MultiCallback onFound  fileNames =" + new Gson().toJson(fileNames));
                        for (int i = 0; i < fileNames.length; i++) {
                            String fileName = fileNames[i];
                            lastFileName[0] = fileName;
                        }

                    }

                    @Override
                    public File onStart(String fileName) {
                        LogUtils.e("MultiCallback onStart  fileName =" + fileName);
                        File file = new File(folder, fileName);
                        LogUtils.e("MultiCallback onStart  file =" + file);
                        return file;
                    }

                    @Override
                    public void onProgress(String fileName, int progress, int total) {
                        LogUtils.e("MultiCallback onProgress  fileName =" + fileName + ",progress =" + progress + ",total =" + total);
                    }

                    @Override
                    public void onCompleted(String fileName) {
                        LogUtils.e("MultiCallback onCompleted  fileName =" + fileName);
                        SciSleepData mSciSleepData = mUteBleConnection.getSciSleepData();
                        LogUtils.e("downloadSciSleepFile mSciSleepData =" + new Gson().toJson(mSciSleepData));

                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        LogUtils.e("MultiCallback onFail  code =" + code + ",throwable =" + throwable);
                    }
                };
                SciSleepFileRequest request = new SciSleepFileRequest();
                int startTime = (int) (System.currentTimeMillis() / 1000) - 3600 * 24 * 7;//从7天前
                int endTime = (int) (System.currentTimeMillis() / 1000);
                request.setStartTime(startTime);
                request.setEndTime(endTime);
                Future<?> future = mUteBleConnection.downloadSciSleepFile(request, mMultiCallback);
                LogUtils.e("downloadSciSleepFile result=" + new Gson().toJson(future));
                break;
            case R.id.syncFitnessHistoryData:
                startTime = CalendarUtils.getSeconds(7 * 24);
                endTime = CalendarUtils.getSeconds(0);
                response = mUteBleConnection.syncFitnessHistoryData(startTime, endTime);
                LogUtils.e("计步心率血氧数据集合=" + new Gson().toJson(response));
                if (response.isSuccess()) {
                    FitnessData fitnessData = (FitnessData) response.getData();
                }
                break;
            case R.id.getSleep:
                startTime = CalendarUtils.getSeconds(7 * 24);
                endTime = CalendarUtils.getSeconds(0);
                response = mUteBleConnection.syncSleepHistoryData(startTime, endTime);
                LogUtils.e("睡眠数据集合=" + new Gson().toJson(response));
                if (response.isSuccess()) {
                    List<SleepData> sleepData = (List<SleepData>) response.getData();
                    LogUtils.e("睡眠数据集合 sleepData=" + new Gson().toJson(sleepData));
                }
                break;
            case R.id.setAutoOxygenInterval:
                response = mUteBleConnection.setAutoOxygenInterval(30);
                LogUtils.e("setAutoOxygenInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryAutoOxygenInterval:
                response = mUteBleConnection.queryAutoOxygenInterval();
                LogUtils.e("queryAutoOxygenInterval response =" + new Gson().toJson(response));
                break;
            case R.id.queryContinuousBloodOxygen:
                response = mUteBleConnection.queryContinuousBloodOxygen();
                LogUtils.e("queryContinuousBloodOxygen response =" + new Gson().toJson(response));
                break;
            case R.id.queryBloodOxygenLowestRemind:
                response = mUteBleConnection.queryBloodOxygenLowestRemind();
                LogUtils.e("queryBloodOxygenLowestRemind response =" + new Gson().toJson(response));
                break;
            case R.id.oneClickMeasurement:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_ONE_CLICK_MEASURE)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.oneClickMeasurement();
                LogUtils.e("oneClickMeasurement response =" + new Gson().toJson(response));
                break;
            case R.id.controlDeviceHealthTesting:
                //APP开始测试心率、血氧、压力、情绪
                int testType =
//                        ControlDeviceHealthTestType.TEST_TYPE_HEART_RATE
//                        + ControlDeviceHealthTestType.TEST_TYPE_BLOOD_OXYGEN
//                        + ControlDeviceHealthTestType.TEST_TYPE_ECG
//                        + ControlDeviceHealthTestType.TEST_TYPE_HRV
//                        + ControlDeviceHealthTestType.TEST_TYPE_STRESS
                        + ControlDeviceHealthTestType.TEST_TYPE_BODY_TEMPERATURE
                        + ControlDeviceHealthTestType.TEST_TYPE_BLOOD_PRESSURE
//                        + ControlDeviceHealthTestType.TEST_TYPE_MOOD
                        ;
                ControlDeviceHealthConfig controlDeviceHealthConfig = new ControlDeviceHealthConfig();
                controlDeviceHealthConfig.setTestType(testType);
                controlDeviceHealthConfig.setTestState(ControlDeviceHealthState.STATE_START);
                response = mUteBleConnection.controlDeviceHealthTesting(controlDeviceHealthConfig);
                LogUtils.e("controlDeviceHealthTesting response =" + new Gson().toJson(response));
                break;
            default:
                break;
        }
    }

    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    LogUtils.e("当前线程 0 =" + Thread.currentThread().getId());
                    mStartTime = 1686835920;
                    mEndTime = 1686839855;
                    int index = 0;
                    Response<MotionFrame> response0 = mUteBleConnection.getMotionFrame(mStartTime, mEndTime, index);
                    LogUtils.e("getMotionFrame response 0 =" + new Gson().toJson(response0));
                    break;
                case 1:
                    new Thread(() -> {
                        LogUtils.e("当前线程 1 =" + Thread.currentThread().getId());
                        mStartTime = 1686835920;
                        mEndTime = 1686839855;
                        int index2 = 1;
                        Response<MotionFrame> response = mUteBleConnection.getMotionFrame(mStartTime, mEndTime, index2);
                        LogUtils.e("getMotionFrame response 1 =" + new Gson().toJson(response));
                    }).start();
                    break;
                default:
                    break;
            }

        }
    };
}