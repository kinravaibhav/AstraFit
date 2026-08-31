package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.DeviceOperatorConfig;
import com.yc.nadalsdk.bean.EphemerisFileInfo;
import com.yc.nadalsdk.bean.EphemerisParams;
import com.yc.nadalsdk.bean.GpsCoordinates;
import com.yc.nadalsdk.bean.GpsParamsConfig;
import com.yc.nadalsdk.bean.RecordDetailRequest;
import com.yc.nadalsdk.bean.RecordRequest;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.TrackNavigationRecordBean;
import com.yc.nadalsdk.bean.WorkoutAbilityConfig;
import com.yc.nadalsdk.bean.WorkoutData;
import com.yc.nadalsdk.bean.WorkoutLength;
import com.yc.nadalsdk.bean.WorkoutPace;
import com.yc.nadalsdk.bean.WorkoutRealTimeData;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.EphemerisStatus;
import com.yc.nadalsdk.constants.WorkoutOperator;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.AgpsFileRequest;
import com.yc.nadalsdk.utils.open.AgpsFileResult;
import com.yc.nadalsdk.utils.open.AgpsUtil;
import com.yc.nadalsdk.utils.open.CalendarUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityWorkoutBinding;
import com.yc.nadalsdkdemo.gpx.AppTrackNavigationRecordBean;
import com.yc.nadalsdkdemo.gpx.UteGpxParserUtils;
import com.yc.nadalsdkdemo.utils.GsonUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import com.yc.nadalsdk.bean.WorkoutType;

import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;


