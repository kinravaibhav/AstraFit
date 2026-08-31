package com.yc.nadalsdkdemo.jl;

import android.content.SharedPreferences;

import com.yc.nadalsdkdemo.MyApplication;

/**
 * @author jc.huang
 * @date 2024/3/1
 */
public class SPDao {
    private SharedPreferences sp;
    private SharedPreferences.Editor editor;
    private static SPDao instance = null;
    public static SPDao getInstance() {
        if (instance == null) {
            instance = new SPDao();
        }
        return instance;
    }

    private SPDao() {
        init();
    }


    private void init() {
        String settingSP = "app_watch_sp";
        sp = MyApplication.getContext().getSharedPreferences(settingSP, 0);
        editor = sp.edit();
    }
    /**
     * 杰理OTA的第一阶段OTA完成时BLE会上报一个通知给APP，手表端进入第二模式
     * 设备端重启重连上后需要马上进入下一阶段的升级模式
     * @return 是否处于第二模式
     *
     */
    public boolean getJLOtaSecondStage() {
        return sp.getBoolean("jl_ota_second_stage_sp", false);
    }
    public void setJLOtaSecondStage(boolean b) {
        editor.putBoolean("jl_ota_second_stage_sp", b).apply();
    }
}
