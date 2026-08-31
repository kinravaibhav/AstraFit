package com.yc.nadalsdkdemo.watchface;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;


import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdk.watchface.bean.ImageWatchFace;
import com.yc.nadalsdk.watchface.bean.WatchFaceCustomInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceParams;
import com.yc.nadalsdk.watchface.open.WatchFaceUtil;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityWatchFaceCustomPreBinding;
import com.yc.nadalsdkdemo.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class WatchFaceCustomPreActivity extends BaseActivity<ActivityWatchFaceCustomPreBinding> {

    private String TAG = "WatchFaceCustomPreActivity";
    private Context mContext;
    private WatchFaceCustomPreGirdAdapter mWatchFaceCustomPreGirdAdapter;
    private List<WatchFaceCustomInfo> mWatchFaceCustomInfoList = new ArrayList<>();
    private UteBleConnection mUteBleConnection;
    private boolean getWatchFaceSuccess = false;
    private WatchFaceParams watchFaceParams;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = MyApplication.getContext();
        mWatchFaceCustomPreGirdAdapter = new WatchFaceCustomPreGirdAdapter(mContext, mWatchFaceCustomInfoList);
        binding.mGridView.setAdapter(mWatchFaceCustomPreGirdAdapter);
        binding.mGridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                LogUtils.d("点击了onItemClick position =" + position);
//                WatchFaceUtil.getInstance().setCurrentWatchFaceCustomInfo(mWatchFaceCustomInfoList.get(position));
                Intent intent = new Intent(mContext, ImageWatchFaceActivity.class);
                startActivity(intent);
            }
        });
        mUteBleConnection = UteBleClient.getUteBleClient().getUteBleConnection();
        initHandler();
        childHandler.sendEmptyMessage(GET_WATCH_FACE_PARAMS_MSG);
    }
    @Override
    protected ActivityWatchFaceCustomPreBinding getViewBinding(LayoutInflater inflater) {
        return ActivityWatchFaceCustomPreBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {

    }
    private void getWatchFaceParams() {
        LogUtils.i(TAG, "getWatchFaceParams =" + getWatchFaceSuccess);
        if (getWatchFaceSuccess) {
            loadWatchFace();
        } else {
            //先获取表盘参数
            Response<WatchFaceParams> response = mUteBleConnection.getWatchFaceParams();
            LogUtils.i(TAG, "getWatchFaceParams response=" + new Gson().toJson(response));
            Response<ImageWatchFace> response1 = mUteBleConnection.getImageWatchFace();
            LogUtils.i(TAG, "getImageWatchFace response=" + new Gson().toJson(response1));
            if (response.isSuccess()) {
                getWatchFaceSuccess = true;
                watchFaceParams = response.getData();
                loadWatchFace();
            }
        }
    }

    private Handler childHandler;

    private static final int GET_WATCH_FACE_PARAMS_MSG = 0;

    private void initHandler() {
        HandlerThread handlerThread = new HandlerThread("HandlerThread");
        handlerThread.start();
        childHandler = new Handler(handlerThread.getLooper()) {
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case GET_WATCH_FACE_PARAMS_MSG:
                        getWatchFaceParams();
                        break;
                }
            }
        };
    }

    private void loadWatchFace() {
        //Get watch faces from server
        if (NetworkUtils.getInstance().isNetworkAvailable()) {
            try {
                loadServerWatchFace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @SuppressLint("CheckResult")
    private void loadServerWatchFace() {
        try {
            Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                List<WatchFaceCustomInfo> list = WatchFaceUtil.getInstance().getServerWatchFace();//getServerWatchFace()获取服务器自定义表盘的发布版本;getServerWatchFace(false)获取服务器自定义表盘的测试版本。
                return list;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                LogUtils.d("watchFaceCustomInfoList.size() = " + v.size());
                if (v.size() > 0) {
                    SPUtil.getInstance().setWatchFaceCustomInfo(v);
                    mWatchFaceCustomInfoList.addAll(v);
                    LogUtils.d("mWatchFaceCustomInfoList  = " + new Gson().toJson(mWatchFaceCustomInfoList));
                    mWatchFaceCustomPreGirdAdapter.setData(mWatchFaceCustomInfoList);
                } else {
                    LogUtils.d("服务器没有该设备的自定义表盘");
                }
            }, v -> {
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