public class WorkOutActivity extends BaseActivity<ActivityWorkoutBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private EphemerisParams mEphemerisParams;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setDeviceOperator, R.id.getDeviceOperatorState, R.id.getRecordList, R.id.getRecordSummary, R.id.getRecordDetail, R.id.setWorkoutRealTimeData
                , R.id.getWorkoutPace, R.id.getWorkoutSectionDetail, R.id.setIsOpenWorkoutOperatorReport, R.id.getWorkoutBloodOxygen, R.id.getWorkoutAbility
                , R.id.getWorkoutSectionData, R.id.setWorkoutAbility, R.id.setFitnessAgeConfig, R.id.downloadRecordGpsFile, R.id.setGpsParams
                , R.id.syncWorkoutData, R.id.sendGpsCoordinates, R.id.getEphemerisParams, R.id.setEphemerisStatus, R.id.uploadEphemeris
                , R.id.downloadAgpsFile, R.id.setMotionRecognitionEnable, R.id.queryMotionRecognitionEnable
                , R.id.setSwimmingPoolLength, R.id.getSwimmingPoolLength, R.id.setRunwayLength, R.id.getRunwayLength
                , R.id.getTrackNavigationParams, R.id.setTrackNavigationRecord, R.id.appManualEphemerisFlag});
        initHandler();
    }
    @Override
    protected ActivityWorkoutBinding getViewBinding(LayoutInflater inflater) {
        return ActivityWorkoutBinding.inflate(inflater);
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
            case R.id.setDeviceOperator:
                DeviceOperatorConfig config = new DeviceOperatorConfig();
                config.setOperatorType(WorkoutOperator.WORKOUT_START);
                config.setSportType(DeviceOperatorConfig.SPORT_TYPE_WORKOUT);
                config.setPlanStartDate((int) (System.currentTimeMillis() / 1000));
                config.setWorkoutType(WorkoutType.SPORT_TYPE_RUNNING);
                config.setOperationTime((int) (System.currentTimeMillis() / 1000));
                config.setDistance(1000);
                config.setCalorie(100);
                config.setDuration(1230);
                config.setVersion(DeviceOperatorConfig.VERSION_NEW_LINKAGE);
                config.setStartTime((int) (System.currentTimeMillis() / 1000));
                config.setRunCourseVersion(DeviceOperatorConfig.COURSE_VERSION_SUPPORT_RUN_COURSE);
                config.setForbidPause(false);

                response = mUteBleConnection.setDeviceOperator(config);
                LogUtils.e("setDeviceOperator response =" + new Gson().toJson(response));
                break;
            case R.id.getDeviceOperatorState:
                response = mUteBleConnection.getDeviceOperatorState();
                LogUtils.e("getDeviceOperatorState response =" + new Gson().toJson(response));
                break;
            case R.id.getRecordList:
                RecordRequest recordRequest = new RecordRequest();
                recordRequest.setStartTime(0);
                recordRequest.setEndTime(0xffffffff);
                response = mUteBleConnection.getRecordList(recordRequest);
                LogUtils.e("getRecordList response =" + new Gson().toJson(response));
                break;
            case R.id.getRecordSummary:
                response = mUteBleConnection.getRecordSummary(1);
                LogUtils.e("getRecordSummary response =" + new Gson().toJson(response));
                break;
            case R.id.getRecordDetail:
                int id = 1;
                int index = 0;
                RecordDetailRequest recordDetailRequest = new RecordDetailRequest();
                recordDetailRequest.setId(id);
                recordDetailRequest.setIndex(index);
                recordDetailRequest.setNewAlgorithm(true);
                response = mUteBleConnection.getRecordDetail(recordDetailRequest);
                LogUtils.e("getRecordDetail response =" + new Gson().toJson(response));
                break;
            case R.id.setWorkoutRealTimeData:
                WorkoutRealTimeData workoutRealTimeData = new WorkoutRealTimeData();
                workoutRealTimeData.setSteps(10000);
                response = mUteBleConnection.setWorkoutRealTimeData(workoutRealTimeData);
                LogUtils.e("setWorkoutRealTimeData response =" + new Gson().toJson(response));
                break;
            case R.id.getWorkoutPace:
                WorkoutPace workoutPace = new WorkoutPace();
                workoutPace.setRecordId(1);
                workoutPace.setPaceIndex(0);
                response = mUteBleConnection.getWorkoutPace(workoutPace);
                LogUtils.e("getWorkoutPace response =" + new Gson().toJson(response));
                break;
            case R.id.getWorkoutSectionDetail:
                LogUtils.e("缺少协议 getWorkoutSectionDetail 23.14 获取运动分段列表");
                break;
            case R.id.setIsOpenWorkoutOperatorReport:
                response = mUteBleConnection.setIsOpenWorkoutOperatorReport(true);
                LogUtils.e("setIsOpenWorkoutOperatorReport response =" + new Gson().toJson(response));
                break;
            case R.id.getWorkoutBloodOxygen:
                LogUtils.e("缺少协议 getWorkoutBloodOxygen 23.20 获取血氧数据列表");
                break;
            case R.id.getWorkoutAbility:
                response = mUteBleConnection.getWorkoutAbility();
                LogUtils.e("getWorkoutAbility response =" + new Gson().toJson(response));
                break;
            case R.id.getWorkoutSectionData:
                LogUtils.e("缺少协议 getWorkoutSectionData 23.22 获取跑步运动分段列表");
//                mUteBleConnection.getWorkoutSectionData();
                break;
            case R.id.setWorkoutAbility:
                WorkoutAbilityConfig config1 = new WorkoutAbilityConfig();
                config1.setAbility(1);
                config1.setEnable(true);
                response = mUteBleConnection.setWorkoutAbility(config1);
                LogUtils.e("setWorkoutAbility response =" + new Gson().toJson(response));
                break;
            case R.id.setFitnessAgeConfig:
                LogUtils.e("缺少协议 setFitnessAgeConfig  23.25 APP 设置用户体能年龄信息");
                break;
            case R.id.downloadRecordGpsFile:
                int recordId = 0001;
                String mRootPath = MyApplication.getContext().getExternalCacheDir() + "/nadalsdk/data/recordGpsFile";
                File folder = new File(mRootPath);
                if (!folder.exists()) {
                    folder.mkdirs();
                }
                final String[] lastFileName = {""};
                FileService.MultiCallback mMultiCallback = new FileService.MultiCallback() {
                    @Override
                    public void onFound(String[] fileNames) {
                        LogUtils.e("MultiCallback onFound  fileNames =" + new Gson().toJson(fileNames));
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
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        LogUtils.e("MultiCallback onFail  code =" + code + ",throwable =" + throwable);
                    }
                };

                Future<?> future = mUteBleConnection.downloadRecordGpsFile(recordId, mMultiCallback);
                LogUtils.e("downloadRecordGpsFile future =" + new Gson().toJson(future));

                break;
            case R.id.setGpsParams:
                List<GpsParamsConfig> gpsParamsConfigList = new ArrayList<>();
                GpsParamsConfig gpsParamsConfig;
                int speed = 10;
                int distance = 20;
                int altitude = 30;
                int totalDistance = 30;
                int startTime = (int) (System.currentTimeMillis() / 1000);
                int endTime = startTime + 100;
                double gpsLatitude = 20.263;
                double gpsLongitude = 110.263;
                double gcj02Latitude = 21.263;
                double gcj02Longitude = 111.263;
                double bearing = 30.63;
                double accuracy = 40.5;
//                for (int i = 0; i < 100; i++) {
//                }
                gpsParamsConfig = new GpsParamsConfig();
                gpsParamsConfig.setSpeed(speed);
                gpsParamsConfig.setDistance(distance);
                gpsParamsConfig.setAltitude(altitude);
                gpsParamsConfig.setTotalDistance(totalDistance);
                gpsParamsConfig.setStartTime(startTime);
                gpsParamsConfig.setEndTime(endTime);
                gpsParamsConfig.setGpsLatitude(gpsLatitude);
                gpsParamsConfig.setGpsLongitude(gpsLongitude);
                gpsParamsConfig.setGcj02Latitude(gcj02Latitude);
                gpsParamsConfig.setGcj02Longitude(gcj02Longitude);
                gpsParamsConfig.setBearing(bearing);
                gpsParamsConfig.setAccuracy(accuracy);
                gpsParamsConfigList.add(gpsParamsConfig);
                response = mUteBleConnection.setGpsParams(gpsParamsConfigList);
                LogUtils.e("setGpsParams response =" + new Gson().toJson(response));
                break;
            case R.id.syncWorkoutData:
                startTime = CalendarUtils.getSeconds(7 * 24);
                endTime = CalendarUtils.getSeconds(0);
                response = mUteBleConnection.syncWorkoutHistoryData(startTime, endTime);
                LogUtils.e("多运动 response=" + new Gson().toJson(response));
                if (response.isSuccess()) {
                    List<WorkoutData> workoutDataList = (List<WorkoutData>) response.getData();
                    LogUtils.e("多运动 WorkoutData=" + new Gson().toJson(workoutDataList));
                }
                break;
            case R.id.sendGpsCoordinates://24.7 APP 下发当前网络位置
                GpsCoordinates gpsCoordinates = new GpsCoordinates();
                gpsCoordinates.setTimestamp(CalendarUtils.getSeconds(0));
                gpsCoordinates.setLatitude(25.27356);
                gpsCoordinates.setLongitude(110.27356);
                response = mUteBleConnection.sendGpsCoordinates(gpsCoordinates);
                LogUtils.e("sendGpsCoordinates response = " + new Gson().toJson(response));
                break;
            case R.id.getEphemerisParams://31.2 星历协商参数
                response = mUteBleConnection.getEphemerisParams();
                LogUtils.e("getEphemerisParams response = " + new Gson().toJson(response));
                mEphemerisParams = (EphemerisParams) response.getData();
                break;
            case R.id.setEphemerisStatus://31.3 下发星历文件准备状态
                response = mUteBleConnection.setEphemerisStatus(EphemerisStatus.STATUS_DONE);
                LogUtils.e("setEphemerisStatus response = " + new Gson().toJson(response));
                break;
            case R.id.uploadEphemeris://31.1000 上传星历文件
                List<EphemerisFileInfo> ephemerisFileList = new ArrayList<>();
                EphemerisFileInfo info = new EphemerisFileInfo();
                String filePath = MyApplication.getContext().getExternalCacheDir() + "/elpo/ELPO_BDS_3.DAT";
                File file = new File(filePath);
                info.setFilename("ELPO_BDS_3.DAT");
                info.setFile(file);
                ephemerisFileList.add(info);

                info = new EphemerisFileInfo();
                filePath = MyApplication.getContext().getExternalCacheDir() + "/elpo/ELPO_GAL_3.DAT";
                file = new File(filePath);
                info.setFilename("ELPO_GAL_3.DAT");
                info.setFile(file);
                ephemerisFileList.add(info);

                info = new EphemerisFileInfo();
                filePath = MyApplication.getContext().getExternalCacheDir() + "/elpo/ELPO_GR3_1.DAT";
                file = new File(filePath);
                info.setFilename("ELPO_GR3_1.DAT");
                info.setFile(file);
                ephemerisFileList.add(info);

//                info = new EphemerisFileInfo();
//                filePath = MyApplication.getContext().getExternalCacheDir() + "/elpo/D9648001.bin";
//                file = new File(filePath);
//                info.setFilename("D9648001.bin");
//                info.setFile(file);
//                ephemerisFileList.add(info);


                LogUtils.e("file.getName() = " + file.getName() + ",file.getAbsolutePath() = " + file.getAbsolutePath());
                Future<?> future2 = mUteBleConnection.uploadEphemeris(ephemerisFileList, mEphemerisMultiCallback);
                LogUtils.e("uploadEphemeris future2 = " + new Gson().toJson(future2));
                break;
            case R.id.downloadAgpsFile://下载星历文件
                AgpsFileRequest request = new AgpsFileRequest();
                request.setAppkey("dcd05f241b65ec7b6af0bbe6f05145c2");
                request.setBtname(SPUtil.getInstance().getDeviceFirmware());
                request.setVersion(String.valueOf(mEphemerisParams.getVersion()));
                request.setGpsPlatform(String.valueOf(mEphemerisParams.getVersion()));
                request.setCountry("CN");
                request.setPackageName(getPackageName());
                LogUtils.e("downloadAgpsFile request = " + new Gson().toJson(request));

                Disposable disposable = Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                    String result = AgpsUtil.getInstance().getAgpsFile(request);
                    AgpsFileResult result1 = new Gson().fromJson(result, AgpsFileResult.class);
                    return result1;
                }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                    AgpsFileResult agpsFileResult = v;
                    LogUtils.e("downloadAgpsFile result = " + new Gson().toJson(agpsFileResult));
                    int flag = agpsFileResult.getFlag();
                }, v -> {
                });

                break;
            case R.id.setMotionRecognitionEnable://设置运动识别开关
                response = mUteBleConnection.setMotionRecognitionEnable(false);
                LogUtils.e("setMotionRecognitionEnable response = " + new Gson().toJson(response));
                break;
            case R.id.queryMotionRecognitionEnable://查询运动识别开关
                response = mUteBleConnection.queryMotionRecognitionEnable();
                LogUtils.e("queryMotionRecognitionEnable response = " + new Gson().toJson(response));
                break;
            case R.id.setSwimmingPoolLength://设置泳池长度
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_SWIMMING_POOL_LENGTH_SETTING)) {
                    //not support
                    return;
                }
                WorkoutLength workoutLength = new WorkoutLength();
                workoutLength.setSwimmingPoolLength(50);
                response = mUteBleConnection.setSwimmingPoolLength(workoutLength);
                LogUtils.e("setSwimmingPoolLength response = " + new Gson().toJson(response));
                break;
            case R.id.getSwimmingPoolLength://获取泳池长度
                response = mUteBleConnection.getSwimmingPoolLength();
                LogUtils.e("getSwimmingPoolLength response = " + new Gson().toJson(response));
                break;
            case R.id.setRunwayLength://设置跑道长度
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_RUNWAY_LENGTH_SETTING)) {
                    //not support
                    return;
                }
                WorkoutLength workoutLength2 = new WorkoutLength();
                workoutLength2.setRunwayLength(427);
                response = mUteBleConnection.setRunwayLength(workoutLength2);
                LogUtils.e("setSwimmingPoolLength response = " + new Gson().toJson(response));
                break;
            case R.id.getRunwayLength://获取跑道长度
                response = mUteBleConnection.getRunwayLength();
                LogUtils.e("getRunwayLength response = " + new Gson().toJson(response));
                break;
            case R.id.getTrackNavigationParams://1)获取路径导航功能相关参数。需要支持路径导航功能标志位成立
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRACK_NAVIGATION)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.getTrackNavigationParams();
                LogUtils.e("getTrackNavigationParams response = " + new Gson().toJson(response));
                break;
            case R.id.setTrackNavigationRecord://设置路径记录到手表，需要支持路径导航功能标志位成立
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRACK_NAVIGATION)) {
                    showToastNoSupport();
                    return;
                }
                AppTrackNavigationRecordBean appBean = gpxFile2Bean();
                LogUtils.i("AppTrackNavigationRecordBean appBean =" + new Gson().toJson(appBean));
                TrackNavigationRecordBean trackNavigationRecordBean = GsonUtil.getInstance().fromJson(appBean, TrackNavigationRecordBean.class);
                LogUtils.i("trackNavigationRecordBean track =" + new Gson().toJson(trackNavigationRecordBean));
                response = mUteBleConnection.setTrackNavigationRecord(trackNavigationRecordBean);
                LogUtils.e("setTrackNavigationRecord response = " + new Gson().toJson(response));
                break;
            case R.id.appManualEphemerisFlag://APP手动下发星历文件标志
