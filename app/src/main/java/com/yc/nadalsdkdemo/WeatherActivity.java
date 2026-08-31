package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Alarm;
import com.yc.nadalsdk.bean.AtmosphereQuery;
import com.yc.nadalsdk.bean.FutureWeatherConfig;
import com.yc.nadalsdk.bean.HeartRateZonConfig;
import com.yc.nadalsdk.bean.MotionGoalConfig;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.SciSleepData;
import com.yc.nadalsdk.bean.SciSleepFileRequest;
import com.yc.nadalsdk.bean.StressFileRequest;
import com.yc.nadalsdk.bean.TimeClock;
import com.yc.nadalsdk.bean.TodayWeatherConfig;
import com.yc.nadalsdk.bean.WeatherErrorConfig;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.ble.open.WeatherPhenomenonType;
import com.yc.nadalsdk.constants.MotionTypes;
import com.yc.nadalsdk.constants.WeekCycle;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.CalendarUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityWeatherBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;


public class WeatherActivity extends BaseActivity<ActivityWeatherBinding>{

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.setAtmospherePressure, R.id.setTemperatureUnit, R.id.setWeatherErrorInfoOld, R.id.setFutureWeather, R.id.setFutureWeatherCapability
                , R.id.getFutureWeatherSupport, R.id.setWeatherErrorInfo, R.id.setTodayWeather, R.id.getTemperatureUnit
        });
        initHandler();
    }

    @Override
    protected ActivityWeatherBinding getViewBinding(LayoutInflater inflater) {
        return ActivityWeatherBinding.inflate(inflater);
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
            case R.id.setAtmospherePressure://15.3 0x01E0+0xAB01
                new Thread(() -> {
                    LogUtils.e("我是线程 1 = " + Thread.currentThread().getId());
                    AtmosphereQuery atmosphereQuery = new AtmosphereQuery();
                    atmosphereQuery.setPressure(23);
                    atmosphereQuery.setUnit(1);
                    atmosphereQuery.setPressureDecimal(2);
                    Response<?> response2 = mUteBleConnection.setAtmospherePressure(atmosphereQuery);
                    LogUtils.e("setAtmospherePressure response =" + new Gson().toJson(response2));
                }).start();
                break;
            case R.id.setTemperatureUnit://15.5 0x01E0+0xAB02
                response = mUteBleConnection.setTemperatureUnit(TodayWeatherConfig.TEMPERATURE_UNIT_CENTIGRADE);
                LogUtils.e("setTemperatureUnit response =" + new Gson().toJson(response));
                break;
            case R.id.setWeatherErrorInfoOld:
//                0：网络错误；1：定位失败；2：关闭天气推送
//                response = mUteBleConnection.setWeatherErrorInfoOld(WeatherErrorConfig.ERROR_TYPE_POSITION);
//                LogUtils.e("setWeatherErrorInfoOld response =" + new Gson().toJson(response));
                testCmd();
                break;
            case R.id.setFutureWeather://15.8 01E0 ABAB
                FutureWeatherConfig futureWeatherConfig = new FutureWeatherConfig();
                List<FutureWeatherConfig.HourWeather> hourWeatherList = new ArrayList<>();
                for (int i = 0; i < 24; i++) {
                    FutureWeatherConfig.HourWeather hourWeather = new FutureWeatherConfig.HourWeather();
                    hourWeather.setPhenomenon(1 + i);
                    hourWeather.setTemperature(32 + i);
                    hourWeather.setTimestamp((int) (System.currentTimeMillis() / 1000));
                    hourWeatherList.add(hourWeather);
                }
                futureWeatherConfig.setHourWeatherList(hourWeatherList);


                List<FutureWeatherConfig.DayWeather> dayWeatherList = new ArrayList<>();
                for (int i = -1; i < 7; i++) {
                    FutureWeatherConfig.DayWeather dayWeather = new FutureWeatherConfig.DayWeather();
                    int timestamp = (int) (System.currentTimeMillis() / 1000) + i * (24 * 60 * 60);
                    String time = CalendarUtils.timesStampToDate(timestamp);
                    LogUtils.e("setFutureWeather time =" + time);
                    dayWeather.setTimestamp(timestamp);
                    dayWeather.setPhenomenon(2 + i);
                    dayWeather.setHighestTemperature(32 + i);
                    dayWeather.setLowestTemperature(15 + i);
                    dayWeather.setSunriseTime(timestamp);
                    dayWeather.setSunsetTime(timestamp);
                    dayWeather.setMoonRiseTime(timestamp);
                    dayWeather.setMoonSetTime(timestamp);
                    dayWeather.setMoonPhase(3 + i);
                    dayWeatherList.add(dayWeather);
                }
                futureWeatherConfig.setDayWeatherList(dayWeatherList);
                int timeStamp = (int) (System.currentTimeMillis() / 1000);
                futureWeatherConfig.setWeatherUpdateTimeStamp(timeStamp);
                response = mUteBleConnection.setFutureWeather(futureWeatherConfig);
                LogUtils.e("setFutureWeather response =" + new Gson().toJson(response));
                break;
            case R.id.setFutureWeatherCapability:
                //0x01：未来天气；0x02：日出日落，月相，潮汐；0x03：两者都支持
                int FUTURE_WEATHER = 1;
                int SUN_MOON_TIDE = 2;
                List<Integer> list = new ArrayList<>();
                list.add(FUTURE_WEATHER);
                list.add(SUN_MOON_TIDE);
                response = mUteBleConnection.setFutureWeatherCapability(list);
                LogUtils.e("setFutureWeatherCapability  response =" + new Gson().toJson(response));
                break;
            case R.id.getFutureWeatherSupport://15.10 01E0 AA01
                response = mUteBleConnection.getFutureWeatherSupport();
                LogUtils.e("getFutureWeatherSupport response =" + new Gson().toJson(response));
                break;
            case R.id.setWeatherErrorInfo://15.12 01E0 AB03
//                0：网络错误；1：定位失败；2：关闭天气推送
                WeatherErrorConfig weatherErrorConfig = new WeatherErrorConfig();
                weatherErrorConfig.setErrorInfoType(WeatherErrorConfig.ERROR_TYPE_POSITION);
                response = mUteBleConnection.setWeatherErrorInfo(weatherErrorConfig);
                LogUtils.e("setWeatherErrorInfo response =" + new Gson().toJson(response));
                break;
            case R.id.setTodayWeather:
//                0：网络错误；1：定位失败；2：关闭天气推送
                TodayWeatherConfig todayWeatherConfig = new TodayWeatherConfig();
                todayWeatherConfig.setPm25(36);
                todayWeatherConfig.setCityName("深圳市福田区");
                todayWeatherConfig.setAqi(123);
                todayWeatherConfig.setCurrentTemperature(32);
                todayWeatherConfig.setHighest(-35);
                todayWeatherConfig.setLowest(-25);
                todayWeatherConfig.setWind(TodayWeatherConfig.WIND_DIRECTION_EAST, TodayWeatherConfig.WIND_LEVEL_SIX_TO_SEVEN);
                todayWeatherConfig.setUnit(TodayWeatherConfig.TEMPERATURE_UNIT_CENTIGRADE);
                todayWeatherConfig.setPhenomenon(WeatherPhenomenonType.HEAVY_RAIN_TO_STORM);
                todayWeatherConfig.setPublishTime((int) (System.currentTimeMillis() / 1000));
                response = mUteBleConnection.setTodayWeather(todayWeatherConfig);
                LogUtils.e("setTodayWeather response =" + new Gson().toJson(response));
                break;
            case R.id.getTemperatureUnit:
                response = mUteBleConnection.getTemperatureUnit();
                LogUtils.e("getTemperatureUnit response =" + new Gson().toJson(response));
                break;
        }
    }


    private void setAtmospherePressure() {//15.3 0x01E0+0xAB01
        AtmosphereQuery atmosphereQuery = new AtmosphereQuery();
        atmosphereQuery.setPressure(23);
        atmosphereQuery.setUnit(1);
        atmosphereQuery.setPressureDecimal(2);
        LogUtils.e("setAtmospherePressure");
        Response<?> response = mUteBleConnection.setAtmospherePressure(atmosphereQuery);
        LogUtils.e("setAtmospherePressure response =" + new Gson().toJson(response));
    }

    private void setFutureWeather() {//15.8
        FutureWeatherConfig futureWeatherConfig = new FutureWeatherConfig();
        List<FutureWeatherConfig.HourWeather> hourWeatherList = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            FutureWeatherConfig.HourWeather hourWeather = new FutureWeatherConfig.HourWeather();
            hourWeather.setPhenomenon(1 + i);
            hourWeather.setTemperature(32 + i);
            hourWeather.setTimestamp((int) (System.currentTimeMillis() / 1000));
            hourWeatherList.add(hourWeather);
        }
        futureWeatherConfig.setHourWeatherList(hourWeatherList);


        List<FutureWeatherConfig.DayWeather> dayWeatherList = new ArrayList<>();
        for (int i = -1; i < 7; i++) {
            FutureWeatherConfig.DayWeather dayWeather = new FutureWeatherConfig.DayWeather();
            int timestamp = (int) (System.currentTimeMillis() / 1000) + i * (24 * 60 * 60);
            String time = CalendarUtils.timesStampToDate(timestamp);
//            LogUtils.e("setFutureWeather time =" + time);
            dayWeather.setTimestamp(timestamp);
            dayWeather.setPhenomenon(2 + i);
            dayWeather.setHighestTemperature(32 + i);
            dayWeather.setLowestTemperature(15 + i);
            dayWeather.setSunriseTime(timestamp);
            dayWeather.setSunsetTime(timestamp);
            dayWeather.setMoonRiseTime(timestamp);
            dayWeather.setMoonSetTime(timestamp);
            dayWeather.setMoonPhase(3 + i);
            dayWeatherList.add(dayWeather);
        }
        futureWeatherConfig.setDayWeatherList(dayWeatherList);
        int timeStamp = (int) (System.currentTimeMillis() / 1000);
        futureWeatherConfig.setWeatherUpdateTimeStamp(timeStamp);
        LogUtils.e("setFutureWeather");
        Response<?> response = mUteBleConnection.setFutureWeather(futureWeatherConfig);
        LogUtils.e("setFutureWeather response =" + new Gson().toJson(response));
    }

    private void setTemperatureUnit() {//15.5
        LogUtils.e("setTemperatureUnit");
        Response<?> response = mUteBleConnection.setTemperatureUnit(TodayWeatherConfig.TEMPERATURE_UNIT_CENTIGRADE);
        LogUtils.e("setTemperatureUnit response =" + new Gson().toJson(response));
    }

    private void setTodayWeather() {//15.1
        TodayWeatherConfig todayWeatherConfig = new TodayWeatherConfig();
        todayWeatherConfig.setPm25(36);
        todayWeatherConfig.setCityName("深圳市福田区");
        todayWeatherConfig.setAqi(123);
        todayWeatherConfig.setCurrentTemperature(32);
        todayWeatherConfig.setHighest(35);
        todayWeatherConfig.setLowest(25);
        todayWeatherConfig.setWind(TodayWeatherConfig.WIND_DIRECTION_EAST, TodayWeatherConfig.WIND_LEVEL_SIX_TO_SEVEN);
        todayWeatherConfig.setUnit(TodayWeatherConfig.TEMPERATURE_UNIT_CENTIGRADE);
        todayWeatherConfig.setPhenomenon(WeatherPhenomenonType.HEAVY_RAIN_TO_STORM);
        todayWeatherConfig.setPublishTime((int) (System.currentTimeMillis() / 1000));
        LogUtils.e("setTodayWeather");
        Response<?> response = mUteBleConnection.setTodayWeather(todayWeatherConfig);
        LogUtils.e("setTodayWeather response =" + new Gson().toJson(response));
    }

    private void setWeatherErrorInfo() {//15.12 01E0 AB03
        LogUtils.e("setWeatherErrorInfo");
        WeatherErrorConfig weatherErrorConfig = new WeatherErrorConfig();
        weatherErrorConfig.setErrorInfoType(WeatherErrorConfig.ERROR_TYPE_POSITION);
        Response<?> response = mUteBleConnection.setWeatherErrorInfo(weatherErrorConfig);
        LogUtils.e("setWeatherErrorInfo response =" + new Gson().toJson(response));
    }

    private void getFutureWeatherSupport() {//15.10
        LogUtils.e("getFutureWeatherSupport");
        Response<?> response = mUteBleConnection.getFutureWeatherSupport();
        LogUtils.e("getFutureWeatherSupport response =" + new Gson().toJson(response));
    }

    private void setTimeClock() {// 1.5
        int timeSeconds = (int) (System.currentTimeMillis() / 1000);
        int timeZone = 8;
        int minuteOffset = 0;
        TimeClock timeClock1 = new TimeClock();
        timeClock1.setTimeSeconds(timeSeconds);
        timeClock1.setTimeZone(timeZone);
        timeClock1.setMinuteOffset(minuteOffset);
        LogUtils.e("setTimeClock");
        Response<?> response = mUteBleConnection.setTimeClock(timeClock1);
        LogUtils.e("setTimeClock  response = " + new Gson().toJson(response));
    }

    private void getTimeClock() {// 1.6
        LogUtils.e("getTimeClock");
        Response<?> response = mUteBleConnection.getTimeClock();
        LogUtils.e("getTimeClock  response = " + new Gson().toJson(response));
    }

    private void setAlarmList() {// 8.1 D
        List<Alarm> listAlarm = new ArrayList<>();
        for (int i = 1; i < 6; i++) {
            Alarm alarm = new Alarm();
            alarm.setIndex(i);
            List<Integer> cycleList = List.of(WeekCycle.MONDAY, WeekCycle.TUESDAY, WeekCycle.WEDNESDAY, WeekCycle.THURSDAY, WeekCycle.FRIDAY, WeekCycle.SATURDAY, WeekCycle.SUNDAY);//(周一到周日）
            alarm.setCycleList(cycleList);
            alarm.setHour(8 + i);
            alarm.setMinute(1 + i);
            alarm.setEnable(true);
            alarm.setName("我的闹钟" + i);
            listAlarm.add(alarm);
        }
        LogUtils.e("setAlarmList");
        Response<?> response = mUteBleConnection.setAlarmList(listAlarm);
        LogUtils.e("setAlarmList response =" + new Gson().toJson(response));
    }


    private void downloadStressDataFile() {//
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
    }

    private void setHeartRateZone() {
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
        LogUtils.e("setHeartRateZone");
        Response<?> response = mUteBleConnection.setHeartRateZone(config);
        LogUtils.e("setHeartRateZone response =" + new Gson().toJson(response));
    }

    private void setAppMenstrualModifyTime() {
        int modifyTime = (int) (System.currentTimeMillis() / 1000);
        LogUtils.e("setAppMenstrualModifyTime");
        Response<?> response = mUteBleConnection.setAppMenstrualModifyTime(modifyTime);
        LogUtils.e("setAppMenstrualModifyTime response =" + new Gson().toJson(response));
    }

    private void downloadSciSleepFile() {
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
    }

    private void setMotionGoal() {
        MotionGoalConfig mMotionGoalConfig = new MotionGoalConfig();
        mMotionGoalConfig.setMotionType(MotionTypes.MOTION_TYPE_WALK);
        mMotionGoalConfig.setGoalType(MotionGoalConfig.GOAL_DAY);
        mMotionGoalConfig.setGoalStep(10000);
        mMotionGoalConfig.setGoalCalorie(253);
        mMotionGoalConfig.setGoalDistance(2400);
        mMotionGoalConfig.setGoalDuration(60 * 10);

//        LogUtils.e("开始发送 运动目标 01C1");
        LogUtils.e("setMotionGoal");
        Response<?> response = mUteBleConnection.setMotionGoal(mMotionGoalConfig);
        LogUtils.e("setMotionGoal response =" + new Gson().toJson(response));
    }

    private void testCmd() {
        new Thread(() -> {
            LogUtils.e("我是线程 1 = " + Thread.currentThread().getId());
//            setMotionGoal();
//            setHeartRateZone();
            getTimeClock();
//            getFutureWeatherSupport();
//            setTime();
        }).start();
        new Thread(() -> {
            LogUtils.e("我是线程 2 = " + Thread.currentThread().getId());
//            setFutureWeather();
            getTimeClock();
        }).start();
        new Thread(() -> {
            LogUtils.e("我是线程 3 = " + Thread.currentThread().getId());
//            setAlarmList();
            getTimeClock();
        }).start();

    }
}