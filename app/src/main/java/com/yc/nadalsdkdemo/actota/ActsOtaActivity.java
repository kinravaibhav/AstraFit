package com.yc.nadalsdkdemo.actota;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.molihuan.pathselector.PathSelector;
import com.molihuan.pathselector.entity.FileBean;
import com.molihuan.pathselector.fragment.BasePathSelectFragment;
import com.molihuan.pathselector.listener.CommonItemListener;
import com.molihuan.pathselector.utils.MConstants;
import com.yc.nadalsdk.bean.UteServerVersion;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleDevice;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdk.utils.open.UteOtaUtils;
import com.yc.nadalsdk.watchface.open.HttpDownloader;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.utils.NetworkUtils;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

import static com.yc.nadalsdkdemo.actota.ActsOtaUtil.OTA_STATE_TRANSFERRED;
import static com.yc.nadalsdkdemo.actota.ActsOtaUtil.OTA_STATE_TRANSFERRING;
import static com.yc.nadalsdkdemo.actota.ActsOtaUtil.OTA_STATE_UNKNOWN;


public class ActsOtaActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = "ACTSOTA--";
    private Context mContext;
    private List<String> needPermission;
    private String[] permissionArray = new String[]{
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.READ_PHONE_STATE,
    };
    private static final int REQUEST_PERMISSION_CODE = 4;


    private Button bt_start_ota;
    private Button bt_stop_ota;
    private TextView tv_progress;
    private TextView tv_file;
    private Button bt_select_file;
    private Button bt_server_firmware_version;
    private Button bt_start_download;
    private String mBinFilePath = "/storage/emulated/0/Android/data/com.yc.utesdkdemo/files/";//change to your path
    private final String downLoadFileName = "AT325.bin";//change to your file name

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_acts_ota);
        mContext = getApplicationContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            askMultiplePermission();
        }
        mBinFilePath = MyApplication.getContext().getExternalFilesDir(null).getAbsolutePath() + File.separator;
        bt_start_ota = findViewById(R.id.bt_start_ota);
        bt_start_ota.setOnClickListener(this);
        bt_stop_ota = findViewById(R.id.bt_stop_ota);
        bt_stop_ota.setOnClickListener(this);
        tv_progress = findViewById(R.id.tv_progress);
        bt_select_file = findViewById(R.id.bt_select_file);
        bt_select_file.setOnClickListener(this);
        tv_file = findViewById(R.id.tv_file);
        bt_server_firmware_version = findViewById(R.id.bt_server_firmware_version);
        bt_server_firmware_version.setOnClickListener(this);
        bt_start_download = findViewById(R.id.bt_start_download);
        bt_start_download.setOnClickListener(this);
        ActsOtaUtil.getInstance(mContext).registerBroadcastReceiver();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bt_start_ota:
                //服务器下载文件
