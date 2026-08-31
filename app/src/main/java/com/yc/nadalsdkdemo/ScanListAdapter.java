package com.yc.nadalsdkdemo;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;

import com.yc.nadalsdk.scan.UteScanDevice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanListAdapter extends BaseAdapter {
    private List<UteScanDevice> deviceList;
    Context mContext;

    public ScanListAdapter(Context context) {
        super();
        mContext = context;
        deviceList = new ArrayList<>();
    }

    public void addScanDevice(UteScanDevice device) {
        boolean repeat = false;
        for (int i = 0; i < deviceList.size(); i++) {
            if (deviceList.get(i).getDevice().getAddress().equals(device.getDevice().getAddress())) {
                deviceList.remove(i);
                repeat = true;
                deviceList.add(i, device);
            }
        }
        if (!repeat) {
            deviceList.add(device);
        }
        notifyDataSetChanged();
    }

    public void addScanDeviceAll(List<UteScanDevice> list) {
        this.deviceList = list;
        Collections.sort(deviceList);
        notifyDataSetChanged();
    }
    public void clearScanDevice() {
        deviceList = new ArrayList<>();
        notifyDataSetChanged();
    }
    public UteScanDevice getScanDevice(int position) {
        return deviceList.get(position);
    }

    @Override
    public int getCount() {
        return deviceList.size();
    }

    @Override
    public Object getItem(int i) {
        return deviceList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null) {
            view = LayoutInflater.from(mContext).inflate(R.layout.item_scan_device_list_view, null);
            viewHolder = new ViewHolder();
            viewHolder.deviceName = view.findViewById(R.id.device_name);
            viewHolder.deviceAddress = view.findViewById(R.id.device_address);
            viewHolder.deviceRssi = view.findViewById(R.id.device_rssi);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }

//			Collections.sort(mLeDevices);
        UteScanDevice device = deviceList.get(i);
        String deviceName ="";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ActivityCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
        } else {
            deviceName = device.getDevice().getName();
        }
        final int rssi = device.getRssi();
        if (deviceName != null && deviceName.length() > 0) {
            viewHolder.deviceName.setText(deviceName);
        } else {
            viewHolder.deviceName.setText("unknown device");
        }
        viewHolder.deviceAddress.setText(device.getDevice().getAddress());
        viewHolder.deviceRssi.setText(rssi + "");
        return view;
    }
}

class ViewHolder {
    TextView deviceName;
    TextView deviceAddress;
    TextView deviceRssi;
}
