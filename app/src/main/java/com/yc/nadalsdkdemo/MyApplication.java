package com.yc.nadalsdkdemo;


import android.app.Application;
import android.content.Context;

import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.log.LogUtils;


public class MyApplication extends Application {

    private static Context mContext;
    private UteBleClient mUteBleClient;

    public static UteBleClient getBleClient() {
        MyApplication application = (MyApplication) mContext.getApplicationContext();
        return application.mUteBleClient;
    }

    public static Context getContext() {
        return mContext;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = getApplicationContext();
        mUteBleClient = UteBleClient.initialize(this);
        LogUtils.setLogEnable(true);
        LogUtils.setPrintEnable(true);//保存log,开发者可以选择不保存
        //是否支持用户Id绑定
        mUteBleClient.setSupportUserIdPair(true);
    }
}
