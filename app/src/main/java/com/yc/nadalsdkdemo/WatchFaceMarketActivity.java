package com.yc.nadalsdkdemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.watchface.bean.ApplyWatchFace;
import com.yc.nadalsdk.watchface.bean.ImageWatchFaceConfig;
import com.yc.nadalsdk.watchface.bean.WatchFaceFile;
import com.yc.nadalsdk.watchface.bean.WatchFaceInfo;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityWatchFaceMarketBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;
import com.yc.nadalsdkdemo.watchface.WatchFaceCustomPreActivity;
import com.yc.nadalsdkdemo.watchface.WatchFaceOnlineActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

public class WatchFaceMarketActivity extends BaseActivity<ActivityWatchFaceMarketBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    TextView tv_details;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.getWatchFaceParams, R.id.getWatchFaceInfo, R.id.applyWatchFace, R.id.sortWatchFace
                , R.id.getImageWatchFace, R.id.setImageWatchFace, R.id.uploadWatchFace, R.id.downloadImageWatchFace, R.id.uploadImageWatchFace
                , R.id.test_delete_watch_face, R.id.online_watch_face, R.id.image_watch_face
        });
        tv_details = binding.tvDetails;
        initHandler();
    }

    @Override
    protected ActivityWatchFaceMarketBinding getViewBinding(LayoutInflater inflater) {
        return ActivityWatchFaceMarketBinding.inflate(inflater);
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
            case R.id.getWatchFaceParams:
                response = mUteBleConnection.getWatchFaceParams();
                LogUtils.e("getWatchFaceParams response =" + new Gson().toJson(response));
                break;
            case R.id.getWatchFaceInfo:
                response = mUteBleConnection.getWatchFaceInfo(WatchFaceInfo.NETWORK_DOMESTIC_LIVE);
                LogUtils.e("getWatchFaceInfo response =" + new Gson().toJson(response));
                break;
            case R.id.applyWatchFace:
                ApplyWatchFace applyWatchFace = new ApplyWatchFace();
                applyWatchFace.setId("00000001");
                applyWatchFace.setVersion("1.3.4");
                applyWatchFace.setOperate(ApplyWatchFace.WATCH_FACE_OPERATE_APPLY);
                response = mUteBleConnection.applyWatchFace(applyWatchFace);
                LogUtils.e("applyWatchFace response =" + new Gson().toJson(response));
                break;
            case R.id.sortWatchFace:
                List<String> sortList = new ArrayList<>();
                sortList.add("00000002");
                sortList.add("00058623");
                response = mUteBleConnection.sortWatchFace(sortList);
                LogUtils.e("sortWatchFace response =" + new Gson().toJson(response));
                break;
            case R.id.getImageWatchFace:
                response = mUteBleConnection.getImageWatchFace();
                LogUtils.e("getImageWatchFace response =" + new Gson().toJson(response));
                break;
            case R.id.setImageWatchFace:
                ImageWatchFaceConfig imageWatchFaceConfig = new ImageWatchFaceConfig();
                imageWatchFaceConfig.setImageCount(5);
                imageWatchFaceConfig.setPositionIndex(2);
                imageWatchFaceConfig.setStyleIndex(1);
                imageWatchFaceConfig.setTransferNum(4);
                List<ImageWatchFaceConfig.ImageInfoConfig> imageInfoConfigList = new ArrayList<>();
                for (int i = 1; i < 4; i++) {
                    ImageWatchFaceConfig.ImageInfoConfig imageInfoConfig = new ImageWatchFaceConfig.ImageInfoConfig();
                    imageInfoConfig.setIndex(i);
                    imageInfoConfig.setName("012345678901234567890123456789");
                    imageInfoConfigList.add(imageInfoConfig);
                }
                imageWatchFaceConfig.setImageInfoConfigList(imageInfoConfigList);
                imageWatchFaceConfig.setDateColor(0xF7B500);
                imageWatchFaceConfig.setDateColor(0xF7B500);
                response = mUteBleConnection.setImageWatchFace(imageWatchFaceConfig);
                LogUtils.e("setImageWatchFace response =" + new Gson().toJson(response));
                break;
            case R.id.uploadWatchFace:
                WatchFaceFile watchFaceFile = new WatchFaceFile();
                watchFaceFile.setWatchFaceId("00000002");
                watchFaceFile.setWatchFaceVersion("1.0.0");
                String path = MyApplication.getContext().getExternalCacheDir() + "/nadalsdk/data/watchFace";
                path = MyApplication.getContext().getExternalFilesDir(null).getAbsolutePath();
                File folder = new File(path);
                if (!folder.exists()) {
                    folder.mkdirs();
                }
                File file = new File(path, "D3055002.bin");
                LogUtils.e("file =" + file);
                watchFaceFile.setFile(file);
                LogUtils.e("watchFaceFile =" + new Gson().toJson(watchFaceFile));
                FileService.Callback mCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
                        LogUtils.e("onProgress onProgress =" + progress + ",total =" + total);

                        mPercent = 100 * progress / total;
                        if (mLastPercent != mPercent) {
                            updateTextView(tv_details, "Syncing " + mPercent + "%");
                            mLastPercent = mPercent;
                        }

                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("onCompleted ");

                        updateTextView(tv_details, "Sync Success");
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        updateTextView(tv_details, "Sync Fail!! code =" + code + ",throwable =" + throwable.getMessage());
                        LogUtils.e("onFail code =" + code + ",throwable =" + throwable.getMessage());
                    }
                };
                Future<?> future = mUteBleConnection.uploadWatchFace(watchFaceFile, mCallback);
                LogUtils.e("uploadWatchFace future =" + new Gson().toJson(future));
                break;
            case R.id.downloadImageWatchFace: {
                int index = 0x00;
                String imageName = "downloadImageWatchFace.png";
                String bgPath = UteBleClient.getContext().getExternalCacheDir() + "/nadalsdk/data/watchFace";
                File folder1 = new File(bgPath);
                if (!folder1.exists()) {
                    folder1.mkdirs();
                }

                File downloadFile = new File(bgPath, imageName);

                FileService.Callback downloadImageCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
                        LogUtils.e("onProgress onProgress =" + progress + ",total =" + total);

                        mPercent = 100 * progress / total;
                        if (mLastPercent != mPercent) {
                            updateTextView(tv_details, "Syncing " + mPercent + "%");
                            mLastPercent = mPercent;
                        }

                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("onCompleted ");

                        updateTextView(tv_details, "Sync Success");
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        updateTextView(tv_details, "Sync Fail!! code =" + code + ",throwable =" + throwable.getMessage());
                        LogUtils.e("onFail code =" + code + ",throwable =" + throwable.getMessage());
                    }
                };
                mUteBleConnection.downloadImageWatchFace(downloadFile, imageName, index, downloadImageCallback);
            }
            break;
            case R.id.uploadImageWatchFace: {
                FileService.Callback uploadImageCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
                        LogUtils.e("onProgress onProgress =" + progress + ",total =" + total);

                        mPercent = 100 * progress / total;
                        if (mLastPercent != mPercent) {
                            updateTextView(tv_details, "Syncing " + mPercent + "%");
                            mLastPercent = mPercent;
                        }

                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("onCompleted ");

                        updateTextView(tv_details, "Sync Success");
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        updateTextView(tv_details, "Sync Fail!! code =" + code + ",throwable =" + throwable.getMessage());
                        LogUtils.e("onFail code =" + code + ",throwable =" + throwable.getMessage());
                    }
                };

