package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.file.FileInfoRequest;
import com.yc.nadalsdk.bean.file.MusicPlaylistBean;
import com.yc.nadalsdk.bean.file.SyncFileRequest;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityFileTransferBinding;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileTransferActivity extends BaseActivity<ActivityFileTransferBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private int mPercent = 0;
    private int mLastPercent = 0;
    private String mPlaylistName1 = "五月天";//周杰伦,陈奕迅,邓紫棋,五月天

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.queryMusicDiskUsage, R.id.queryPlaylistDiskUsage, R.id.queryAllMusicFile, R.id.queryAllPlaylist, R.id.queryOneMusicFile, R.id.queryOnePlaylist, R.id.deleteAllMusicFile, R.id.deleteAllPlaylist, R.id.deleteOneMusicFile, R.id.deleteOnePlaylist, R.id.readMusicFileContent, R.id.readPlaylistContent, R.id.syncMusicFileContent, R.id.syncMusicFileContents, R.id.setMusicPlaylist});
        initHandler();
    }

    @Override
    protected ActivityFileTransferBinding getViewBinding(LayoutInflater inflater) {
        return ActivityFileTransferBinding.inflate(inflater);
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

            case R.id.queryMusicDiskUsage: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryMusicDiskUsage();
                LogUtils.e("queryMusicDiskUsage response =" + new Gson().toJson(response));
            }
            break;

            case R.id.queryAllMusicFile: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryAllMusicFile();
                LogUtils.e("queryAllMusicFile response =" + new Gson().toJson(response));
            }
            break;

            case R.id.queryOneMusicFile: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                String fileName = "test_music1.mp3";
                FileInfoRequest request = new FileInfoRequest(fileName);
                response = mUteBleConnection.queryOneMusicFile(request);
                LogUtils.e("queryOneMusicFile response =" + new Gson().toJson(response));
            }
            break;

            case R.id.deleteAllMusicFile: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.deleteAllMusicFile();
                LogUtils.e("deleteAllMusicFile response =" + new Gson().toJson(response));
            }
            break;

            case R.id.deleteOneMusicFile: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                String fileName = "test_music1.mp3";
                FileInfoRequest request = new FileInfoRequest(fileName);
                response = mUteBleConnection.deleteOneMusicFile(request);
                LogUtils.e("deleteOneMusicFile response =" + new Gson().toJson(response));
            }
            break;

            case R.id.readMusicFileContent: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                String fileName = "test_music1.mp3";
                FileInfoRequest request = new FileInfoRequest(fileName);
                response = mUteBleConnection.readMusicFileContent(request);
                LogUtils.e("readMusicFileContent response =" + new Gson().toJson(response));
            }
            break;

            case R.id.syncMusicFileContent: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                //测试文件test_music1.mp3在demo的\app\src\main\assets中,可自行复制到以下路径进行测试
                final String fileDirectory = UteBleClient.getContext().getExternalFilesDir(null) + "/music";
                String fileName = "test_music1.mp3";
                SyncFileRequest info = new SyncFileRequest();
                info.setFileName(fileName);
                info.setFile(new File(fileDirectory + File.separator + fileName));
                response = mUteBleConnection.syncMusicFileContent(info, mCallback);
                LogUtils.e("syncMusicFileContent response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncMusicFileContents: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                List<SyncFileRequest> infos = new ArrayList<>();
                final String fileDirectory = UteBleClient.getContext().getExternalFilesDir(null) + "/music";

                SyncFileRequest info = new SyncFileRequest();
                String fileName = "test_music1.mp3";
                info.setFileName(fileName);
                info.setFile(new File(fileDirectory + File.separator + fileName));
                infos.add(info);

                info = new SyncFileRequest();
                fileName = "test_music2.mp3";
                info.setFileName(fileName);
                info.setFile(new File(fileDirectory + File.separator + fileName));
                infos.add(info);

                info = new SyncFileRequest();
                fileName = "test_music3.mp3";
                info.setFileName(fileName);
                info.setFile(new File(fileDirectory + File.separator + fileName));
                infos.add(info);

                response = mUteBleConnection.syncMusicFileContents(infos, mCallback);
                LogUtils.e("syncMusicFileContents response =" + new Gson().toJson(response));
            }
            break;

            case R.id.queryPlaylistDiskUsage: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryPlaylistDiskUsage();
                LogUtils.e("queryPlaylistDiskUsage response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryAllPlaylist: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryAllPlaylist();
                LogUtils.e("queryAllPlaylist response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryOnePlaylist: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                FileInfoRequest request = new FileInfoRequest(mPlaylistName1);
                response = mUteBleConnection.queryOnePlaylist(request);
                LogUtils.e("queryOnePlaylist response =" + new Gson().toJson(response));
            }
            break;
            case R.id.deleteAllPlaylist: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.deleteAllPlaylist();
                LogUtils.e("deleteAllPlaylist response =" + new Gson().toJson(response));
            }
            break;

            case R.id.deleteOnePlaylist: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                FileInfoRequest request = new FileInfoRequest(mPlaylistName1);
                response = mUteBleConnection.deleteOnePlaylist(request);
                LogUtils.e("deleteOnePlaylist response =" + new Gson().toJson(response));
            }
            break;

            case R.id.readPlaylistContent: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                FileInfoRequest request = new FileInfoRequest(mPlaylistName1);
                response = mUteBleConnection.readPlaylistContent(request);
                LogUtils.e("readPlaylistContent response =" + new Gson().toJson(response));
            }
            break;
            case R.id.setMusicPlaylist: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_LOCAL_MUSIC)) {
                    showToastNoSupport();
                    return;
                }
                List<String> musicList1 = List.of("周杰伦 - 七里香", "周杰伦 - 青花瓷", "周杰伦 - 晴天", "周杰伦 - 夜曲", "周杰伦 - 双截棍", "周杰伦 - 东风破", "周杰伦 - 简单爱", "周杰伦 - 稻香", "周杰伦 - 听妈妈的话", "周杰伦 - 龙卷风", "周杰伦 - 爱在西元前", "周杰伦 - 发如雪", "周杰伦 - 菊花台", "周杰伦 - 千里之外", "周杰伦 - 珊瑚海", "周杰伦 - 不能说的秘密", "周杰伦 - 黑色幽默", "周杰伦 - 安静", "周杰伦 - 星晴", "周杰伦 - 半岛铁盒", "周杰伦 - 以父之名", "周杰伦 - 轨迹", "周杰伦 - 断了的弦", "周杰伦 - 彩虹", "周杰伦 - 给我一首歌的时间");
                List<String> musicList2 = List.of("陈奕迅 - 十年", "陈奕迅 - 浮夸", "陈奕迅 - K歌之王", "陈奕迅 - 富士山下", "陈奕迅 - 最佳损友", "陈奕迅 - 爱情转移", "陈奕迅 - 红玫瑰", "陈奕迅 - 白玫瑰", "陈奕迅 - 淘汰", "陈奕迅 - 好久不见", "陈奕迅 - 单车", "陈奕迅 - 葡萄成熟时", "陈奕迅 - 岁月如歌", "陈奕迅 - 陀飞轮", "陈奕迅 - 一丝不挂", "陈奕迅 - 任我行", "陈奕迅 - 苦瓜", "陈奕迅 - 无条件", "陈奕迅 - 你给我听好", "陈奕迅 - 阴天快乐");
                List<String> musicList3 = List.of("G.E.M.邓紫棋 - 光年之外", "G.E.M.邓紫棋 - 泡沫", "G.E.M.邓紫棋 - 来自天堂的魔鬼", "G.E.M.邓紫棋 - 喜欢你", "G.E.M.邓紫棋 - 多远都要在一起");
                List<String> musicList4 = List.of("五月天 - 温柔", "五月天 - 倔强", "五月天 - 突然好想你", "五月天 - 志明与春娇", "五月天 - 你不是真正的快乐", "五月天 - 恋爱ing", "五月天 - 孙悟空", "五月天 - 天使", "五月天 - 憨人", "五月天 - 我不愿让你一个人", "五月天 - 派对动物", "五月天 - 后来的我们", "五月天 - 干杯", "五月天 - 人生海海", "五月天 - 知足", "五月天 - 如果我们不曾相遇", "五月天 - 诺亚方舟", "五月天 - 盛夏光年", "五月天 - 伤心的人别听慢歌", "五月天 - 顽固", "五月天 - 少年他的奇幻漂流");
                List<String> musicList5 = new ArrayList<>();
                List<String> test_music = List.of("test_music1", "test_music2", "test_music3");
                MusicPlaylistBean bean = new MusicPlaylistBean("test_music", test_music);
