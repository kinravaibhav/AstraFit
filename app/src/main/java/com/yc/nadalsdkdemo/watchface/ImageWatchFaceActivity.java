package com.yc.nadalsdkdemo.watchface;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;

import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.tbruyelle.rxpermissions.RxPermissions;
import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;
import com.yc.nadalsdk.bean.Notify;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.ble.open.UteBleDevice;
import com.yc.nadalsdk.constants.NotifyType;
import com.yc.nadalsdk.listener.DeviceNotifyListener;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdk.watchface.bean.ImageWatchFace;
import com.yc.nadalsdk.watchface.bean.ImageWatchFaceConfig;
import com.yc.nadalsdk.watchface.bean.SingleFileRequired;
import com.yc.nadalsdk.watchface.bean.WatchFaceCustomInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceParams;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityImageWatchFaceBinding;
import com.yc.nadalsdkdemo.utils.GetBitmapFromFile;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import rx.functions.Action1;

/**
 * @author jc.huang
 * @date 2023/8/25
 */
public class ImageWatchFaceActivity extends BaseActivity<ActivityImageWatchFaceBinding> {
    private Context mContext;
    private static final String TAG = "ImageWatchFaceActivity--";
    private UteBleConnection mUteBleConnection;
    private UteBleClient mUteBleClient;
    private final int IMAGE_REQUEST_CODE = 0;
    private final int CAMERA_REQUEST_CODE = 1;
    private int mPositionIndex = ImageWatchFaceConfig.POSITION_TOP_CENTER;
    private boolean isJustDelete = false;
    /**
     * 拍照的相片名称,未裁剪
     */
    private final String TAKE_PICTURE_NAME = "image_watch_face_bg_tmp.png";
    /**
     * 相册表盘背景的名称
     */
    private String mNewImageWatchFaceBgName = "";
    /**
     * 相册表盘背景所在的路径名称，不包含文件名
     */
    private String mImageWatchFaceBgPath = "";
    /**
     * 背景图是否已经修改
     */
    private boolean isImageWatchFaceBgChange = false;
    /**
     * App下载当前穿戴设备的相册表盘个数
     */
    private int mDownLoadCount = 0;
    private MyImageWatchFaceRecyclerAdapter mMyImageWatchFaceRecyclerAdapter;
    private ImageWatchFacePositionRecyclerAdapter mImageWatchFacePositionRecyclerAdapter;
    private CustomCardProgressDialog.Builder mGetAccountBalanceDialog;
    private int mScreenCorner;

