package com.yc.nadalsdkdemo.utils;

import android.widget.Toast;

import com.yc.nadalsdkdemo.MyApplication;

public class ToastUtil {
    public static void showToast(String msg) {
        Toast.makeText(MyApplication.getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
