package com.yc.nadalsdkdemo.smartglasses;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.ActivateWarrantyTimeConfig;
import com.yc.nadalsdk.bean.smart.DeviceResetConfig;
import com.yc.nadalsdk.bean.smart.DeleteGlassesFilesByName;
import com.yc.nadalsdk.bean.smart.DeleteGlassesFilesByType;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.TimeClock;
import com.yc.nadalsdk.bean.TimeDisplay;
import com.yc.nadalsdk.bean.smart.HeadsetAccountConfig;
import com.yc.nadalsdk.bean.smart.SmartAuthorizationCode;
import com.yc.nadalsdk.bean.smart.VideoParametersInfo;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.smart.GlassesHeadsetRecordingState;
import com.yc.nadalsdk.constants.smart.GlassesRecordDirection;
import com.yc.nadalsdk.constants.smart.GlassesState;
import com.yc.nadalsdk.constants.smart.HeadsetBrightnessLevel;
import com.yc.nadalsdk.constants.smart.HeadsetSoundMode;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.GBUtils;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivitySmartGlassesBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class SmartGlassesActivity extends BaseActivity<ActivitySmartGlassesBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.smartSetTimeClock, R.id.smartSetTimeDisplay, R.id.smartGetTimeClock,
                R.id.smartGetDeviceInfo, R.id.smartGetBatteryInfo, R.id.smartSetDeviceMac,
                R.id.smartSetDeviceBluetoothName, R.id.smartSetDeviceSN, R.id.smartSetDeviceWarrantyTime,
                R.id.smartGetDeviceWiFiInfo, R.id.smartSetDeviceWiFiSwitch,
                R.id.smartSetDeviceWiFiSSID, R.id.smartSetDeviceWiFiPassword,
                R.id.getGlassesInfo, R.id.setGlassesState, R.id.setGlassesRecordingDirection,
                R.id.setGlassesRecordingDuration, R.id.deleteGlassesFilesByType, R.id.deleteGlassesFilesByName,R.id.glassesDeviceResetOperation,
                R.id.getHeadsetInfo, R.id.setHeadsetSoundMode, R.id.setHeadsetBrightnessLevel, R.id.headsetDeviceResetOperation,
                R.id.setHeadsetAccount, R.id.toggleGlassesVideoRecording, R.id.triggerGlassesPhotoCapture,R.id.notifyMediaSyncCompleted, R.id.toggleHeadsetAudioRecording
                ,R.id.setVideoParameters,R.id.queryVideoParameters,
                R.id.smartQueryOfflineVoiceInfo, R.id.smartSetAuthorizationCode, R.id.retryImageUpload, R.id.thirdPartyDataTransmitToBle, R.id.startAuthentication, R.id.setUpgradeIspFirmware}
        );

        initHandler();
    }

    @Override
    protected ActivitySmartGlassesBinding getViewBinding(LayoutInflater inflater) {
        return ActivitySmartGlassesBinding.inflate(inflater);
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

            case R.id.smartSetTimeClock:
                int timeSeconds = (int) (System.currentTimeMillis() / 1000);
                int timeZone = 8;
                int minuteOffset = 0;
                TimeClock timeClock = new TimeClock();
                timeClock.setTimeSeconds(timeSeconds);
                timeClock.setTimeZone(timeZone);
                timeClock.setMinuteOffset(minuteOffset);
                LogUtils.e("smartSetTimeClock  timeClock = " + new Gson().toJson(timeClock));
                response = mUteBleConnection.smartSetTimeClock(timeClock);
                LogUtils.e("smartSetTimeClock  response = " + new Gson().toJson(response));
                break;
            case R.id.smartSetTimeDisplay:
                TimeDisplay timeDisplay = new TimeDisplay();
                timeDisplay.setDateFormat(TimeDisplay.DATE_DD_MM_YYYY);
                timeDisplay.setTimeFormat(TimeDisplay.TIME_HOUR_24);
                response = mUteBleConnection.smartSetTimeDisplay(timeDisplay);
                LogUtils.e("smartSetTimeDisplay  response = " + new Gson().toJson(response));
                break;
            case R.id.smartGetTimeClock:
                response = mUteBleConnection.smartGetTimeClock();
                LogUtils.e("smartGetTimeClock  response = " + new Gson().toJson(response));

                break;
            case R.id.smartGetDeviceInfo:
                response = mUteBleConnection.smartGetDeviceInfo();
                LogUtils.e("smartGetDeviceInfo  response = " + new Gson().toJson(response));
                break;
            case R.id.smartGetBatteryInfo:
                response = mUteBleConnection.smartGetBatteryInfo();
                LogUtils.e("smartGetBatteryInfo  response = " + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceMac:
                String mac = "78:02:B7:39:8F:CD";
                response = mUteBleConnection.smartSetDeviceMac(mac);
                LogUtils.e("smartSetDeviceMac response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceBluetoothName:
                String bluetoothName = "ATA003";
                response = mUteBleConnection.smartSetDeviceBluetoothName(bluetoothName);
                LogUtils.e("smartSetDeviceBluetoothName response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceSN:
                String sn = "uteglyc123456789";
                response = mUteBleConnection.smartSetDeviceSN(sn);
                LogUtils.e("smartSetDeviceSN response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceWarrantyTime:
                int activationTime = (int) (System.currentTimeMillis() / 1000);
                ActivateWarrantyTimeConfig activateWarrantyTimeConfig = new ActivateWarrantyTimeConfig();
                activateWarrantyTimeConfig.setActivationTime(activationTime);
                activateWarrantyTimeConfig.setWarrantyTime(activationTime + (365 * 24 * 60 * 60));
                response = mUteBleConnection.smartSetDeviceWarrantyTime(activateWarrantyTimeConfig);
                LogUtils.e("smartSetDeviceWarrantyTime response =" + new Gson().toJson(response));
                break;
            case R.id.smartGetDeviceWiFiInfo:
                response = mUteBleConnection.smartGetDeviceWiFiInfo();
                LogUtils.e("smartGetDeviceWiFiInfo response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceWiFiSwitch:
                response = mUteBleConnection.smartSetDeviceWiFiSwitch(true);
                LogUtils.e("smartSetDeviceWiFiSwitch response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceWiFiSSID:
                String wiFiSSID = "uteWiFi01";
                response = mUteBleConnection.smartSetDeviceWiFiSSID(wiFiSSID);
                LogUtils.e("smartSetDeviceWiFiSSID response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetDeviceWiFiPassword:
                String wiFiPassword = "uteWiFi123456";
                response = mUteBleConnection.smartSetDeviceWiFiPassword(wiFiPassword);
                LogUtils.e("smartSetDeviceWiFiPassword response =" + new Gson().toJson(response));
                break;
            case R.id.getGlassesInfo:
                response = mUteBleConnection.getGlassesInfo();
                LogUtils.e("getGlassesInfo response =" + new Gson().toJson(response));
                break;
            case R.id.setGlassesState:
                response = mUteBleConnection.setGlassesState(GlassesState.STANDBY_MODE);
                LogUtils.e("setGlassesState response =" + new Gson().toJson(response));
                break;
            case R.id.setGlassesRecordingDirection:
                response = mUteBleConnection.setGlassesRecordingDirection(GlassesRecordDirection.VERTICAL_SCREEN);
                LogUtils.e("setGlassesRecordingDirection response =" + new Gson().toJson(response));
                break;
            case R.id.setGlassesRecordingDuration:
                int duration = 24 * 60 * 60;//24小时
                response = mUteBleConnection.setGlassesRecordingDuration(duration);
                LogUtils.e("setGlassesRecordingDuration response =" + new Gson().toJson(response));
                break;
            case R.id.deleteGlassesFilesByType:
                DeleteGlassesFilesByType deleteGlassesFilesByType = new DeleteGlassesFilesByType();
                deleteGlassesFilesByType.setTotalPictures(DeleteGlassesFilesByType.DELETE_YES);
                deleteGlassesFilesByType.setTotalRecordAudio(DeleteGlassesFilesByType.DELETE_YES);
                deleteGlassesFilesByType.setTotalRecordVideo(DeleteGlassesFilesByType.DELETE_NO);
                response = mUteBleConnection.deleteGlassesFilesByType(deleteGlassesFilesByType);
                LogUtils.e("deleteGlassesFilesByType response =" + new Gson().toJson(response));
                break;
            case R.id.deleteGlassesFilesByName:
                DeleteGlassesFilesByName deleteGlassesFilesByName = new DeleteGlassesFilesByName();
                deleteGlassesFilesByName.setFilesName("202508091201.mp4");
                //0表示失败，1表示成功，2表示文件不存在
                response = mUteBleConnection.deleteGlassesFilesByName(deleteGlassesFilesByName);
                int mDeleteByNameState = (int) response.getData();
                LogUtils.e("deleteGlassesFilesByName response =" + new Gson().toJson(response));
                break;
            case R.id.glassesDeviceResetOperation:
                DeviceResetConfig deviceResetConfig1 = new DeviceResetConfig();
                deviceResetConfig1.setConfig(DeviceResetConfig.FACTORY_RESET_AND_RESTART);
                response = mUteBleConnection.glassesDeviceResetOperation(deviceResetConfig1);
                LogUtils.e("glassesDeviceResetOperation response =" + new Gson().toJson(response));
                break;
            case R.id.toggleGlassesVideoRecording:
                response = mUteBleConnection.toggleGlassesVideoRecording(GlassesHeadsetRecordingState.RECORDING_STATE_START);
                LogUtils.e("toggleGlassesVideoRecording response =" + new Gson().toJson(response));
                break;
            case R.id.triggerGlassesPhotoCapture:
                response = mUteBleConnection.triggerGlassesPhotoCapture();
                LogUtils.e("triggerGlassesPhotoCapture response =" + new Gson().toJson(response));
                break;
            case R.id.notifyMediaSyncCompleted:
                response = mUteBleConnection.notifyMediaSyncCompleted();
                LogUtils.e("notifyMediaSyncCompleted response =" + new Gson().toJson(response));
                break;
            case R.id.setVideoParameters:
                VideoParametersInfo videoParametersInfo = new VideoParametersInfo();
                videoParametersInfo.setVideoWidth(240);
                videoParametersInfo.setVideoHeight(0);
                videoParametersInfo.setVideoFrameRate(16);
                response = mUteBleConnection.setVideoParameters(videoParametersInfo);
                LogUtils.e("setVideoParameters response =" + new Gson().toJson(response));
                break;
            case R.id.queryVideoParameters:
                response = mUteBleConnection.queryVideoParameters();
                LogUtils.e("queryVideoParameters response =" + new Gson().toJson(response));
                break;
            case R.id.getHeadsetInfo:
                response = mUteBleConnection.getHeadsetInfo();
                LogUtils.e("getHeadsetInfo response =" + new Gson().toJson(response));
                break;
            case R.id.setHeadsetSoundMode:
                response = mUteBleConnection.setHeadsetSoundMode(HeadsetSoundMode.ENHANCED_SOUND_MODE);
                LogUtils.e("setHeadsetSoundMode response =" + new Gson().toJson(response));
                break;
            case R.id.setHeadsetBrightnessLevel:
                response = mUteBleConnection.setHeadsetBrightnessLevel(HeadsetBrightnessLevel.BRIGHTNESS_LEVEL_2);
                LogUtils.e("setHeadsetBrightnessLevel response =" + new Gson().toJson(response));
                break;
            case R.id.headsetDeviceResetOperation:
                DeviceResetConfig deviceResetConfig2 = new DeviceResetConfig();
                deviceResetConfig2.setConfig(DeviceResetConfig.FACTORY_RESET_AND_RESTART);
                response = mUteBleConnection.headsetDeviceResetOperation(deviceResetConfig2);
                LogUtils.e("headsetDeviceResetOperation response =" + new Gson().toJson(response));
                break;
            case R.id.setHeadsetAccount:
                HeadsetAccountConfig headsetAccountConfig = new HeadsetAccountConfig();
                String userId = "e19d340fb9a9b09babd2c9a2c33ae203od";
                headsetAccountConfig.setCurrentHuid(userId);
                response = mUteBleConnection.setHeadsetAccount(headsetAccountConfig);
                LogUtils.e("setHeadsetAccount response =" + new Gson().toJson(response));
                break;
            case R.id.toggleHeadsetAudioRecording:
                response = mUteBleConnection.toggleHeadsetAudioRecording(GlassesHeadsetRecordingState.RECORDING_STATE_START);
                LogUtils.e("toggleHeadsetAudioRecording response =" + new Gson().toJson(response));
                break;
            case R.id.smartQueryOfflineVoiceInfo:
                response = mUteBleConnection.smartQueryOfflineVoiceInfo();
                LogUtils.e("smartQueryOfflineVoiceInfo response =" + new Gson().toJson(response));
                break;
            case R.id.smartSetAuthorizationCode:
                SmartAuthorizationCode authorizationCode = new SmartAuthorizationCode();
                authorizationCode.setType(SmartAuthorizationCode.ONLINE);
                authorizationCode.setAuthorizationCode("01234567890123456789");
                response = mUteBleConnection.smartSetAuthorizationCode(authorizationCode);
                LogUtils.e("smartSetAuthorizationCode response =" + new Gson().toJson(response));
                break;
            case R.id.retryImageUpload:
                response = mUteBleConnection.retryImageUpload();
                LogUtils.e("retryImageUpload response =" + new Gson().toJson(response));
                break;
            case R.id.thirdPartyDataTransmitToBle:
                String testDataStr = "11A4AAAA00AA010108AA020101AA0304100E0000AA042801020000030200000030200000030207820000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA04280102000003020000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA04280102000003020000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA04280102000003020000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA04280102000003020000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA04280102000003020000040200000502000006020000070800000004000000000808000000000000000011A4AAAA00AA010108AA020101AA0304100E0000AA042801020000030200000402000005020000060200000708000000040000000008080000000000000000";
                byte[] testData = GBUtils.getInstance().hexStringToBytes(testDataStr);
                response = mUteBleConnection.thirdPartyDataTransmitToBle(testData);
                LogUtils.e("thirdPartyDataTransmitToBle response =" + new Gson().toJson(response));
                break;
            case R.id.startAuthentication:
                response = mUteBleConnection.startAuthentication();
                LogUtils.e("startAuthentication response =" + new Gson().toJson(response));
                break;
            case R.id.setUpgradeIspFirmware:
                response = mUteBleConnection.setUpgradeIspFirmware();
                LogUtils.e("setUpgradeIspFirmware response =" + new Gson().toJson(response));
                break;
            default:
                break;

        }
    }

}