//                ActsOtaUtil.getInstance(mContext).startOTA(mBinFilePath + downLoadFileName, mBleOTAListener);
                //本地选择文件
                ActsOtaUtil.getInstance(mContext).startOTA(filePath, mBleOTAListener);
                break;
            case R.id.bt_stop_ota:
                ActsOtaUtil.getInstance(mContext).cancelOTA();
                break;
            case R.id.bt_select_file:
                onFilePick();
                break;
            case R.id.bt_server_firmware_version:
                if (!NetworkUtils.getInstance().isNetworkAvailable()) {
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.network_disable));
                    return;
                }
                //获取固件版本前，请先调用mUteBleConnection.getDeviceInfo(info)，获取设备版本相关信息
                String deviceFirmwareVersion = SPUtil.getInstance().getDeviceFirmwareVersion();
                if (deviceFirmwareVersion.equals("0")) {
                    ToastUtil.showToast("请先获取固件版本号");
                    return;
                }
                LogUtils.i("deviceFirmwareVersion =" + deviceFirmwareVersion);
                String languageType = StringUtil.getInstance().getPhoneLanguage();
                getUteBtServerVersion(deviceFirmwareVersion, languageType);
                break;
            case R.id.bt_start_download:
                if (!NetworkUtils.getInstance().isNetworkAvailable()) {
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.network_disable));
                    return;
                }
                if (mUrlPath != null) {
                    startDownloadBinFile(mUrlPath, mBinFilePath, downLoadFileName);
                }

                break;
        }
    }

    private BleOTAListener mBleOTAListener = new BleOTAListener() {
        @Override
        public void onOtaStatus(int state) {
            LogUtils.i("ACT--onOtaStatus=" + state);
            switch (state) {
                case OTA_STATE_UNKNOWN:
                    LogUtils.i("ACT OTA ---未知");
                    onOTAError(0, "STATE_UNKNOWN");
                    break;
                case OTA_STATE_TRANSFERRING:
                    LogUtils.i("ACT OTA ---升级中");
                    break;
                case OTA_STATE_TRANSFERRED:
                    LogUtils.i("ACT OTA ---升级完成");
                    mHandler.sendEmptyMessage(STATE_TRANSFERRED_MSG);
                    break;
            }
        }

        @Override
        public void onOTAProgress(int progress) {
            LogUtils.i("ACT--onOTAProgress=" + progress);
            progressT = progress;
            mHandler.sendEmptyMessage(UPDATE_PROGRESS_MSG);
        }

        @Override
        public void onOTAError(int errCode, String errMsg) {
            LogUtils.i("ACT--onOTAError=" + errCode + ",errMsg=" + errMsg);
            mHandler.sendEmptyMessage(UPDATE_ERROR_MSG);
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LogUtils.i(TAG, "onDestroy");
        ActsOtaUtil.getInstance(mContext).unregisterBroadcastReceiver();
    }


    public void askMultiplePermission() {
        needPermission = new ArrayList<>();
        for (String permissionName :
                permissionArray) {
            if (!checkIsAskPermission(this, permissionName)) {
                needPermission.add(permissionName);
            }
        }
        if (needPermission.size() > 0) {
            //开始申请权限
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.ACCESS_COARSE_LOCATION)) {
                // Show an expanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                Toast.makeText(this, "使用蓝牙需要打开定位权限！", Toast.LENGTH_LONG);
            } else {
                ActivityCompat.requestPermissions(this, needPermission.toArray(new String[needPermission.size()]), REQUEST_PERMISSION_CODE);
            }
        } else {
            //获取数据
        }
    }

    public boolean checkIsAskPermission(Context context, String permission) {
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
            return false;
        } else {
            return true;
        }
    }

    private final int UPDATE_PROGRESS_MSG = 11;
    private final int UPDATE_ERROR_MSG = 22;
    private final int STATE_TRANSFERRED_MSG = 23;
    private int progressT = 0;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);

            switch (msg.what) {
                case UPDATE_PROGRESS_MSG:
                    tv_progress.setText(progressT + "%");
                    break;
                case STATE_TRANSFERRED_MSG:
                    tv_progress.setText("升级完成");
                    break;
                case UPDATE_ERROR_MSG:
                    tv_progress.setText("升级失败");
                    break;
            }
        }
    };

    private String filePath = "";

    public void onFilePick() {
        //如果没有权限会自动申请权限
        PathSelector.build(this, MConstants.BUILD_DIALOG)//Dialog构建方式
                .setMorePopupItemListeners(
                        new CommonItemListener("OK") {
                            @Override
                            public boolean onClick(View v, TextView tv, List<FileBean> selectedFiles, String currentPath, BasePathSelectFragment pathSelectFragment) {
                                //取消dialog弹窗
                                pathSelectFragment.dismiss();

                                for (FileBean fileBean : selectedFiles) {
                                    LogUtils.v(TAG, "file_sel:" + fileBean.getPath());
                                    filePath = fileBean.getPath();
                                    updateTextView(tv_file, getPathFileName(filePath));
                                }

                                return false;
                            }
                        }
                )
                .show();//开始构建
    }


    void updateTextView(final TextView view, final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                view.setText(text);
            }
        });
    }


    private String getPathFileName(String path) {
        int pos = path.lastIndexOf('/');
        if (pos == -1)
            return "";
        int length = path.length();
        if (length < (pos + 1))
            return "";
        String fileName = path.substring(pos + 1, length);
//        getLocalVersion(path);
        return fileName;
    }

    private String mUrlPath = "";//下载地址URL

    @SuppressLint("CheckResult")
    private void getUteBtServerVersion(String versionName, String languageType) {
        try {
            Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                UteServerVersion info = UteOtaUtils.getInstance().getUteBtServerVersion(versionName, languageType);
                return info;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                UteServerVersion info = v;
                int flag = info.getFlag();
                LogUtils.i("getUteBtServerVersion flag =" + flag);
                LogUtils.d("getUteBtServerVersion =" + new Gson().toJson(info));
                if (flag > 0) {
                    ToastUtil.showToast("服务器有可升级的固件版本");
                    LogUtils.d("服务器有可升级的固件版本");
                    mUrlPath = info.getFileUrl();
                } else {
                    ToastUtil.showToast("服务器没有可升级的固件版本");
                    LogUtils.d("服务器没有可升级的固件版本");
                }

            }, v -> {
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("CheckResult")
    private void startDownloadBinFile(String urlPath, String path, String fileName) {
        try {
            Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                int status = HttpDownloader.downloadFile(urlPath, path, fileName);
                return status;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                if (v == 0) {
                    LogUtils.d("startDownloadBinFile 下载成功");
                    ToastUtil.showToast("下载成功");
                } else {
                    LogUtils.d("startDownloadBinFile 下载失败");
                    ToastUtil.showToast("下载失败");
                }

            }, v -> {
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
