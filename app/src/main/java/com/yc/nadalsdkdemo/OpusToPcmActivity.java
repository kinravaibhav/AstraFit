package com.yc.nadalsdkdemo;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.jieli.jl_audio_decode.callback.OnStateCallback;
import com.jieli.jl_audio_decode.exceptions.OpusException;
import com.jieli.jl_audio_decode.opus.OpusManager;
import com.molihuan.pathselector.PathSelector;
import com.molihuan.pathselector.entity.FileBean;
import com.molihuan.pathselector.fragment.BasePathSelectFragment;
import com.molihuan.pathselector.listener.CommonItemListener;
import com.molihuan.pathselector.utils.MConstants;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityOpusToPcmBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class OpusToPcmActivity extends BaseActivity<ActivityOpusToPcmBinding> {
    private List<String> needPermission;
    private String[] permissionArray = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

    private String mFilePath = "";
    private String mFileName = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addClickListener(new int[]{R.id.bt_select_file, R.id.bt_start_ota});
        askMultiplePermission();

    }

    @Override
    protected ActivityOpusToPcmBinding getViewBinding(LayoutInflater inflater) {
        return ActivityOpusToPcmBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        switch (v.getId()) {
            case R.id.bt_start_ota:
                if (!TextUtils.isEmpty(mFilePath)) {
                    doDecode(mFilePath);
                } else {
                    ToastUtil.showToast("请先选择opus文件");
                }

                break;

            case R.id.bt_select_file:
                onFilePick();
                break;

        }
    }


    public void askMultiplePermission() {
        needPermission = new ArrayList<>();
        for (String permissionName : permissionArray) {
            if (!checkIsAskPermission(this, permissionName)) {
                needPermission.add(permissionName);
            }
        }
    }

    public boolean checkIsAskPermission(Context context, String permission) {
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
            return false;
        } else {
            return true;
        }
    }


    public void onFilePick() {
        //如果没有权限会自动申请权限
        PathSelector.build(this, MConstants.BUILD_DIALOG)//Dialog构建方式
                .setMorePopupItemListeners(new CommonItemListener("OK") {
                    @Override
                    public boolean onClick(View v, TextView tv, List<FileBean> selectedFiles, String currentPath, BasePathSelectFragment pathSelectFragment) {
                        //取消dialog弹窗
                        pathSelectFragment.dismiss();

                        for (FileBean fileBean : selectedFiles) {
                            LogUtils.v("file_sel:" + fileBean.getPath() + ",name =" + fileBean.getName());
                            mFilePath = fileBean.getPath();
                            mFileName = fileBean.getName();
                            updateTextView(binding.tvFile, mFilePath);
                        }

                        return false;
                    }
                }).show();//开始构建
    }


    void updateTextView(final TextView view, final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                view.setText(text);
            }
        });
    }


    private final OnStateCallback mCallback = new OnStateCallback() {
        @Override
        public void onStart() {

        }

        @Override
        public void onComplete(String s) {

        }

        @Override
        public void onError(int i, String s) {

        }
    };

    public void doDecode(String path) {
        decodeOpusFileToPcm(path, mCallback);
    }

    /**
     * 将opus格式的文件转为pcm格式的文件，然后将pcm格式的文件传入chat api 转为文字
     */
    private void decodeOpusFileToPcm(String inFilePath, OnStateCallback callback) {
        OpusManager opusManager;
        try {
            opusManager = new OpusManager();
        } catch (OpusException e) {
            e.printStackTrace();
            LogUtils.e("opus初始化失败");
            return;
        }
        String inFile = inFilePath;

        String filePath = MyApplication.getContext().getExternalCacheDir() + "/chat/";
        File dir = new File(filePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

//        String opusFileName = "tempOpusVoice.opus";
        String pcmFileName = mFileName.replace(".opus", ".pcm");
        String outFile = filePath + pcmFileName;
        LogUtils.e("开始opus解码 inFile =" + inFile + ",outFile  = " + outFile + ",opusManager  = " + opusManager);
        OpusManager finalOpusManager = opusManager;
        opusManager.decodeFile(inFile, outFile, new OnStateCallback() {
            @Override
            public void onStart() {
                LogUtils.e("开始opus解码");
                if (callback != null) {
                    callback.onStart();
                }
            }

            @Override
            public void onComplete(String s) {
                LogUtils.e("解码成功>>>输出路径：s = " + s);
                if (callback != null) {
                    callback.onComplete(s);
                }
                finalOpusManager.release();
                updateTextView(binding.tvOutFile, "解码成功>>>输出路径：" + s);
            }

            @Override
            public void onError(int i, String s) {
                LogUtils.e("解码错误：i = " + i + ",s = " + s);
                updateTextView(binding.tvOutFile, "解码错误：code = " + i + ",msg = " + s);
                if (callback != null) {
                    callback.onError(i, s);
                }
                finalOpusManager.release();
            }
        });
    }

}