//                true:手动 false:自动
                response = mUteBleConnection.appManualEphemerisFlag(true);
                LogUtils.e("appManualEphemerisFlag response = " + new Gson().toJson(response));
                break;
            default:
                break;
        }
    }

    FileService.MultiCallback mEphemerisMultiCallback = new FileService.MultiCallback() {
        @Override
        public void onFound(String[] fileNames) {

        }

        @Override
        public File onStart(String fileName) {
            return null;
        }

        @Override
        public void onProgress(String fileName, int progress, int total) {
            LogUtils.e("mEphemerisMultiCallback progress = " + progress + ",total = " + total);
        }

        @Override
        public void onCompleted(String fileName) {
            LogUtils.e("mEphemerisMultiCallback onCompleted ");
        }

        @Override
        public void onFail(int code, Throwable throwable) {
            LogUtils.e("mEphemerisMultiCallback onFail code = " + code + ",throwable = " + throwable.getMessage());
        }
    };


    private AppTrackNavigationRecordBean gpxFile2Bean() {
        AppTrackNavigationRecordBean track = new AppTrackNavigationRecordBean();
        try {
            //示例20250610185636.gpx文件在\app\src\main\assets中,可自行放到以下路径进行测试
            String gpxFolder = MyApplication.getContext().getExternalFilesDir(null) + "/gpx/" + "20250610185636.gpx";
            File gpxFile = new File(gpxFolder);
            track = UteGpxParserUtils.getInstance().gpxFile2Bean(gpxFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return track;
    }
}