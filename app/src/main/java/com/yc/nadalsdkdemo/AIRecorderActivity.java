package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Notify;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.recorder.AudioRecordFile;
import com.yc.nadalsdk.bean.recorder.AudioRecordInfo;
import com.yc.nadalsdk.bean.recorder.AudioRecordStopInfo;
import com.yc.nadalsdk.bean.recorder.RequestAudioRecordFileInfo;
import com.yc.nadalsdk.bean.recorder.RequestDeleteAudioRecordFileInfo;
import com.yc.nadalsdk.bean.recorder.RequestSyncAudioRecordFileInfo;
import com.yc.nadalsdk.bean.recorder.ResultAudioRecordFileInfo;
import com.yc.nadalsdk.bean.recorder.ResultDeleteAudioRecordFileInfo;
import com.yc.nadalsdk.bean.recorder.SyncAudioDataInfo;
import com.yc.nadalsdk.bean.recorder.SyncAudioRecordFileStatus;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.ble.open.UteBleDevice;
import com.yc.nadalsdk.constants.NotifyType;
import com.yc.nadalsdk.constants.recorder.AudioRecordPauseResult;
import com.yc.nadalsdk.constants.recorder.AudioRecordResult;
import com.yc.nadalsdk.constants.recorder.DeleteFileResult;
import com.yc.nadalsdk.constants.recorder.FileStatusConstants;
import com.yc.nadalsdk.constants.recorder.FileTypeConstants;
import com.yc.nadalsdk.listener.DeviceNotifyListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityAiRecorderBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class AIRecorderActivity extends BaseActivity<ActivityAiRecorderBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private String mTestSessionId = "1765789954";
    private long mFileSize = 0;
    private boolean isRecording = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.appStartAudioRecord, R.id.appPauseAudioRecord, R.id.appContinueAudioRecord, R.id.appStopAudioRecord, R.id.queryAudioRecordFileLists, R.id.syncAudioRecordFile, R.id.stopSyncAudioRecordFile, R.id.deleteAudioRecordFile, R.id.getDeviceStorageInfo, R.id.resetDeviceFactory});
        initHandler();
        mUteBleConnection.setDeviceNotifyListener(mDeviceNotifyListener);
    }

    @Override
    protected ActivityAiRecorderBinding getViewBinding(LayoutInflater inflater) {
        return ActivityAiRecorderBinding.inflate(inflater);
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
            public void handleMessage(@NonNull Message msg) {
                callInterface(msg.what);
            }
        };
    }

    public void callInterface(int what) {
        Response<?> response;
        switch (what) {
            case R.id.appStartAudioRecord: {
                response = mUteBleConnection.appStartAudioRecord();
                isRecording = true;
                LogUtils.e("appStartAudioRecord response =" + new Gson().toJson(response));

                AudioRecordInfo audioRecordInfo = (AudioRecordInfo) response.getData();
                mTestSessionId = audioRecordInfo.getSessionId();
                LogUtils.e("appStartAudioRecord result =" + AudioRecordResult.getDescription(audioRecordInfo.getResult()));
            }

            break;
            case R.id.appPauseAudioRecord: {
                response = mUteBleConnection.appPauseAudioRecord(mTestSessionId);
                isRecording = true;
                LogUtils.e("appPauseAudioRecord response =" + new Gson().toJson(response));

                AudioRecordInfo audioRecordInfo = (AudioRecordInfo) response.getData();
                LogUtils.e("appPauseAudioRecord result =" + AudioRecordPauseResult.getDescription(audioRecordInfo.getResult()));
            }

            break;
            case R.id.appContinueAudioRecord: {
                response = mUteBleConnection.appContinueAudioRecord(mTestSessionId);
                isRecording = true;
                LogUtils.e("appContinueAudioRecord response =" + new Gson().toJson(response));

                AudioRecordInfo audioRecordInfo = (AudioRecordInfo) response.getData();
                LogUtils.e("appContinueAudioRecord result =" + AudioRecordResult.getDescription(audioRecordInfo.getResult()));
            }

            break;
            case R.id.appStopAudioRecord: {
                response = mUteBleConnection.appStopAudioRecord();
                isRecording = false;
                LogUtils.e("appStopAudioRecord response =" + new Gson().toJson(response));

                AudioRecordStopInfo audioRecordStopInfo = (AudioRecordStopInfo) response.getData();
                if (audioRecordStopInfo.getFileExist() == AudioRecordStopInfo.SAVED) {
                    LogUtils.e("appStopAudioRecord 已保存");
                    mFileSize = audioRecordStopInfo.getFileSize();
                } else if (audioRecordStopInfo.getFileExist() == AudioRecordStopInfo.UNSAVED) {
                    LogUtils.e("appStopAudioRecord 未保存");
                }
            }

            break;
            case R.id.queryAudioRecordFileLists: {
                long uid = 0x01;
                long start_session = 0;
                int only_one = 1;
                RequestAudioRecordFileInfo request = new RequestAudioRecordFileInfo(uid, start_session, only_one);
                response = mUteBleConnection.queryAudioRecordFileLists(request);
                LogUtils.e("queryAudioRecordFileLists response =" + new Gson().toJson(response));


                ResultAudioRecordFileInfo resultAudioRecordFileInfo = (ResultAudioRecordFileInfo) response.getData();
                if (resultAudioRecordFileInfo.getAudioRecordFiles() != null) {
                    for (AudioRecordFile file : resultAudioRecordFileInfo.getAudioRecordFiles()) {
                        LogUtils.e("queryAudioRecordFileLists fileType =" + FileTypeConstants.getDescription(file.getFileType()));
                    }
                }

            }
            break;
            case R.id.syncAudioRecordFile: {
                if (isRecording) {
                    syncAudioRecordFile(0, 1600);
                } else {
                    syncAudioRecordFile(0, mFileSize);
                }
            }
            break;
            case R.id.stopSyncAudioRecordFile:
                response = mUteBleConnection.stopSyncAudioRecordFile();
                LogUtils.e("stopSyncAudioRecordFile response =" + new Gson().toJson(response));
                break;
            case R.id.deleteAudioRecordFile: {
                RequestDeleteAudioRecordFileInfo request = new RequestDeleteAudioRecordFileInfo();
                request.setSessionId(mTestSessionId);
                request.setFileType(1);
                response = mUteBleConnection.deleteAudioRecordFile(request);
                LogUtils.e("deleteAudioRecordFile response =" + new Gson().toJson(response));

                ResultDeleteAudioRecordFileInfo resultDeleteAudioRecordFileInfo = (ResultDeleteAudioRecordFileInfo) response.getData();
                LogUtils.e("deleteAudioRecordFile result =" + DeleteFileResult.getDescription(resultDeleteAudioRecordFileInfo.getResult()));

            }
            break;
            case R.id.getDeviceStorageInfo: {
                response = mUteBleConnection.getDeviceStorageInfo();
                LogUtils.e("getDeviceStorageInfo response =" + new Gson().toJson(response));
            }
            break;
            case R.id.resetDeviceFactory: {
                response = mUteBleConnection.resetDeviceFactory();
                LogUtils.e("resetDeviceFactory response =" + new Gson().toJson(response));
            }
            break;

            default:
                break;

        }
    }

    /**
     * 同步离线录音文件时，输入0和文件大小
     * 实时同传时，输入开始位置和结束位置，每次同步1600个字节的数据
     * NotifyType.AI_RECORDER_SYNC_SECTION_DATA_NOTIFY 中每次回调开始位置和当次同步到的1600个字节的数据
     * 实时同传时，传入的start和end不能超过文件大小。在结束录音时有返回文件大小。结束录音的时候要结束同传,改为离线文件同步续传。
     * @param start
     * @param end
     */
    private void syncAudioRecordFile(long start, long end) {
        RequestSyncAudioRecordFileInfo request = new RequestSyncAudioRecordFileInfo();
        request.setSessionId(mTestSessionId);
        request.setStart(start);
        request.setEnd(end);
        request.setFileType(1);
        Response<?> response = mUteBleConnection.syncAudioRecordFile(request);
        LogUtils.e("syncAudioRecordFile response =" + new Gson().toJson(response));

        SyncAudioRecordFileStatus syncAudioRecordFileStatus = (SyncAudioRecordFileStatus) response.getData();
        LogUtils.e("syncAudioRecordFile fileStatus =" + FileStatusConstants.getDescription(syncAudioRecordFileStatus.getFileStatus()));
    }

    private final DeviceNotifyListener mDeviceNotifyListener = new DeviceNotifyListener() {
        @Override
        public void onNotify(@NonNull UteBleDevice device, @NonNull Notify notify) {
            int eventType = notify.getType();
            LogUtils.i("onNotify = " + eventType);
            switch (eventType) {
                case NotifyType.AI_RECORDER_SYNC_SECTION_DATA_NOTIFY:
                    SyncAudioDataInfo syncAudioDataInfo1 = (SyncAudioDataInfo) notify.getData();
//                    结束录音的时候要结束同传,改为离线文件同步续传。
                    long nextStart = syncAudioDataInfo1.getPosition();
                    long nextEnd;
                    if (isRecording) {
                        //每次同步1600字节
                        nextEnd = nextStart + 1600;
                    } else {
                        nextEnd = mFileSize;
                    }
                    LogUtils.e("syncAudioRecordFile nextStart =" + nextStart+"，nextEnd =" + nextEnd);
                    syncAudioRecordFile(nextStart, nextEnd);

                    break;
                case NotifyType.AI_RECORDER_SYNC_ALL_DATA_NOTIFY:
                    SyncAudioDataInfo syncAudioDataInfo2 = (SyncAudioDataInfo) notify.getData();
                    //最后的数据
                    break;
                case NotifyType.AI_RECORDER_ABORT_SYNC_DATA_NOTIFY:
                    SyncAudioDataInfo syncAudioDataInfo3 = (SyncAudioDataInfo) notify.getData();
                    //中止同步录音数据时，上报已同步的录音数据
                    break;
                default:
                    break;
            }
        }
    };
}