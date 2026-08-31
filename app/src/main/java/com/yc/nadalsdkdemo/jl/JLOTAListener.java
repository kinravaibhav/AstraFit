package com.yc.nadalsdkdemo.jl;

import com.jieli.jl_bt_ota.model.base.BaseError;

/**
 * @author jc.huang
 * @date 2023/8/2
 */
public interface JLOTAListener {
    int OTA_START = 1;
    int OTA_ING = 2;
    int OTA_SUCCESS = 3;
    int OTA_CHECK_FILE_ING = 4;
    int OTA_FAIL = 5;
    void onStartOTA();

    void onNeedReconnect(String addr, boolean isNewReconnectWay);

    void onProgress(int type, float progress);

    void onStopOTA();

    void onCancelOTA();

    void onError(BaseError error);
}
