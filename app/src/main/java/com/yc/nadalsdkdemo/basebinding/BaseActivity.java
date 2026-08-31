package com.yc.nadalsdkdemo.basebinding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewbinding.ViewBinding;

import com.yc.nadalsdkdemo.utils.ToastUtil;

public abstract class BaseActivity<T extends ViewBinding> extends AppCompatActivity implements View.OnClickListener {
    protected T binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 1. 由子类提供ViewBinding实例（无反射，编译期校验）
        binding = getViewBinding(getLayoutInflater());
        // 2. 设置布局
        setContentView(binding.getRoot());
//        // 3. 初始化通用逻辑（子类可重写）
//        initCommon();
//        // 4. 子类初始化逻辑
//        initView();
//        initData();
    }

    /**
     * 抽象方法：由子类实现，创建对应的ViewBinding实例
     * （核心：显式调用ViewBinding.inflate，符合Google规范）
     * @param inflater LayoutInflater
     * @return 对应页面的ViewBinding
     */
    protected abstract T getViewBinding(LayoutInflater inflater);

    /**
     * 通用初始化（子类可选择性重写）
     */
//    protected void initCommon() {
//    }

    /**
     * 视图初始化（子类实现）
     */
//    protected abstract void initView();

    /**
     * 数据初始化（子类实现）
     */
//    protected abstract void initData();

    /**
     * 点击事件处理（子类实现）
     * @param v 被点击的View
     */
    protected abstract void onViewClick(View v);

    @Override
    public void onClick(View v) {
        onViewClick(v);
    }

    /**
     * 绑定点击事件（直接通过ViewBinding获取控件，而非findViewById）
     * @param views 要绑定点击事件的控件（ViewBinding的控件对象）
     */
    protected void addClickListener(View... views) {
        for (View view : views) {
            if (view != null) {
                view.setOnClickListener(this);
            }
        }
    }

    protected void addClickListener(@IdRes int[] values) {
        if (binding != null) {
            for (@IdRes int id : values) {
                View view = binding.getRoot().findViewById(id);
                if (view != null) {
                    view.setOnClickListener(this);
                }
            }
        }
    }
    protected void showToastNoSupport() {
        ToastUtil.showToast("The device does not support this function");
    }
}