    private RoundedImageView riv_image_watch_face_preview;
    private RoundedImageView riv_image_watch_face_widget;
    private RecyclerView mRecyclerView;
    private RecyclerView mPositionRecyclerView;
    private ProgressBar progressBar;
    protected boolean isActivityResume = false;
    private int screenType = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getApplicationContext();
        mUteBleClient = UteBleClient.getUteBleClient();
        mUteBleConnection = UteBleClient.getUteBleClient().getUteBleConnection();
//        ActsDialCommandUtil.getInstance().setOnlineDialListener(mOnlineDialListener);
//        ActsDialCommandUtil.getInstance().setWatchSyncProgressListener(mWatchSyncProgressListener);
        initHandler();
        init();
        setListener();
//        showLoading2();
//        mHandler.postDelayed(mRun, 2000);
    }

    int perc = 0;
    Runnable mRun = new Runnable() {
        @Override
        public void run() {
            perc++;
            setLoadingProgress(perc);
            mHandler.postDelayed(this, 2000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        isActivityResume = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        isActivityResume = false;
    }

    private void setListener() {
        mUteBleConnection.setDeviceNotifyListener(mDeviceNotifyListener);
    }

    private Handler childHandler;
    private static final int GET_IMAGE_WATCH_FACE_MSG = 0;//getImageWatchFace
    private static final int SET_IMAGE_WATCH_FACE_PARAMS_MSG = 0;

    private void initHandler() {
        HandlerThread handlerThread = new HandlerThread("HandlerThread");
        handlerThread.start();
        childHandler = new Handler(handlerThread.getLooper()) {
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case GET_IMAGE_WATCH_FACE_MSG:
                        break;
                }
            }
        };
    }

    private void init() {
        riv_image_watch_face_preview = findViewById(R.id.riv_image_watch_face_preview);
        riv_image_watch_face_widget = findViewById(R.id.riv_image_watch_face_widget);
        mRecyclerView = findViewById(R.id.mRecyclerView);
        mPositionRecyclerView = findViewById(R.id.mPositionRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        addClickListener(new int[]{R.id.back, R.id.tv_select_bg, R.id.tv_reset_bg, R.id.tv_delete_edit, R.id.tv_sync_watch_face});
        initRecyclerView();
        updateDeleteEdit();
        WatchFaceParams watchFaceParamsDao = SPUtil.getInstance().getWatchFaceParams();
        LogUtils.i(TAG, "init watchFaceParamsDao =" + new Gson().toJson(watchFaceParamsDao));
        screenType = watchFaceParamsDao.getScreenType();
        if (watchFaceParamsDao.getScreenType() == 0) {
            riv_image_watch_face_preview.setOval(true);
            riv_image_watch_face_widget.setOval(true);
        } else {
            riv_image_watch_face_preview.setOval(false);
            riv_image_watch_face_widget.setOval(false);
            mScreenCorner = watchFaceParamsDao.getScreenCorner();
            riv_image_watch_face_preview.setCornerRadius(mScreenCorner);
            riv_image_watch_face_widget.setCornerRadius(mScreenCorner);
        }
        binding.tvSyncWatchFace.setClickable(true);
        mImageWatchFaceBgPath = getExternalFilesDir("ImageWatchFace").getAbsolutePath();
        LogUtils.i(TAG, "相册表盘背景所在的路径名称=" + mImageWatchFaceBgPath);
//        if (SPUtil.getInstance().getBleConnectStatus()) {
//            ActsDialCommandUtil.getInstance().getImageWatchFace();
//        }
//        childHandler.sendEmptyMessage(GET_IMAGE_WATCH_FACE_MSG);
        Response<ImageWatchFace> response = mUteBleConnection.getImageWatchFace();
        getImageWatchFaceResult(response.getData());
    }


    private ImageWatchFace imageWatchFace;
    private ImageWatchFaceConfig imageWatchFaceConfig;
    private SingleFileRequired singleFileRequired;
//    private final OnlineDialListener mOnlineDialListener = new OnlineDialListener() {
//        @Override
//        public void onlineDialStatus(int status) {
//            LogUtils.e(TAG, "onlineDialStatus status =" + status + ",Thread =" + Thread.currentThread().getId());
//            switch (status) {
//                case OnlineDialUtil.SEND_ONLINE_DIAL_SUCCESS:
//                    mHandler.sendEmptyMessage(SYNC_SUCCESS);
//                    break;
//                case OnlineDialUtil.SEND_ONLINE_DIAL_CRC_FAIL:
//                case OnlineDialUtil.SEND_ONLINE_DIAL_DATA_TOO_LARGE:
//                case OnlineDialUtil.DISCONNECTION_CLOSE_FAIL:
//                case OnlineDialUtil.WATCH_REACH_UPPER_LIMIT:
//                    Message message = new Message();
//                    message.what = SYNC_FAIL;
//                    message.arg1 = status;
//                    mHandler.sendMessage(message);
//                    break;
//            }
//        }
//
//        @Override
//        public <T> void onImageWatchFace(int status, T mData) {
//            LogUtils.e(TAG, "onImageWatchFace status =" + status + ",mData=" + new Gson().toJson(mData) + ",Thread =" + Thread.currentThread().getId());
//            switch (status) {
//                case OnlineDialUtil.GET_IMAGE_WATCH_FACE_INFO_OK://39.8 获取相片表盘信息 getImageWatchFace
//                    imageWatchFace = (ImageWatchFace) mData;
//                    mHandler.sendEmptyMessage(status);
//                    break;
//                case OnlineDialUtil.SET_IMAGE_WATCH_FACE_INFO_OK://39.9 设置相片表盘 setImageWatchFace
//                    imageWatchFaceConfig = (ImageWatchFaceConfig) mData;
//                    mHandler.sendEmptyMessage(status);
////                    setImageWatchFaceResult(imageWatchFaceConfig);
//                    break;
//                case OnlineDialUtil.FILE_UPLOAD_REQUIRED://40.1,39.9对应的主动上报事件
//                    singleFileRequired = (SingleFileRequired) mData;
//                    mHandler.sendEmptyMessage(status);
////                    onWatchSingleFileRequired(singleFileRequired);
//                    break;
//            }
//        }
//    };

//    private final WatchSyncProgressListener mWatchSyncProgressListener = new WatchSyncProgressListener() {
//        @Override
//        public void WatchSyncProgress(int progress) {
//            LogUtils.e(TAG, " 同步表盘对话框 progress =" + progress + ",ThreadId =" + Thread.currentThread().getId());
//            if (mLastPercent != progress) {
//                Message message = new Message();
//                message.what = SYNCING_MSG;
//                message.arg1 = progress;
//                mHandler.sendMessage(message);
//                mLastPercent = progress;
//            }
//        }
//    };

    private void initRecyclerView() {
        mRecyclerView.setVisibility(View.VISIBLE);
        mMyImageWatchFaceRecyclerAdapter = new MyImageWatchFaceRecyclerAdapter();
        mRecyclerView.addItemDecoration(new MarginDecoration(0));
        LinearLayoutManager manager = new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false);
        mRecyclerView.setLayoutManager(manager);
        mRecyclerView.setAdapter(mMyImageWatchFaceRecyclerAdapter);
        mMyImageWatchFaceRecyclerAdapter.setOnclickItemListener(mOnClickItemListener);


        mImageWatchFacePositionRecyclerAdapter = new ImageWatchFacePositionRecyclerAdapter();
        mPositionRecyclerView.addItemDecoration(new MarginDecoration(10));
        LinearLayoutManager positionLayoutManager = new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false);
        mPositionRecyclerView.setLayoutManager(positionLayoutManager);
        mPositionRecyclerView.setAdapter(mImageWatchFacePositionRecyclerAdapter);
        mImageWatchFacePositionRecyclerAdapter.setOnclickItemListener(mOnClickPositionItemListener);
    }

    @Override
    protected ActivityImageWatchFaceBinding getViewBinding(LayoutInflater inflater) {
        return ActivityImageWatchFaceBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        switch (v.getId()) {
            case R.id.back:
                doFinish();
                break;
            case R.id.tv_select_bg:
                if (mUteBleClient.isConnected()) {
                    ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
                    if (imageWatchFace.getImageInfoList() != null && imageWatchFace.getMaxCount() <= imageWatchFace.getImageInfoList().size()) {
                        ToastUtil.showToast(String.format(StringUtil.getInstance().getStringResources(R.string.image_watch_face_bg_upper_limit), imageWatchFace.getMaxCount()));
                    } else {
                        showSetHeadDialog();
                    }
                }

                break;
            case R.id.tv_delete_edit:
                if (mUteBleClient.isConnected()) {
                    mMyImageWatchFaceRecyclerAdapter.setEdit(!mMyImageWatchFaceRecyclerAdapter.getEdit());
                    updateDeleteEdit();
                }


                break;
            case R.id.tv_sync_watch_face:
                if (mUteBleClient.isConnected()) {
                    if (isImageWatchFaceBgChange && !TextUtils.isEmpty(mNewImageWatchFaceBgName)) {
                        LogUtils.i(TAG, "下载同步");
                        binding.tvSyncWatchFace.setClickable(false);
                        addImageWatchFaceBg(mNewImageWatchFaceBgName);
                        mySetImageWatchFace();
                    } else {
                        ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.image_watch_face_bg_no_change));
                    }
                } else {
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.bt_state_disconnected));
                }

                break;
            default:
                break;
        }
    }

    private final MyImageWatchFaceRecyclerAdapter.OnClickItemListener mOnClickItemListener = new MyImageWatchFaceRecyclerAdapter.OnClickItemListener() {
        @Override
        public void onClickItem(LocalImageWatchFaceInfo info) {
            riv_image_watch_face_preview.setImageBitmap(info.getBitmap());
        }

        @Override
        public void OnClickDelete(LocalImageWatchFaceInfo info) {
            LogUtils.i(TAG, "点击了删除 info =" + new Gson().toJson(info));
            int deleteIndex = info.getIndex();
            ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
            List<ImageWatchFace.ImageInfo> imageInfoList = imageWatchFace.getImageInfoList();
            if (imageInfoList == null)
                return;
            for (int i = 0; i < imageInfoList.size(); i++) {
                int index = imageInfoList.get(i).getIndex();
                if (deleteIndex == index) {
                    imageInfoList.remove(i);
                    break;
                }
            }
            SPUtil.getInstance().setGetImageWatchFaceSp(imageWatchFace);
            isJustDelete = true;
            mySetImageWatchFace();

        }

        @Override
        public boolean isBleConnected() {
            boolean isBleConnected = mUteBleClient.isConnected();
            return isBleConnected;
        }
    };
    private ImageWatchFacePositionRecyclerAdapter.OnClickItemListener mOnClickPositionItemListener = new ImageWatchFacePositionRecyclerAdapter.OnClickItemListener() {

        @Override
        public boolean onClickPositionItem(WatchFaceCustomInfo.PositionBean info) {
            if (mUteBleClient.isConnected()) {
                if (progressBar.getProgress() == 0 || progressBar.getProgress() == 100) {
                    mPositionIndex = info.getWidgetPosition();
                    mySetImageWatchFace();
                    updatePreWidgetPosition();
                    ImageWatchFace imageWatchFace2 = SPUtil.getInstance().getGetImageWatchFaceSp();
                    imageWatchFace2.setPositionIndex(mPositionIndex);
                    SPUtil.getInstance().setGetImageWatchFaceSp(imageWatchFace2);
                } else {
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.syncing));
                }

            } else {
                ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.bt_state_disconnected));
            }

            return mUteBleClient.isConnected();
        }
    };

    /**
     * 增加一个背景
     *
     * @param name
     */
    private void addImageWatchFaceBg(String name) {
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        List<ImageWatchFace.ImageInfo> imageInfoList = imageWatchFace.getImageInfoList();
        if (imageInfoList == null) return;
        int addIndex = -1;
        for (int i = 0; i < imageInfoList.size(); i++) {
            int index = imageInfoList.get(i).getIndex();
            addIndex = Math.max(index, addIndex);
        }
        addIndex += 1;
        ImageWatchFace.ImageInfo imageInfo = new ImageWatchFace.ImageInfo();
        imageInfo.setIndex(addIndex);
        imageInfo.setName(name);
        imageInfoList.add(imageInfo);
        imageWatchFace.setImageInfoList(imageInfoList);
        SPUtil.getInstance().setGetImageWatchFaceSp(imageWatchFace);
    }

    private void mySetImageWatchFace() {
        LogUtils.i(TAG, "mySetImageWatchFace");
        if (!mUteBleClient.isConnected()) {
            return;
        }
        //39.8的数据
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        LogUtils.e(TAG, " 39.8的数据 imageWatchFace  =" + new Gson().toJson(imageWatchFace));

        List<ImageWatchFace.ImageInfo> imageInfoList = imageWatchFace.getImageInfoList();
        if (imageInfoList == null) return;
        //构健39.9的数据
        ImageWatchFaceConfig imageWatchFaceConfig = new ImageWatchFaceConfig();
        imageWatchFaceConfig.setPositionIndex(mPositionIndex);
        List<ImageWatchFaceConfig.ImageInfoConfig> imageInfoConfigList = new ArrayList<>();

        for (int i = 0; i < imageInfoList.size(); i++) {
            ImageWatchFaceConfig.ImageInfoConfig imageInfoConfig = new ImageWatchFaceConfig.ImageInfoConfig();
            imageInfoConfig.setIndex(i);
            imageInfoConfig.setName(imageInfoList.get(i).getName());
            imageInfoConfigList.add(imageInfoConfig);
        }
        imageWatchFaceConfig.setImageInfoConfigList(imageInfoConfigList);
        int color = Integer.parseInt("F7B500", 16);
        LogUtils.i(TAG, "color=" + color);
        imageWatchFaceConfig.setTimeColor(color);
        imageWatchFaceConfig.setDateColor(color);
        imageWatchFaceConfig.setImageCount(4);
        LogUtils.e(TAG, " 39.9的数据 imageWatchFaceConfig  =" + new Gson().toJson(imageWatchFaceConfig));
        Response<ImageWatchFaceConfig> response = mUteBleConnection.setImageWatchFace(imageWatchFaceConfig);
        setImageWatchFaceResult(response.getData());
    }


    private FileService.Callback mCallback = new FileService.Callback() {
        @Override
        public void onProgress(int progress, int total) {
            LogUtils.e(TAG, " 同步表盘对话框 progress =" + progress + ",total =" + total + ",ThreadId =" + Thread.currentThread().getId());
            if (total > 0) {
                int percent = 100 * progress / total;

                if (mLastPercent != percent) {
                    Message message = new Message();
                    message.what = SYNCING_MSG;
                    message.arg1 = percent;
                    mHandler.sendMessage(message);
                    mLastPercent = percent;
                }
            }
        }

        @Override
        public void onCompleted() {
            LogUtils.e(TAG, "Sync Success " + ",Thread =" + Thread.currentThread().getId());
            mHandler.sendEmptyMessage(SYNC_SUCCESS);
        }

        @Override
        public void onFail(int code, Throwable throwable) {
            LogUtils.e(TAG, "onFail code =" + code + ",throwable =" + throwable.getMessage() + ",Thread =" + Thread.currentThread().getId());
            Message message = new Message();
            message.what = SYNC_FAIL;
            message.arg1 = code;
            mHandler.sendMessage(message);
        }
    };
    private FileService.Callback mDownCallback = new FileService.Callback() {
        @Override
        public void onProgress(int progress, int total) {

            if (total > 0) {
                int percent = 100 * progress / total;
                LogUtils.e(TAG, " 下载表盘进度 percent =" + percent + ",mLastPercent =" + mLastPercent);
                if (mLastPercent != percent) {
                    Message message = new Message();
                    message.what = DOWN_LOADING_MSG;
                    message.arg1 = percent;
                    mHandler.sendMessage(message);
                    mLastPercent = percent;
                }
            }
        }

        @Override
        public void onCompleted() {
            LogUtils.e(TAG, "Sync Success " + ",Thread =" + Thread.currentThread().getId());
            mHandler.sendEmptyMessage(DOWN_LOAD_SUCCESS);
        }

        @Override
        public void onFail(int code, Throwable throwable) {
            LogUtils.e(TAG, "onFail code =" + code + ",throwable =" + throwable.getMessage() + ",Thread =" + Thread.currentThread().getId());
            Message message = new Message();
            message.what = DOWN_LOAD_FAIL;
            message.arg1 = code;
            mHandler.sendMessage(message);
        }
    };


    //收到40.1后要做的逻辑
    public void onWatchSingleFileRequired(SingleFileRequired singleFileRequired) {
        LogUtils.i(TAG, "onWatchSingleFileRequired  singleFileRequired =" + new Gson().toJson(singleFileRequired));

        // TODO: 2023/8/25
        String bgName = getImageWatchFaceBgNameByIndex399(singleFileRequired.getIndex());
        File uploadFileImage = new File(mImageWatchFaceBgPath + "/" + bgName);

        if (uploadFileImage.length() > 0) {
            mUteBleConnection.uploadImageWatchFace(uploadFileImage, singleFileRequired.getIndex(), mCallback);
        } else {
            ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.set_image_watch_face_bg));
        }

    }

    /**
     * 根据index从 39.9获取name
     *
     * @param outIndex
     * @return
     */
    public String getImageWatchFaceBgNameByIndex399(int outIndex) {
        String name = "";
        ImageWatchFaceConfig imageWatchFaceConfig = SPUtil.getInstance().getSetImageWatchFaceSp();
        List<ImageWatchFaceConfig.ImageInfoConfig> imageInfoConfigList = imageWatchFaceConfig.getImageInfoConfigList();
        for (int i = 0; i < imageInfoConfigList.size(); i++) {
            int index = imageInfoConfigList.get(i).getIndex();
            if (index == outIndex) {
                name = imageInfoConfigList.get(i).getName();
                break;
            }
        }
        if (TextUtils.isEmpty(name)) {
            name = getImageWatchFaceBgNameByIndex398(outIndex);
        }
        return name;
    }

    /**
     * 根据index从 39.8获取name
     *
     * @param outIndex
     * @return
     */
    public String getImageWatchFaceBgNameByIndex398(int outIndex) {
        String name = "";
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        List<ImageWatchFace.ImageInfo> imageInfoList = imageWatchFace.getImageInfoList();
        for (int i = 0; i < imageInfoList.size(); i++) {
            int index = imageInfoList.get(i).getIndex();
            if (index == outIndex) {
                name = imageInfoList.get(i).getName();
                break;
            }
        }
        if (TextUtils.isEmpty(name)) {
            name = getImageWatchFaceBgNameByIndex399(outIndex);
        }
        return name;
    }

    //39.8 getImageWatchFace 获取相册表盘信息OK
    private void getImageWatchFaceResult(ImageWatchFace imageWatchFace) {
        LogUtils.e(TAG, "相册表盘 界面 getImageWatchFaceResult = " + new Gson().toJson(imageWatchFace));

        if (imageWatchFace != null) {
            SPUtil.getInstance().setGetImageWatchFaceSp(imageWatchFace);
            updatePositionIndex(imageWatchFace);
            showLocalImageWatchFace();
            updateMyImageWatchFace();
            downloadLocalImageWatchFace();
        }
    }

    /**
     * 显示我的相册表盘和下载
     */
    private void showLocalImageWatchFace() {
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        LogUtils.i(TAG, "showLocalImageWatchFace imageWatchFace=" + new Gson().toJson(imageWatchFace));
        if (imageWatchFace.getImageInfoList() != null && imageWatchFace.getImageInfoList().size() > 0) {
            List<LocalImageWatchFaceInfo> localImageWatchFaceInfoList = getMyLocalImageWatchFace(imageWatchFace.getImageInfoList());
            LogUtils.i(TAG, "showLocalImageWatchFace localImageWatchFaceInfoList=" + new Gson().toJson(localImageWatchFaceInfoList));
            for (int i = 0; i < localImageWatchFaceInfoList.size(); i++) {
                boolean isExists = localImageWatchFaceInfoList.get(i).getExists();
                if (isExists) {//添加到列表中进行显示
                    mMyImageWatchFaceRecyclerAdapter.notifyData(localImageWatchFaceInfoList, SPUtil.getInstance().getWatchFaceParams());
                    riv_image_watch_face_preview.setImageBitmap(localImageWatchFaceInfoList.get(i).getBitmap());
//                    updateMyImageWatchFace();
                }
            }
        } else {
            List<WatchFaceCustomInfo> result = SPUtil.getInstance().getWatchFaceCustomInfo();
            LogUtils.i(TAG, "showLocalImageWatchFace result=" + new Gson().toJson(result));
            if (result != null && result.size() > 0) {
                BitmapUtil.loadBitmap(ImageWatchFaceActivity.this, result.get(0).getDefaultBg(), riv_image_watch_face_preview);
            } else {
                riv_image_watch_face_preview.setImageResource(R.mipmap.image_watch_face_default_preview);
            }
        }
        updatePreWidgetPosition();

    }

    /**
     * 下载，先下载一个，下载完成再查下
     */
    private void downloadLocalImageWatchFace() {
        mDownLoadCount = 0;
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        if (imageWatchFace.getImageInfoList() != null && imageWatchFace.getImageInfoList().size() > 0) {
            List<LocalImageWatchFaceInfo> localImageWatchFaceInfoList = getMyLocalImageWatchFace(imageWatchFace.getImageInfoList());
            for (int i = 0; i < localImageWatchFaceInfoList.size(); i++) {
                boolean isExists = localImageWatchFaceInfoList.get(i).getExists();
                if (!isExists) {//添加到列表中进行显示
                    mDownLoadCount++;
                }
            }
            for (int i = 0; i < localImageWatchFaceInfoList.size(); i++) {
                boolean isExists = localImageWatchFaceInfoList.get(i).getExists();
                if (!isExists) {//添加到列表中进行显示
                    int index = localImageWatchFaceInfoList.get(i).getIndex();
                    String name = localImageWatchFaceInfoList.get(i).getName();
                    File fileImage = new File(mImageWatchFaceBgPath + "/" + name);
                    mUteBleConnection.downloadImageWatchFace(fileImage, name, index, mDownCallback);
                    mHandler.sendEmptyMessage(SHOW_LOADING_MSG);
                    break;//下载，先下载一个，下载完成再查下
                }
            }
        }
    }

    public void setImageWatchFaceResult(ImageWatchFaceConfig imageWatchFaceConfig) {
        LogUtils.e(TAG, "相册表盘 界面 setImageWatchFaceResult = " + new Gson().toJson(imageWatchFaceConfig));
        if (imageWatchFaceConfig != null) {
            SPUtil.getInstance().setSetImageWatchFaceSp(imageWatchFaceConfig);
            if (isJustDelete) {
                Response<ImageWatchFace> response = mUteBleConnection.getImageWatchFace();
                getImageWatchFaceResult(response.getData());
                isJustDelete = false;
            }
        }
    }

    private void showSetHeadDialog() {
        CustomSetHeadDialog.Builder builder = new CustomSetHeadDialog.Builder(ImageWatchFaceActivity.this);

        builder.setPositiveButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setAlbumonButton(getString(R.string.photo_album), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Intent.ACTION_PICK, null);
                intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
                startActivityForResult(intent, IMAGE_REQUEST_CODE);
                dialog.dismiss();
            }
        });
        builder.setPhotoButton(getResources().getString(R.string.take_picture), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                new RxPermissions(ImageWatchFaceActivity.this).request(Manifest.permission.CAMERA).subscribe(new Action1<Boolean>() {
                    @Override
                    public void call(Boolean granted) {
                        if (granted) {
                            takePicture();
                        }
                    }
                });
                dialog.dismiss();
            }
        });
        builder.create().show();
        //        builder.setTittle(getString(R.string.set_avatar));

    }

    private void takePicture() {
        if (hasSdcard()) {
            Uri imageUri;
            File outputImage = new File(mImageWatchFaceBgPath + "/" + TAKE_PICTURE_NAME);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                imageUri = FileProvider.getUriForFile(mContext,
                        mContext.getPackageName() + ".provider", outputImage);
            } else {
                imageUri = Uri.fromFile(outputImage);
            }
            Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
            intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
            startActivityForResult(intent, CAMERA_REQUEST_CODE);
        }
    }

    private boolean hasSdcard() {
        String state = Environment.getExternalStorageState();
        if (state.equals(Environment.MEDIA_MOUNTED)) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        LogUtils.i("个人界面，requestCode=" + requestCode + ",resultCode=" + resultCode);
        if (resultCode != RESULT_CANCELED) {
            switch (requestCode) {
                case IMAGE_REQUEST_CODE://
                    startPhotoZoom(data.getData());
                    break;
                case CAMERA_REQUEST_CODE:
                    if (hasSdcard()) {
                        startPhotoZoom(Uri.fromFile(new File(mImageWatchFaceBgPath + "/" + TAKE_PICTURE_NAME)));
                    }

                    break;
                case CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE:
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    Uri resultUri = result.getUri();
                    Bitmap bitmap = result.getBitmap();
                    LogUtils.i("自定义裁剪工具  result=" + result + ",resultUri=" + resultUri);
                    if (resultUri == null) {
                        return;
                    }
                    File file2 = null;
                    file2 = new File(resultUri.getPath());
                    boolean isExists = file2.exists();
                    LogUtils.i("isExists=" + isExists);
                    Bitmap bm = null;
                    if (isExists) {
                        try {
                            WatchFaceParams watchFaceParamsDao = SPUtil.getInstance().getWatchFaceParams();
                            int corpWidth = watchFaceParamsDao.getWidth();
                            int corpHeight = watchFaceParamsDao.getHeight();
                            LogUtils.i("corpWidth =" + corpWidth + ",corpHeight =" + corpHeight);
                            bm = GetBitmapFromFile.getBitmapFromFile(file2, corpWidth, corpHeight, mContext);
                        } catch (Exception ignored) {
                        }
                    }
                    WatchFaceParams watchFaceParamsDao = SPUtil.getInstance().getWatchFaceParams();
                    if (watchFaceParamsDao.getScreenType() == 0) {
                        bm = roundedCornerBitmap(bm);
                    }
                    mNewImageWatchFaceBgName = createImageWatchFaceBgName();
                    String path = mImageWatchFaceBgPath + "/" + mNewImageWatchFaceBgName;
                    saveBitmap(bm, path);
                    riv_image_watch_face_preview.setImageBitmap(bm);
                    isImageWatchFaceBgChange = true;
                    break;
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void startPhotoZoom(Uri uri) {
        WatchFaceParams watchFaceParamsDao = SPUtil.getInstance().getWatchFaceParams();
        int corpWidth = watchFaceParamsDao.getWidth();
        int corpHeight = watchFaceParamsDao.getHeight();
        CropImage.activity(uri)
                .setGuidelines(CropImageView.Guidelines.ON)
                .setRequestedSize(corpWidth, corpHeight, CropImageView.RequestSizeOptions.RESIZE_EXACT)//解决有些图片裁剪得出239*239而导致更换不了表盘背景的问题
                .setMinCropResultSize(corpWidth, corpHeight)
                .setAspectRatio(corpWidth, corpHeight)//根据手表屏幕长方形或正方形进行背景裁剪，避免背景图被拉伸
                .start(this);

    }

    private void saveBitmap(Bitmap bitmap, String path) {
        File file = new File(path);
        if (file.exists()) {
            file.delete();
        }
        try {
            if (bitmap == null) {
                return;
            }
            file.createNewFile();
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    private final int SYNCING_MSG = 1;
    private final int SYNC_SUCCESS = 2;
    private final int SYNC_FAIL = 3;
    private final int DOWN_LOADING_MSG = 4;
    private final int DOWN_LOAD_SUCCESS = 52;
    private final int DOWN_LOAD_FAIL = 6;
    private final int FILE_UPLOAD_REQUIRED = 7;
    private final int SHOW_LOADING_MSG = 8;//showLoading
    private int mLastPercent = -1;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case SYNCING_MSG:
                    int percent = msg.arg1;
                    if (percent == 0) {
                        binding.tvSyncWatchFace.setTextColor(getResources().getColor(R.color.color_00a2));
                    }
                    progressBar.setProgress(percent);
                    binding.tvSyncWatchFace.setText(StringUtil.getInstance().getStringResources(R.string.syncing) + " " + percent + "%");
                    break;
                case SYNC_SUCCESS:
                    binding.tvSyncWatchFace.setTextColor(getResources().getColor(R.color.color_22));
                    binding.tvSyncWatchFace.setText(StringUtil.getInstance().getStringResources(R.string.sync_finish));
                    Flowable.timer(1, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread()).subscribe(s -> {
                        binding.tvSyncWatchFace.setText(StringUtil.getInstance().getStringResources(R.string.download_and_sync));
                        progressBar.setProgress(0);
                        binding.tvSyncWatchFace.setClickable(true);
                    });
                    Response<ImageWatchFace> response = mUteBleConnection.getImageWatchFace();
                    getImageWatchFaceResult(response.getData());
                    isImageWatchFaceBgChange = false;
                    break;
                case SYNC_FAIL:
//                    if (msg.arg1 == OnlineDialUtil.WATCH_REACH_UPPER_LIMIT) {
//                        Utils.showToast(ImageWatchFaceActivity.this, StringUtil.getInstance().getStringResources(R.string.watch_face_upper_limit));
//                    }
                    binding.tvSyncWatchFace.setTextColor(getResources().getColor(R.color.color_22));
                    binding.tvSyncWatchFace.setText(StringUtil.getInstance().getStringResources(R.string.sync_fail));
                    Flowable.timer(1, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread()).subscribe(s -> {
                        binding.tvSyncWatchFace.setText(StringUtil.getInstance().getStringResources(R.string.download_and_sync));
                        progressBar.setProgress(0);
                        binding.tvSyncWatchFace.setClickable(true);
                    });
                    break;
                case DOWN_LOADING_MSG:
                    setLoadingProgress(msg.arg1);
                    break;
                case DOWN_LOAD_SUCCESS:
                case DOWN_LOAD_FAIL:
                    if (mDownLoadCount <= 1) {
                        dismissLoading();
                    }
                    showLocalImageWatchFace();
                    downloadLocalImageWatchFace();
                    break;
//                case OnlineDialUtil.GET_IMAGE_WATCH_FACE_INFO_OK:
//                    getImageWatchFaceResult(imageWatchFace);
//                    break;
//                case OnlineDialUtil.SET_IMAGE_WATCH_FACE_INFO_OK:
//                    setImageWatchFaceResult(imageWatchFaceConfig);
//                    break;
                case FILE_UPLOAD_REQUIRED:
                    onWatchSingleFileRequired(singleFileRequired);
                    break;
                case SHOW_LOADING_MSG:
                    showLoading();
                    break;

                default:
                    break;
            }
        }
    };

    private void updateMyImageWatchFace() {
        if (mMyImageWatchFaceRecyclerAdapter.getItemCount() > 0) {
            mRecyclerView.setVisibility(View.VISIBLE);
            binding.tvDeleteEdit.setVisibility(View.VISIBLE);
            binding.tvNoAlbumWatchFace.setVisibility(View.GONE);
        } else {
            mRecyclerView.setVisibility(View.GONE);
            binding.tvDeleteEdit.setVisibility(View.GONE);
            binding.tvNoAlbumWatchFace.setVisibility(View.VISIBLE);
            mMyImageWatchFaceRecyclerAdapter.setEdit(false);
            binding.tvDeleteEdit.setText(StringUtil.getInstance().getStringResources(R.string.edit));
        }
    }

    private void updatePositionIndex(ImageWatchFace imageWatchFace) {
        mPositionIndex = imageWatchFace.getPositionIndex();
    }

    private void updateDeleteEdit() {
        if (mMyImageWatchFaceRecyclerAdapter.getEdit()) {
            binding.tvDeleteEdit.setText(StringUtil.getInstance().getStringResources(R.string.goal_done));
        } else {
            binding.tvDeleteEdit.setText(StringUtil.getInstance().getStringResources(R.string.edit));
        }
    }

    public void dismissLoading() {
        if (mGetAccountBalanceDialog != null) {
            mGetAccountBalanceDialog.dismissDialog();
        }
    }

    public void showLoading() {
        if (isActivityResume && mDownLoadCount > 0) {
            LogUtils.e(TAG, " 下载表盘对话框 showLoading downLoadCount = " + mDownLoadCount);
            if (mGetAccountBalanceDialog == null) {
                mGetAccountBalanceDialog = new CustomCardProgressDialog.Builder(this);
            }
            if (getRunningActivityName()) {
                mGetAccountBalanceDialog.create().show();
            } else {
                return;
            }
            mGetAccountBalanceDialog.setMessage("");
        }
    }

    public void showLoading2() {
        LogUtils.e(TAG, " 下载表盘对话框 showLoading downLoadCount = " + mDownLoadCount);
        if (mGetAccountBalanceDialog == null) {
            mGetAccountBalanceDialog = new CustomCardProgressDialog.Builder(this);
        }
        if (getRunningActivityName()) {
            mGetAccountBalanceDialog.create().show();
        } else {
            return;
        }
        mGetAccountBalanceDialog.setMessage("");
    }

    @Override
    public void onBackPressed() {
        doFinish();
    }

    private void setLoadingProgress(int progress) {
        LogUtils.e(TAG, " 下载表盘对话框 setLoadingProgress isActivityResume = " + isActivityResume + ",progress=" + progress);
        if (isActivityResume) {
            if (mGetAccountBalanceDialog != null) {
                mGetAccountBalanceDialog.setTipContent(String.format(StringUtil.getInstance().getStringResources(R.string.download_image_watch_face), mDownLoadCount));
                mGetAccountBalanceDialog.setMessage(progress + "%");
            }

        }
    }

    private void doFinish() {
        if (binding.tvSyncWatchFace.getText().toString().contains(StringUtil.getInstance().getStringResources(R.string.syncing))) {
            ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.syncing));
        } else {
            finish();
        }
    }

    private void updatePreWidgetPosition() {
        List<WatchFaceCustomInfo> result = SPUtil.getInstance().getWatchFaceCustomInfo();
        if (result != null && result.size() > 0) {
            List<WatchFaceCustomInfo.PositionBean> positionBeans = result.get(0).getPosition();
            if (positionBeans != null && positionBeans.size() > 0) {
                for (int i = 0; i < positionBeans.size(); i++) {
                    int widgetPosition = positionBeans.get(i).getWidgetPosition();
                    if (mPositionIndex == widgetPosition) {
                        BitmapUtil.loadBitmap(ImageWatchFaceActivity.this, positionBeans.get(i).getDefaultWidget(), riv_image_watch_face_widget);
                        break;
                    }
                }
            }
            LogUtils.e(TAG, "updatePreWidgetPosition positionBeans = " + new Gson().toJson(positionBeans));
            if (positionBeans == null) {
                return;
            }
            mImageWatchFacePositionRecyclerAdapter.notifyData(positionBeans, result.get(0).getDefaultBg(), mPositionIndex, mScreenCorner, screenType);
        }
    }

    public List<LocalImageWatchFaceInfo> getMyLocalImageWatchFace(List<ImageWatchFace.ImageInfo> list) {
        List<LocalImageWatchFaceInfo> localImageWatchFaceInfoList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            LocalImageWatchFaceInfo info = new LocalImageWatchFaceInfo();
            int index = list.get(i).getIndex();
            String name = list.get(i).getName();

            String path = MyApplication.getContext().getExternalFilesDir(null) + "/imageWatchFace/" + name;
            File file = new File(path);
            boolean isExists = file.exists();
            info.setIndex(index);
            info.setName(name);
            info.setFile(file);
            info.setExists(isExists);
            if (isExists) {
                WatchFaceParams watchFaceParamsDao = SPUtil.getInstance().getWatchFaceParams();
                int width = watchFaceParamsDao.getWidth();
                int height = watchFaceParamsDao.getHeight();
                Bitmap bm = GetBitmapFromFile.getBitmapFromFile(file, width, height, MyApplication.getContext());
                info.setBitmap(bm);
            }

            localImageWatchFaceInfoList.add(info);

        }

        for (int i = 0; i < localImageWatchFaceInfoList.size(); i++) {
            if (i == localImageWatchFaceInfoList.size() - 1) {
                localImageWatchFaceInfoList.get(i).setCurrentBg(true);
            }
        }
        return localImageWatchFaceInfoList;
    }

    public Bitmap roundedCornerBitmap(Bitmap bitmap) {
        try {
            Bitmap output = Bitmap.createBitmap(bitmap.getWidth(),
                    bitmap.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            final Paint paint = new Paint();
            final Rect rect = new Rect(0, 0, bitmap.getWidth(),
                    bitmap.getHeight());
            final RectF rectF = new RectF(new Rect(0, 0, bitmap.getWidth(),
                    bitmap.getHeight()));
            float roundPx = bitmap.getWidth() / 2f;
            float roundPy = bitmap.getHeight() / 2f;
            paint.setAntiAlias(true);
            canvas.drawARGB(0, 0, 0, 0);
            paint.setColor(Color.BLACK);
            canvas.drawRoundRect(rectF, roundPx, roundPy, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));

            final Rect src = new Rect(0, 0, bitmap.getWidth(),
                    bitmap.getHeight());

            canvas.drawBitmap(bitmap, src, rect, paint);
            return output;
        } catch (Exception e) {
            return bitmap;
        }
    }

    /**
     * 新建一个背景图的名称
     *
     * @return
     */
    public String createImageWatchFaceBgName() {
        String newName = System.currentTimeMillis() + ".png";
        LogUtils.i("createImageWatchFaceBgName newName = " + newName);
        return newName;
    }

    private boolean getRunningActivityName() {
        if (!ImageWatchFaceActivity.this.isFinishing()) {
            return true;
        } else {
            return false;
        }
    }

    DeviceNotifyListener mDeviceNotifyListener = new DeviceNotifyListener() {
        @Override
        public void onNotify(@NonNull UteBleDevice device, @NonNull Notify notify) {
            LogUtils.i(TAG, "onNotify notify = " + new Gson().toJson(notify));
            int eventType = notify.getType();
            switch (eventType) {
                case NotifyType.FILE_UPLOAD_REQUIRED:
                    singleFileRequired = (SingleFileRequired) notify.getData();
                    mHandler.sendEmptyMessage(FILE_UPLOAD_REQUIRED);
                    break;
            }
        }
    };

}