//                MusicPlaylistBean bean = new MusicPlaylistBean("我是空的列表3", musicList5);
                response = mUteBleConnection.setMusicPlaylist(bean, mCallback);
                LogUtils.e("syncPlaylistContent response =" + new Gson().toJson(response));
            }
            break;

            default:
                break;

        }
    }

    private final FileService.Callback mCallback = new FileService.Callback() {
        @Override
        public void onProgress(int progress, int total) {
            mPercent = 100 * progress / total;
            if (mLastPercent != mPercent) {
                Message message = new Message();
                message.what = SYNCING_MSG;
                message.arg1 = mPercent;
                mHandler.sendMessage(message);
                mLastPercent = mPercent;
            }
        }

        @Override
        public void onCompleted() {
            LogUtils.e("onCompleted");
            Message message = new Message();
            message.what = SYNC_FINISH_MSG;
            mHandler.sendMessage(message);
        }

        @Override
        public void onFail(int code, Throwable throwable) {
            String error = "onFail code =" + code + ",throwable =" + throwable.getMessage();
            LogUtils.e(error);
            Message message = new Message();
            message.what = SYNC_FAIL_MSG;
            message.obj = error;
            mHandler.sendMessage(message);
        }
    };
    private final int START_SYNC_MSG = 1;
    private final int SYNCING_MSG = 2;
    private final int SYNC_FINISH_MSG = 3;
    private final int SYNC_FAIL_MSG = 4;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case START_SYNC_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing));

                    break;
                case SYNCING_MSG:
                    int percent = msg.arg1;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing) + " " + percent + "%");
                    break;
                case SYNC_FINISH_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_finish));
                    break;
                case SYNC_FAIL_MSG:
                    String error = (String) msg.obj;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_fail) + "," + error);
                    break;
                default:
                    break;
            }
        }
    };
}