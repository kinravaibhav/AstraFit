package com.yc.nadalsdkdemo.actota;

/**
 * @author jc.huang
 * @date 2023/8/2
 */
public interface BleOTAListener {
    int OTA_START = 1;
    int OTA_ING = 2;
    int OTA_SUCCESS = 3;

    void onOtaStatus(int state);

    void onOTAProgress(int progress);

    void onOTAError(int errCode, String errMsg);
}
