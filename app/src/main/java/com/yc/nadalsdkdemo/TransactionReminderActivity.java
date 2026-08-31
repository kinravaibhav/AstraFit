package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.transaction.TransactionDataBean;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.transaction.TransactionCode;
import com.yc.nadalsdk.constants.transaction.TransactionCycle;
import com.yc.nadalsdk.constants.transaction.TransactionOperationCode;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityTransactionReminderBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;

public class TransactionReminderActivity extends BaseActivity<ActivityTransactionReminderBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.getSupportTransactionCodes, R.id.queryTransactionParam, R.id.queryTransactionData, R.id.setTransactionData, R.id.changeTransactionData, R.id.deleteTransactionData});
        initHandler();
    }

    @Override
    protected ActivityTransactionReminderBinding getViewBinding(LayoutInflater inflater) {
        return ActivityTransactionReminderBinding.inflate(inflater);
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

            case R.id.getSupportTransactionCodes:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.getSupportTransactionCodes();
                LogUtils.e("getSupportTransactionCodes response =" + new Gson().toJson(response));
                break;
            case R.id.queryTransactionParam:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryTransactionParam(TransactionCode.CALENDAR_REMINDER);
                LogUtils.e("queryTransactionParam response =" + new Gson().toJson(response));

                break;
            case R.id.queryTransactionData:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryTransactionData(TransactionCode.CALENDAR_REMINDER);
                LogUtils.e("queryTransactionData response =" + new Gson().toJson(response));

                break;
            case R.id.setTransactionData: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                TransactionDataBean dataBean = new TransactionDataBean();
                dataBean.setEnable(true);
                dataBean.setTransactionId(9);
                dataBean.setTitle("新增我是文章的标题我是文章的标题我是");
                dataBean.setContent("新增暮色浸染的湖畔芦苇丛在晚风中暮色浸染的湖畔芦苇丛在晚风中暮色浸染的湖畔芦苇丛在晚风中");
//                dataBean.setTitle("");
//                dataBean.setContent("");
                dataBean.setTimestamp((int) (System.currentTimeMillis() / 1000) + 2 * 60 * 60);
                dataBean.setCycle(TransactionCycle.MONDAY | TransactionCycle.WEDNESDAY | TransactionCycle.FRIDAY);
                int operateCode = TransactionOperationCode.CREATE;
                response = mUteBleConnection.setTransactionData(TransactionCode.CALENDAR_REMINDER, operateCode, dataBean);
                LogUtils.e("setTransactionData response =" + new Gson().toJson(response));
            }

            break;
            case R.id.changeTransactionData: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                TransactionDataBean dataBean = new TransactionDataBean();
                dataBean.setEnable(true);
                dataBean.setTransactionId(9);
                dataBean.setTitle("修改我是文章的标题我是文章的标题我是");
                dataBean.setContent("修改暮色浸染的湖畔芦苇丛在晚风中暮色浸染的湖畔芦苇丛在晚风中暮色浸染的湖畔芦苇丛在晚风中");
                dataBean.setTimestamp((int) (System.currentTimeMillis() / 1000) + 2 * 60 * 60);
                dataBean.setCycle(TransactionCycle.MONDAY | TransactionCycle.WEDNESDAY | TransactionCycle.FRIDAY);
                int operateCode = TransactionOperationCode.CHANGE;
                response = mUteBleConnection.setTransactionData(TransactionCode.CALENDAR_REMINDER, operateCode, dataBean);
                LogUtils.e("setTransactionData response =" + new Gson().toJson(response));
            }

            break;
            case R.id.deleteTransactionData: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_TRANSACTION)) {
                    showToastNoSupport();
                    return;
                }
                List<Long> transactionIdList = new ArrayList<>();
                transactionIdList.add(9L);

                response = mUteBleConnection.deleteTransactionData(TransactionCode.CALENDAR_REMINDER, transactionIdList);
                LogUtils.e("setTransactionData response =" + new Gson().toJson(response));
            }

            break;


            default:
                break;

        }
    }


}