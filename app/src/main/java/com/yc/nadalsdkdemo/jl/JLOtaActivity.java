package com.yc.nadalsdkdemo.jl;

import android.bluetooth.BluetoothProfile;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.jieli.jl_bt_ota.model.base.BaseError;
import com.yc.nadalsdk.bean.JLOtaStateInfo;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityJlOtaBinding;


/**
 * @author jc.huang
 * @date 2024/3/1
 * 我司的蓝牙设备仅支持使用单备份OTA，单备份OTA会有两个流程, 下载loader 和 升级固件，下载loader完成时
 * 设备会自动重启并且蓝牙地址+1，APP重连需将地址+1再重连
 * 杰理OTA开发文档：https://doc.zh-jieli.com/Apps/Android/ota/zh-cn/master/framework/framework.html
 */
public class JLOtaActivity extends BaseActivity<ActivityJlOtaBinding> {
    private String TAG = "JLOTA--";
    public static final String DIRECT_UPGRADE_KEY = "direct_upgrade";
    /**
     * 升级文件路径，文件后缀名必须是.ufw
     */
    private String mFilePath = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addClickListener(new int[]{R.id.bt_start_ota, R.id.bt_stop_ota, R.id.bt_query_ota_status});
        mFilePath = MyApplication.getContext().getExternalFilesDir(null) + "/jlota" + "/JLR001AV000009_update.ufw";
//        mFilePath = MyApplication.getContext().getExternalFilesDir(null) + "/ota" + "/otaFileno.ufw";
        boolean isDirectUpgrade = getIntent().getBooleanExtra(DIRECT_UPGRADE_KEY, false);
        LogUtils.i(TAG, "isDirectUpgrade = " + isDirectUpgrade);
        if (isDirectUpgrade) {
            startJlOta(mFilePath);
        }

    }

    @Override
    protected ActivityJlOtaBinding getViewBinding(LayoutInflater inflater) {
        return ActivityJlOtaBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        switch (v.getId()) {
            case R.id.bt_start_ota:
                startJlOta(mFilePath);
                break;
            case R.id.bt_stop_ota:
                break;
            case R.id.bt_query_ota_status:
                Response<?> response =  UteBleClient.getUteBleClient().getUteBleConnection().queryJlOtaStatus();
                JLOtaStateInfo info = (JLOtaStateInfo) response.getData();
                LogUtils.i(TAG, "JLOtaStateInfo = " + new Gson().toJson(info));
                break;

        }
    }

    void updateTextView(final TextView view, final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                view.setText(text);
            }
        });
    }
    private JLOtaUtil mJLOtaUtil;

    private void startJlOta(String filePath) {
        mJLOtaUtil = new JLOtaUtil();
        mJLOtaUtil.initOTA(filePath);
        UteBleClient.getUteBleClient().getUteBleConnection().isJLUpgrade(true);
        mJLOtaUtil.setJLOTAListener(mJLOTAListener);
        mJLOtaUtil.myOnBtDeviceConnection(BluetoothProfile.STATE_CONNECTED);
        onOtaStatus(JLOTAListener.OTA_START);
    }

    private final JLOTAListener mJLOTAListener = new JLOTAListener() {
        @Override
        public void onStartOTA() {

        }

        @Override
        public void onNeedReconnect(String addr, boolean isNewReconnectWay) {

        }

        @Override
        public void onProgress(int type, float progress) {
            if (type == 0) {
//                onOtaStatus(JLOTAListener.OTA_CHECK_FILE_ING);
                updateTextView(binding.tvProgress, "第一阶段升级中 " + (int) progress + "%");
            } else {
//                onOtaStatus(JLOTAListener.OTA_ING);
                updateTextView(binding.tvProgress, "第二阶段升级中 " + (int) progress + "%");
            }
        }

        @Override
        public void onStopOTA() {
            onOtaStatus(JLOTAListener.OTA_SUCCESS);
            if (mJLOtaUtil != null) {
                mJLOtaUtil.OtaFinish();
            }
        }

        @Override
        public void onCancelOTA() {
            onOtaStatus(JLOTAListener.OTA_FAIL);
            if (mJLOtaUtil != null) {
                mJLOtaUtil.OtaFinish();
            }
        }

        @Override
        public void onError(BaseError error) {
            onOtaStatus(JLOTAListener.OTA_FAIL);
            if (mJLOtaUtil != null) {
                mJLOtaUtil.OtaFinish();
            }
        }
    };

    public void onOtaStatus(int state) {
        LogUtils.i(TAG, "固件升级状态 state = " + state + ",threadId =" + Thread.currentThread().getId());
        if (state == JLOTAListener.OTA_START) {
            updateTextView(binding.tvProgress, "数据准备");
        } else if (state == JLOTAListener.OTA_SUCCESS) {
            updateTextView(binding.tvProgress, "OTA成功");
        } else if (state == JLOTAListener.OTA_CHECK_FILE_ING) {
            updateTextView(binding.tvProgress, "校验文件中");
        } else if (state == JLOTAListener.OTA_ING) {
            updateTextView(binding.tvProgress, "校验文件中");
        } else if (state == JLOTAListener.OTA_FAIL) {
            updateTextView(binding.tvProgress, "OTA失败");
        }
    }
    //=================================== 杰理 OTA END ===================================

}
