package com.yc.nadalsdkdemo.watchface;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;


import com.makeramen.roundedimageview.RoundedImageView;
import com.yc.nadalsdk.watchface.bean.WatchFaceOnlineOneInfo;
import com.yc.nadalsdk.watchface.open.WatchFaceUtil;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.List;

public class WatchFaceOnlineAdapter extends BaseAdapter {
    private Context mContext;
    private List<WatchFaceOnlineOneInfo> watchList = new ArrayList<>();

    public WatchFaceOnlineAdapter(Context context) {
        mContext = context;
    }

    @Override
    public int getCount() {
        return watchList.size();
    }

    @Override
    public Object getItem(int position) {
        return watchList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setWatchList(List<WatchFaceOnlineOneInfo> watchList) {
        this.watchList = watchList;
        notifyDataSetChanged();
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder = null;

        WatchFaceOnlineOneInfo mWatchFaceOnlineOneInfo = watchList.get(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.item_watch_face_online, null);
            viewHolder = new ViewHolder();
            viewHolder.ivBiaoPan = convertView.findViewById(R.id.ivBiaoPan);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        if (NetworkUtils.getInstance().isNetworkAvailable()) {
            BitmapUtil.loadBitmap(MyApplication.getContext(), mWatchFaceOnlineOneInfo.getPreview(), viewHolder.ivBiaoPan);
        }
        if (mWatchFaceOnlineOneInfo.getShape() == WatchFaceUtil.WATCH_FACE_SHAPE_TYPE_CIRCLE) {
            viewHolder.ivBiaoPan.setOval(true);
        } else {
            viewHolder.ivBiaoPan.setOval(false);
        }

        return convertView;
    }


    class ViewHolder {
        RoundedImageView ivBiaoPan;
    }

}