//                String bgPath = UteBleClient.getContext().getExternalCacheDir() + "/nadalsdk/data/watchFace";
                String bgPath = UteBleClient.getContext().getExternalFilesDir(null).getAbsolutePath();
                File folder1 = new File(bgPath);
                if (!folder1.exists()) {
                    folder1.mkdirs();
                }
                File fileBg = new File(bgPath, "watch_face_bg1.png");
                int index = 0x0;
                try {
                    fileBg = saveToSDCard("watch_bg.png");
                    mUteBleConnection.uploadImageWatchFace(fileBg, index, uploadImageCallback);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }

            break;
            case R.id.test_delete_watch_face:
                ApplyWatchFace applyWatchFace1 = new ApplyWatchFace();
                applyWatchFace1.setId("03055002");
                applyWatchFace1.setVersion("1.0.0");
                applyWatchFace1.setOperate(ApplyWatchFace.WATCH_FACE_OPERATE_DELETE);
                response = mUteBleConnection.applyWatchFace(applyWatchFace1);
                LogUtils.e("applyWatchFace response =" + new Gson().toJson(response));
                break;
            case R.id.online_watch_face:
                startActivity(new Intent(this, WatchFaceOnlineActivity.class));
                break;
            case R.id.image_watch_face:
                startActivity(new Intent(this, WatchFaceCustomPreActivity.class));
                break;

        }
    }

    private int mPercent = 0;
    private int mLastPercent = 0;

    void updateTextView(final TextView view, final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                view.setText(text);
            }
        });
    }


    public File saveToSDCard(String name) throws Throwable {
        String binFolderPath = getApplication().getExternalFilesDir(null).getAbsolutePath();
        InputStream inStream = getApplication().getResources().openRawResource(R.raw.watch1);
        File file = new File(binFolderPath, name);
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        byte[] buffer = new byte[10];
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        int len = 0;
        while ((len = inStream.read(buffer)) != -1) {
            outStream.write(buffer, 0, len);
        }
        byte[] bs = outStream.toByteArray();
        fileOutputStream.write(bs);
        outStream.close();
        inStream.close();
        fileOutputStream.flush();
        fileOutputStream.close();
        return file;
    }

}