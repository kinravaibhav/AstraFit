package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.OfflineMapFileStatus;
import com.yc.nadalsdk.bean.OfflineMapServiceProvider;
import com.yc.nadalsdk.bean.OfflineMapStoragePath;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.OfflineMapFileInfo;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.GBUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityOfflineMapBinding;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;

public class OfflineMapActivity extends BaseActivity<ActivityOfflineMapBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private int mPercent = 0;
    private int mLastPercent = 0;
    private String testFileName = "南山区";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.queryOfflineMapAuthStatus, R.id.queryDeviceId,
                R.id.queryAllExistMapDirectoryNames, R.id.queryDeviceDirectoryConfig,
                R.id.queryDeviceMapFreeSpace, R.id.setOfflineMapAuthCode,
                R.id.syncOfflineMapFile, R.id.deleteOfflineMapFile,
                R.id.calAllFilesInFolderCrc32, R.id.queryMapServiceProvider,
                R.id.setOfflineMapLicense, R.id.queryMapStoragePath});
        initHandler();
    }

    @Override
    protected ActivityOfflineMapBinding getViewBinding(LayoutInflater inflater) {
        return ActivityOfflineMapBinding.inflate(inflater);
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

            case R.id.queryOfflineMapAuthStatus:
                response = mUteBleConnection.queryOfflineMapAuthStatus();
                LogUtils.e("queryOfflineMapAuthStatus response =" + new Gson().toJson(response));
                break;
            case R.id.queryDeviceId:
                response = mUteBleConnection.queryDeviceId();
                LogUtils.e("queryDeviceId response =" + new Gson().toJson(response));
                break;
            case R.id.queryAllExistMapDirectoryNames: {
                response = mUteBleConnection.queryAllExistMapDirectoryNames();
                LogUtils.e("queryAllExistMapDirectoryNames response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryDeviceDirectoryConfig: {
                String directoryName = testFileName;
                response = mUteBleConnection.queryDeviceDirectoryConfig(directoryName);
                LogUtils.e("queryDeviceDirectoryConfig response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryDeviceMapFreeSpace:
                response = mUteBleConnection.queryDeviceMapFreeSpace();
                long mFreeSpace = (long) response.getData();
                LogUtils.e("queryDeviceMapFreeSpace mFreeSpace =" + new Gson().toJson(mFreeSpace));
                break;
            case R.id.queryMapServiceProvider:
                response = mUteBleConnection.queryMapServiceProvider();
                OfflineMapServiceProvider provider = (OfflineMapServiceProvider) response.getData();
                LogUtils.e("queryMapServiceProvider mFreeSpace =" + new Gson().toJson(provider));
                break;
            case R.id.queryMapStoragePath:
                response = mUteBleConnection.queryMapStoragePath();
                OfflineMapStoragePath path = (OfflineMapStoragePath) response.getData();
                LogUtils.e("queryMapStoragePath path =" + new Gson().toJson(path));
                break;
            case R.id.setOfflineMapAuthCode: {
                //(64byte)
                byte[] authCode = GBUtils.getInstance().hexStringToBytes("3085BCF2E4550D23000100032E107D789DE51B1283DAF2097802B756DBE500003085BCF2E4550D23000100032E107D789DE51B1283DAF2097802B756DBE50000");
                response = mUteBleConnection.setOfflineMapAuthCode(authCode);
                LogUtils.e("setOfflineMapAuthCode response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncOfflineMapFile: {
                FileService.Callback mCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
//                        LogUtils.e("onProgress onProgress =" + progress + ",total =" + total);
                        mPercent = 100 * progress / total;
                        if (mLastPercent != mPercent) {
//                            LogUtils.e("Syncing " + mPercent + "%");
                            Message message = new Message();
                            message.what = SYNCING_MSG;
                            message.arg1 = mPercent;
                            mHandler.sendMessage(message);
                            mLastPercent = mPercent;
                        }
                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("onCompleted");
                        Message message = new Message();
                        message.what = SYNC_FINISH_MSG;
                        mHandler.sendMessage(message);
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        String error = "onFail code =" + code + ",throwable =" + throwable.getMessage();
                        LogUtils.e(error);
                        Message message = new Message();
                        message.what = SYNC_FAIL_MSG;
                        message.obj = error;
                        mHandler.sendMessage(message);
                    }
                };
                //文件夹路径
                String phoneFolder = MyApplication.getContext().getExternalFilesDir(null) + "/map/" + testFileName;
                File phonefolderFile = new File(phoneFolder);
                OfflineMapFileInfo offlineMapFileInfo = new OfflineMapFileInfo();
                offlineMapFileInfo.setDeviceDirectoryName("Map/map/" + testFileName + ".ulz4");
                offlineMapFileInfo.setPhonefolderFile(phonefolderFile);
                response = mUteBleConnection.syncOfflineMapFile(offlineMapFileInfo, mCallback);
                LogUtils.e("syncOfflineMapFile response =" + new Gson().toJson(response));
                OfflineMapFileStatus offlineMapFileStatus = (OfflineMapFileStatus) response.getData();
                if (offlineMapFileStatus.getStatus() == OfflineMapFileStatus.SUCCESS) {
                    Message message = new Message();
                    message.what = START_SYNC_MSG;
                    mHandler.sendMessage(message);
                }
            }
            break;
            case R.id.deleteOfflineMapFile:
//                response = mUteBleConnection.deleteOfflineMapFile("Map/map/nanshan.ulz4");
                response = mUteBleConnection.deleteOfflineMapFile("Map/map/" + testFileName);
                LogUtils.e("deleteOfflineMapFile response =" + new Gson().toJson(response));
                break;
            case R.id.calAllFilesInFolderCrc32:
                String phonefolder = MyApplication.getContext().getExternalFilesDir(null) + "/map/" + testFileName;
                File phonefolderFile = new File(phonefolder);
                byte[] directoryNameCrc = mUteBleConnection.calAllFilesInFolderCrc32(phonefolderFile);
                LogUtils.e("calAllFilesInFolderCrc32 directoryNameCrc =" + new Gson().toJson(directoryNameCrc));
                break;
            case R.id.setOfflineMapLicense:
                String license = "{\"data\":{\"expired\":\"1794620448000\",\"license\":\"YgcwlZqN9beXVT9mm0ddekTE9E5doZ6wwH31lCEMCBeQKNwrKpFDvJE4Dn4O6F5Lm1p31fF3aJ2uXMQ0snFFc6sZlUByJaJgA5EfpW3I7E5agwcCddpuRj7oHbuKn7qxR\"}";
                response = mUteBleConnection.setOfflineMapLicense(license);
                LogUtils.e("setOfflineMapLicense response =" + new Gson().toJson(response));
                break;

            default:
                break;

        }
    }

    private final int START_SYNC_MSG = 1;
    private final int SYNCING_MSG = 2;
    private final int SYNC_FINISH_MSG = 3;
    private final int SYNC_FAIL_MSG = 4;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case START_SYNC_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing));

                    break;
                case SYNCING_MSG:
                    int percent = msg.arg1;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing) + " " + percent + "%");
                    break;
                case SYNC_FINISH_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_finish));
                    break;
                case SYNC_FAIL_MSG:
                    String error = (String) msg.obj;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_fail) + "," + error);
                    break;
                default:
                    break;
            }
        }
    };
}