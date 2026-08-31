package com.yc.nadalsdkdemo.clip;

import android.bluetooth.BluetoothGattCharacteristic;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.ClipDeviceWriteListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.GBUtils;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityClipCustomBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

/**
 * @author jc.huang
 * @date 2025/11/11
 * 合入定制uuid,定制读写方法开放给客户
 */
public class ClipCustomActivity extends BaseActivity<ActivityClipCustomBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.btSendCommand});
        mUteBleConnection.setClipDeviceWriteListener(mClipDeviceWriteListener);
    }

    @Override
    protected ActivityClipCustomBinding getViewBinding(LayoutInflater inflater) {
        return ActivityClipCustomBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        if (!mUteBleClient.isConnected()) {
            ToastUtil.showToast("Please connect the device first");
        }
        switch (v.getId()) {
            case R.id.btSendCommand:
                String cmdStr = "01010002010130313233343536373839303132333435";
                byte[] cmd = GBUtils.getInstance().hexStringToBytes(cmdStr);
                mUteBleConnection.sendDataToClipDevice(cmd);
                break;
            default:
        }

    }

    private final ClipDeviceWriteListener mClipDeviceWriteListener = new ClipDeviceWriteListener() {
        @Override
        public void onClipDeviceWrite(BluetoothGattCharacteristic characteristic, int status) {
            LogUtils.i("onClipDeviceWrite status =" + status);
            final byte[] data = characteristic.getValue();
            if (data != null && data.length > 0) {
                LogUtils.i("onClipDeviceWrite : " + GBUtils.getInstance().bytes2HexString(data));
            }
        }

        @Override
        public void onClipDeviceNotify(BluetoothGattCharacteristic characteristic) {

            final byte[] data = characteristic.getValue();
            if (data != null && data.length > 0) {
                LogUtils.i("onClipDeviceNotify : " + GBUtils.getInstance().bytes2HexString(data));
            }

        }
    };
}