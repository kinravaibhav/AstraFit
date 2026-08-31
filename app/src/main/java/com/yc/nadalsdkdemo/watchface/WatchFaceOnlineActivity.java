package com.yc.nadalsdkdemo.watchface;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.watchface.bean.ApplyWatchFace;
import com.yc.nadalsdk.watchface.bean.WatchFaceAllClassInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceByClass;
import com.yc.nadalsdk.watchface.bean.WatchFaceFile;
import com.yc.nadalsdk.watchface.bean.WatchFaceInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceOnlineInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceOnlineOneInfo;
import com.yc.nadalsdk.watchface.bean.WatchFaceParams;
import com.yc.nadalsdk.watchface.open.WatchFaceUtil;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityWacthFaceOnlineBinding;
import com.yc.nadalsdkdemo.utils.NetworkUtils;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class WatchFaceOnlineActivity extends BaseActivity<ActivityWacthFaceOnlineBinding> {
    private static final String TAG = "WatchFaceOnlineActivity";
    private ProgressDialog mProgressDialog;
    private UteBleConnection mUteBleConnection;
    private List<WatchFaceOnlineOneInfo> mWatchFaceList = new ArrayList<>();
    private WatchFaceOnlineOneInfo mWatchFaceOnlineOneInfo;
    private WatchFaceOnlineAdapter mWatchFaceOnlineAdapter;
    private Context mContext;
    private int watchFaceTotalCount = 0;//总个数
    private int watchFaceSecCount = 0;//多少组
    private final int watchFaceSec = 9;//每次获取9个表盘
    private String binFileName = "";//bin文件名称（包括后缀名.bin）
    private String binFileFolder = "";//bin文件下载保存的文件夹
    private String binFilePath = "";//bin文件路径

    private int maxWatchFaceCount = 0;//最大在线表盘个数
    private boolean getWatchFaceSuccess = false;

    private WatchFaceParams watchFaceParams;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = MyApplication.getContext();
        mProgressDialog = new ProgressDialog(this);
        mWatchFaceOnlineAdapter = new WatchFaceOnlineAdapter(mContext);
        binding.mGridView.setAdapter(mWatchFaceOnlineAdapter);
        binding.mGridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                LogUtils.i("点击了 position = " + position);
                if (isUpperLimit()) {
                    ToastUtil.showToast("在线表盘已达上限，请先删除部分在线表盘");
                } else {
                    mWatchFaceOnlineOneInfo = mWatchFaceList.get(position);
                    OnClickWatchFace(mWatchFaceOnlineOneInfo);
                }
            }
        });
        mUteBleConnection = UteBleClient.getUteBleClient().getUteBleConnection();
        getWatchFaceParams();

        addClickListener(new int[]{R.id.bt_load_more, R.id.bt_delete_watch_face_online, R.id.getWatchFaceExtinguish, R.id.getWatchFaceAllClass, R.id.getWatchFaceByClass, R.id.getWatchFaceByClassId});
    }

    @Override
    protected ActivityWacthFaceOnlineBinding getViewBinding(LayoutInflater inflater) {
        return ActivityWacthFaceOnlineBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        switch (v.getId()) {
            case R.id.bt_load_more:
                getWatchFaceParams();
                break;
            case R.id.bt_delete_watch_face_online:
                deleteWatchFace();
                break;
            case R.id.getWatchFaceExtinguish:
                getWatchFaceExtinguish();
                break;
            case R.id.getWatchFaceAllClass:
                getWatchFaceAllClass();
                break;
            case R.id.getWatchFaceByClass:
                getWatchFaceByClass();
                break;
            case R.id.getWatchFaceByClassId:
                getWatchFaceByClassId();
                break;
            default:
                break;
        }
    }

    private void getWatchFaceParams() {
        LogUtils.i(TAG, "getWatchFaceParams =" + getWatchFaceSuccess);
        if (getWatchFaceSuccess) {
            reload();
        } else {
            //先获取表盘参数
            Response<WatchFaceParams> response = mUteBleConnection.getWatchFaceParams();
            LogUtils.i(TAG, "getWatchFaceParams response=" + new Gson().toJson(response));
            //获取成功后，和服务器读取在线表盘信息
            if (response.isSuccess()) {
                getWatchFaceSuccess = true;
                watchFaceParams = response.getData();
                reload();
            }
        }
    }

    private void reload() {
        if (watchFaceSecCount != 0 && watchFaceSecCount * watchFaceSec >= watchFaceTotalCount) {
            ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.no_more));
        } else {
            String languageType = StringUtil.getInstance().getPhoneLanguage();
            if (NetworkUtils.getInstance().isNetworkAvailable()) {
                loadWatchFaceData(watchFaceSec * watchFaceSecCount, watchFaceSec * (watchFaceSecCount + 1) - 1, languageType);//获取第0个到第8个
                watchFaceSecCount++;
            } else {
                ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.network_disable));
            }
        }
    }

    //判断设备端的在线表盘是否已达上线
    private boolean isUpperLimit() {
        boolean result = false;
        Response<WatchFaceInfo> response = mUteBleConnection.getWatchFaceInfo(0);
        LogUtils.i(TAG, "getWatchFaceInfo = " + new Gson().toJson(response));
        if (response.isSuccess()) {
            int count = 0;
            WatchFaceInfo watchFaceInfo = response.getData();
            List<WatchFaceInfo.WatchFace> watchFaceList = watchFaceInfo.getWorkFaceList();
            for (WatchFaceInfo.WatchFace watchFace : watchFaceList) {
                int type = watchFace.getType();
                if (WatchFaceUtil.watchFaceMode(WatchFaceInfo.WATCH_FACE_PRESET, type) || WatchFaceUtil.watchFaceMode(WatchFaceInfo.WATCH_FACE_GOOGLE_PRESET, type)) {

                } else {
                    count++;
                }
            }
            int maxCount = watchFaceParams.getWatchFaceCount();
            LogUtils.i(TAG, "maxCount = " + maxCount + ",count =" + count);
            if (count >= maxCount) {
                result = true;
            }
        }
        return result;
    }

    //删除表盘
    private void deleteWatchFace() {
        Response<WatchFaceInfo> response = mUteBleConnection.getWatchFaceInfo(0);
        LogUtils.i(TAG, "getWatchFaceInfo = " + new Gson().toJson(response));
        if (response.isSuccess()) {
            WatchFaceInfo watchFaceInfo = response.getData();
            List<WatchFaceInfo.WatchFace> watchFaceList = watchFaceInfo.getWorkFaceList();
            if (watchFaceList != null && watchFaceList.size() > 0) {
                for (WatchFaceInfo.WatchFace watchFace : watchFaceList) {
                    int type = watchFace.getType();
                    //这里删除第一个，具体删除哪个APP可以根据自己的业务逻辑处理
                    boolean isSupDelete = WatchFaceUtil.watchFaceMode(WatchFaceInfo.WATCH_FACE_SUPPORT_DELETION, type);
                    if (isSupDelete) {
                        ApplyWatchFace applyWatchFace1 = new ApplyWatchFace();
                        applyWatchFace1.setId(watchFace.getId());
                        applyWatchFace1.setVersion(watchFace.getVersion());
                        applyWatchFace1.setOperate(ApplyWatchFace.WATCH_FACE_OPERATE_DELETE);
                        Response<ApplyWatchFace> deleteResponse = mUteBleConnection.applyWatchFace(applyWatchFace1);
                        LogUtils.i(TAG, "deleteResponse = " + new Gson().toJson(deleteResponse));
                        break;
                    }
                }
            }
        }
    }

    public final static int SYNC_WATCH_FACE_SUCCESS = 5;//发送完成，成功
    public final static int SYNC_WATCH_FACE_FAIL = 6;//发送失败
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case SYNC_WATCH_FACE_SUCCESS:
                    LogUtils.i("发送完成，成功");
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.sync_watch_face_success));
                    mProgressDialog.dismiss();
                    break;
                case SYNC_WATCH_FACE_FAIL:
                    LogUtils.i("发送失败");
                    ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.sync_watch_face_fail));
                    mProgressDialog.dismiss();
                    break;
            }

        }
    };

    /**
     * 访问服务器获取表盘信息并显示到界面
     *
     * @param startWatchFace 从第startWatchFace个表盘开始获取
     * @param endWatchFace   从第startWatchFace个表盘开始获取，获取到第endWatchFace个表盘
     * @param languageType   语言类型
     */
    @SuppressLint("CheckResult")
    private void loadWatchFaceData(int startWatchFace, int endWatchFace, String languageType) {
        try {
            Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                WatchFaceOnlineInfo info = WatchFaceUtil.getInstance().getWatchFaceOnlineInformation(startWatchFace, endWatchFace, languageType);
                return info;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                WatchFaceOnlineInfo info = v;
                int flag = info.getFlag();
                LogUtils.i("loadWatchFaceData flag =" + flag);
                if (flag > 0) {
                    watchFaceTotalCount = info.getTotalCount();
                    List<WatchFaceOnlineOneInfo> watchFaceOnlineOneInfoList = info.getWatchFaceOnlineOneInfoList();
                    mWatchFaceList.addAll(watchFaceOnlineOneInfoList);
                    mWatchFaceOnlineAdapter.setWatchList(mWatchFaceList);
                } else {
                    LogUtils.d("服务器没有该设备的在线表盘");
                }

            }, v -> {
//                ToastUtil.showToast(getContext(), getString(R.string.confire_is_network_available));
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void getWatchFaceByClassId() {
        String languageType = StringUtil.getInstance().getPhoneLanguage();
        String classId = "100005";//classId通过接口 getWatchFaceByClass 或 getWatchFaceAllClass 获取
        try {
            Disposable disposable =  Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                WatchFaceOnlineInfo info = WatchFaceUtil.getInstance().getWatchFaceOnlineInformation(0, 1, languageType,classId);
                return info;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                WatchFaceOnlineInfo info = v;
                int flag = info.getFlag();
                LogUtils.i("loadWatchFaceData flag =" + flag);
                if (flag > 0) {
                    watchFaceTotalCount = info.getTotalCount();
                    List<WatchFaceOnlineOneInfo> watchFaceOnlineOneInfoList = info.getWatchFaceOnlineOneInfoList();
                    mWatchFaceList.addAll(watchFaceOnlineOneInfoList);
                    mWatchFaceOnlineAdapter.setWatchList(mWatchFaceList);
                } else {
                    LogUtils.d("服务器没有该设备的在线表盘");
                }

            }, v -> {
//                ToastUtil.showToast(getContext(), getString(R.string.confire_is_network_available));
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * 下载被选中的表盘bin文件
     *
     * @param watchFaceOnlineOneInfo
     */
    @SuppressLint("CheckResult")
    private void OnClickWatchFace(WatchFaceOnlineOneInfo watchFaceOnlineOneInfo) {
        mProgressDialog.show();
        mProgressDialog.setCanceledOnTouchOutside(false);
        mProgressDialog.setCancelable(false);
        mProgressDialog.setMessage(StringUtil.getInstance().getStringResources(R.string.downLoading));
        Flowable.just(0).map(integer -> {
            binFileName = watchFaceOnlineOneInfo.getTitle() + ".bin";
            binFileFolder = mContext.getExternalFilesDir(null).getAbsolutePath() + File.separator + "online/";
            int status = WatchFaceUtil.getInstance().downloadFile(watchFaceOnlineOneInfo.getResouce(), binFileFolder, binFileName);
            LogUtils.i("下载结果状态 =" + status);
            if (status == -1) {
                ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.downError));
                mProgressDialog.dismiss();
            }
            return status;
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
            if (v == 0) {
                mProgressDialog.setMessage(StringUtil.getInstance().getStringResources(R.string.syncing));
                uploadWatchFace();
            }
        }, throwable -> {
            ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.downError));
            mProgressDialog.dismiss();
        });
    }


    //上传表盘文件
    private void uploadWatchFace() {
        WatchFaceFile watchFaceFile = new WatchFaceFile();
        String path = binFileFolder;
        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File file = new File(path, binFileName);
        LogUtils.e("file =" + file);
        watchFaceFile.setFile(file);
        mUteBleConnection.uploadWatchFace(watchFaceFile, mCallback);
    }

    private FileService.Callback mCallback = new FileService.Callback() {
        @Override
        public void onProgress(int progress, int total) {
            if (total > 0) {
                int mPercent = 100 * progress / total;
                mProgressDialog.setMessage(StringUtil.getInstance().getStringResources(R.string.syncing) + mPercent + "%");
            }

        }

        @Override
        public void onCompleted() {
            LogUtils.e("Sync Success " + ",Thread =" + Thread.currentThread().getId());
            mHandler.sendEmptyMessage(SYNC_WATCH_FACE_SUCCESS);
        }

        @Override
        public void onFail(int code, Throwable throwable) {
            LogUtils.e("onFail code =" + code + ",throwable =" + throwable.getMessage() + ",Thread =" + Thread.currentThread().getId());
            Message message = new Message();
            message.what = SYNC_WATCH_FACE_FAIL;
            message.arg1 = code;
            mHandler.sendMessage(message);
        }
    };

    private boolean isGetWatchFaceParams() {
        if (!getWatchFaceSuccess) {
            ToastUtil.showToast("请先调用" + StringUtil.getInstance().getStringResources(R.string.getWatchFaceParams));
        }
        return getWatchFaceSuccess;
    }

    private void getWatchFaceExtinguish() {
        if (isGetWatchFaceParams()) {
            Disposable disposable = Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
                String languageType = StringUtil.getInstance().getPhoneLanguage();
                WatchFaceOnlineInfo info = WatchFaceUtil.getInstance().getWatchFaceExtinguish(0, 5, languageType);
                return info;
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
                WatchFaceOnlineInfo info = v;
                int flag = info.getFlag();
                LogUtils.i("getWatchFaceExtinguish flag =" + flag);
                if (flag > 0) {
                    int extinguishTotalCount = info.getTotalCount();
                    LogUtils.i("熄屏表盘总数数 =" + extinguishTotalCount);
                    List<WatchFaceOnlineOneInfo> watchFaceOnlineOneInfoList = info.getWatchFaceOnlineOneInfoList();
                    mWatchFaceList.addAll(watchFaceOnlineOneInfoList);
                    mWatchFaceOnlineAdapter.setWatchList(mWatchFaceList);
                } else {
                    LogUtils.d("服务器没有该设备的熄屏表盘");
                }

            }, v -> {
//                ToastUtil.showToast(getContext(), getString(R.string.confire_is_network_available));
            });
        }
    }

    private void getWatchFaceAllClass() {
        Disposable disposable = Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
            String languageType = StringUtil.getInstance().getPhoneLanguage();
            WatchFaceAllClassInfo info = WatchFaceUtil.getInstance().getWatchFaceAllClass(languageType);
            return info;
        }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
            WatchFaceAllClassInfo info = v;
            int flag = info.getFlag();
            LogUtils.i("getWatchFaceAllClass =" + new Gson().toJson(info));
        }, v -> {
        });
    }
    private void getWatchFaceByClass() {
        Disposable disposable = Flowable.just(0).subscribeOn(Schedulers.io()).map(integer -> {
            String languageType = StringUtil.getInstance().getPhoneLanguage();
            WatchFaceByClass info = WatchFaceUtil.getInstance().getWatchFaceByClass(0,1,languageType);
            return info;
        }).observeOn(AndroidSchedulers.mainThread()).subscribe(v -> {
            WatchFaceByClass info = v;
            int flag = info.getFlag();
            LogUtils.i("getWatchFaceByClass =" + new Gson().toJson(info));
        }, v -> {
        });
    }



}
