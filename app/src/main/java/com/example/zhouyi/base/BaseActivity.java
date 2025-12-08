package com.example.zhouyi.base;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.beihang.zhouyi.R;

public abstract class BaseActivity extends AppCompatActivity implements IBaseView {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutId());
        initView();
        initData();
    }

    // 获取布局ID（子类实现）
    protected abstract int getLayoutId();

    // 初始化View（子类实现）
    protected abstract void initView();

    // 初始化数据（子类实现）
    protected abstract void initData();

    @Override
    public void showLoading() {
        // 显示加载弹窗（可自定义）
    }

    @Override
    public void hideLoading() {
        // 隐藏加载弹窗
    }

    @Override
    public void showError(String msg) {
        // 显示错误提示（Toast或弹窗）
    }
}