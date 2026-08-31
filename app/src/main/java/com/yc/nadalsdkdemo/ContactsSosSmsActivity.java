package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.ContactsInfo;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.SmsReplyInfo;
import com.yc.nadalsdk.bean.SosCallInfo;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.ContactsQueryListener;
import com.yc.nadalsdk.listener.ContactsSyncListener;
import com.yc.nadalsdk.listener.SmsReplySyncListener;
import com.yc.nadalsdk.listener.SosCallQueryListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityContactsSosSmsBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;


public class ContactsSosSmsActivity extends BaseActivity<ActivityContactsSosSmsBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.syncContactsInfoToDevice, R.id.deleteDeviceAllContacts, R.id.queryDeviceContactsInfo,
                R.id.syncSosCallInfo,R.id.deleteDeviceSosCall, R.id.queryDeviceSosCallInfo, R.id.setSmsReplyEnable,R.id.querySmsReplyEnable, R.id.syncSmsReplyContent});
        initHandler();
    }

    @Override
    protected ActivityContactsSosSmsBinding getViewBinding(LayoutInflater inflater) {
        return ActivityContactsSosSmsBinding.inflate(inflater);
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
            case R.id.syncContactsInfoToDevice: {
                ContactsSyncListener contactsSyncListener = new ContactsSyncListener() {
                    @Override
                    public void onContactsSyncState(int state) {
                        LogUtils.i("onContactsSyncState state =" + state);
                    }

                    @Override
                    public void onContactsSyncProgress(int progress) {
                        LogUtils.i("onContactsSyncProgress progress =" + progress);
                    }
                };
                List<ContactsInfo> list = new ArrayList<>();
                for (int i = 0; i < 45 ; i++) {
                    ContactsInfo info = new ContactsInfo();
                    String ser;
                    if (i < 10) {
                        ser = ("0" + i);
                    } else {
                        ser = String.valueOf(i);
                    }
                    info.setPhone("185123455" + ser);
                    info.setName("联系人姓名" + ser);
                    list.add(info);
                    LogUtils.i("syncContactsInfoToDevice info =" + new Gson().toJson(info));
                }
                response = mUteBleConnection.syncContactsInfoToDevice(list, contactsSyncListener);
                LogUtils.i("syncContactsInfoToDevice response =" + new Gson().toJson(response));
            }
            break;
            case R.id.deleteDeviceAllContacts: {
                ContactsSyncListener contactsSyncListener = new ContactsSyncListener() {
                    @Override
                    public void onContactsSyncState(int state) {
                        LogUtils.i("onContactsSyncState state =" + state);
                    }

                    @Override
                    public void onContactsSyncProgress(int progress) {
                        LogUtils.i("onContactsSyncProgress progress =" + progress);
                    }
                };
                List<ContactsInfo> list = new ArrayList<>();
                response = mUteBleConnection.syncContactsInfoToDevice(list, contactsSyncListener);
                LogUtils.i("syncContactsInfoToDevice response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryDeviceContactsInfo: {
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_QUERY_DEVICE_ADDRESS_BOOK_SOS)) {
                    showToastNoSupport();
                    return;
                }
                ContactsQueryListener contactsQueryListener = new ContactsQueryListener() {

                    @Override
                    public void onSuccess(List<ContactsInfo> list) {
                        LogUtils.i("queryDeviceContactsInfo onSuccess =" + new Gson().toJson(list));
                    }

                    @Override
                    public void onFail(int errorCode) {
                        LogUtils.i("queryDeviceContactsInfo onFail =" + errorCode);
                    }
                };
                response = mUteBleConnection.queryDeviceContactsInfo(contactsQueryListener);
                LogUtils.i("queryDeviceContactsInfo response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncSosCallInfo: {
                List<SosCallInfo> list = new ArrayList<>();
                for (int i = 0; i < 1; i++) {
                    SosCallInfo info = new SosCallInfo();
                    String ser = "0" + i;
                    info.setPhone("185123455" + ser);
                    info.setName("我是SOS的姓名" + ser);
                    list.add(info);
                }
                response = mUteBleConnection.syncSosCallInfo(list);
                LogUtils.i("syncSosCallInfo response =" + new Gson().toJson(response));
            }
            break;
            case R.id.deleteDeviceSosCall: {
                List<SosCallInfo> list = new ArrayList<>();
                response = mUteBleConnection.syncSosCallInfo(list);
                LogUtils.i("syncSosCallInfo response =" + new Gson().toJson(response));
            }
            break;
            case R.id.queryDeviceSosCallInfo: {
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_QUERY_DEVICE_ADDRESS_BOOK_SOS)) {
                    showToastNoSupport();
                    return;
                }
                SosCallQueryListener sosCallQueryListener = new SosCallQueryListener() {

                    @Override
                    public void onSuccess(List<SosCallInfo> list) {
                        LogUtils.i("queryDeviceSosCallInfo onSuccess =" + new Gson().toJson(list));
                    }

                    @Override
                    public void onFail(int errorCode) {
                        LogUtils.i("queryDeviceSosCallInfo onFail =" + errorCode);
                    }
                };
                response = mUteBleConnection.queryDeviceSosCallInfo(sosCallQueryListener);
                LogUtils.i("queryDeviceSosCallInfo response =" + new Gson().toJson(response));
            }
            break;
            case R.id.setSmsReplyEnable: {
                response = mUteBleConnection.setSmsReplyEnable(true);
                LogUtils.i("setSmsReplyEnable response =" + new Gson().toJson(response));
            }
            break;
            case R.id.querySmsReplyEnable: {
                response = mUteBleConnection.querySmsReplyEnable();
                LogUtils.i("querySmsReplyEnable response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncSmsReplyContent: {
                SmsReplySyncListener smsReplySyncListener = new SmsReplySyncListener() {
                    @Override
                    public void onSmsReplySyncState(int state) {
                        LogUtils.i("onSmsReplySyncState state =" + state);
                    }

                    @Override
                    public void onSmsReplySyncProgress(int progress) {
                        LogUtils.i("onSmsReplySyncProgress progress =" + progress);
                    }
                };

                List<SmsReplyInfo> list = new ArrayList<>();
                for (int i = 0; i < 8; i++) {
                    SmsReplyInfo info = new SmsReplyInfo();
                    String ser = "0" + i;
                    info.setContent("快捷短信回复内容" + ser);
                    list.add(info);
                }
                response = mUteBleConnection.syncSmsReplyContent(list, smsReplySyncListener);
                LogUtils.i("syncSmsReplyContent response =" + new Gson().toJson(response));
            }
            break;
            default:
                break;
        }
    }
}