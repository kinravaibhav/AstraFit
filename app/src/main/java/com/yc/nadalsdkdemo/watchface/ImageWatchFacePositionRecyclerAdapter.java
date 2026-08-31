package com.yc.nadalsdkdemo.watchface;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.makeramen.roundedimageview.RoundedImageView;
import com.yc.nadalsdk.watchface.bean.WatchFaceCustomInfo;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ImageWatchFacePositionRecyclerAdapter extends RecyclerView.Adapter<ImageWatchFacePositionRecyclerAdapter.MyViewHolder> {
    private List<WatchFaceCustomInfo.PositionBean> mWatchFaceInfoDaoList = new ArrayList<>();
    private String mDefaultBgUrl = "";
    private int mCurrentWidgetPosition;
    private int mScreenCorner;
    private long mLastClickTime = 0;
    private int mClickCount = 0;
    private int screenType = 1;

    public ImageWatchFacePositionRecyclerAdapter() {
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.image_watch_face_position_item_rv, viewGroup, false);
        MyViewHolder myViewHolder = new MyViewHolder(v);
        return myViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, @SuppressLint("RecyclerView") int i) {

        WatchFaceCustomInfo.PositionBean info = mWatchFaceInfoDaoList.get(i);
        BitmapUtil.loadBitmap(MyApplication.getContext(), mDefaultBgUrl, myViewHolder.iv_watch_face_defaultBg);
        BitmapUtil.loadBitmap(MyApplication.getContext(), info.getDefaultWidget(), myViewHolder.iv_watch_face_defaultWidget);
        if (screenType == 0) {
            myViewHolder.iv_watch_face_defaultBg.setOval(true);
            myViewHolder.iv_watch_face_defaultWidget.setOval(true);
        } else {
            myViewHolder.iv_watch_face_defaultBg.setCornerRadius(mScreenCorner);
            myViewHolder.iv_watch_face_defaultWidget.setCornerRadius(mScreenCorner);
        }
        myViewHolder.iv_watch_face_defaultBg.setBorderWidth(6f);
        myViewHolder.iv_watch_face_defaultWidget.setBorderWidth(6f);
        if (info.getWidgetPosition() == mCurrentWidgetPosition) {
            myViewHolder.iv_watch_face_defaultBg.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.color_00a2));
            myViewHolder.iv_watch_face_defaultWidget.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.color_00a2));
        } else {
            myViewHolder.iv_watch_face_defaultBg.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.transparent));
            myViewHolder.iv_watch_face_defaultWidget.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.transparent));
        }

        myViewHolder.iv_watch_face_defaultBg.setOnClickListener(v -> {
            if (mOnClickItemListener != null && !isClickTooFast()) {
                if (mOnClickItemListener.onClickPositionItem(info)) {
                    mCurrentWidgetPosition = info.getWidgetPosition();
                    notifyDataSetChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        int count = 0;
        if (mWatchFaceInfoDaoList != null) {
            count = mWatchFaceInfoDaoList.size();
        }
//        UteLog.e("getItemCount count = " + count);
        return count;
    }

    public void notifyData(List<WatchFaceCustomInfo.PositionBean> inputList, String defaultBgUrl
            , int currentWidgetPosition, int screenCorner,int screenType) {
        if (mWatchFaceInfoDaoList != null) {
            mWatchFaceInfoDaoList = new ArrayList<>();
        }
        mWatchFaceInfoDaoList.addAll(inputList);
        this.mDefaultBgUrl = defaultBgUrl;
        this.mCurrentWidgetPosition = currentWidgetPosition;
        this.mScreenCorner = screenCorner;
        this.screenType = screenType;
        notifyDataSetChanged();
    }


    class MyViewHolder extends RecyclerView.ViewHolder {
        public View myView;

        public RoundedImageView iv_watch_face_defaultBg;
        public RoundedImageView iv_watch_face_defaultWidget;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            myView = itemView;
            iv_watch_face_defaultBg = itemView.findViewById(R.id.iv_watch_face_defaultBg);
            iv_watch_face_defaultWidget = itemView.findViewById(R.id.iv_watch_face_defaultWidget);
        }
    }

    private OnClickItemListener mOnClickItemListener;

    public interface OnClickItemListener {
        boolean onClickPositionItem(WatchFaceCustomInfo.PositionBean info);
    }

    public void setOnclickItemListener(OnClickItemListener listener) {
        mOnClickItemListener = listener;
    }

    private boolean isClickTooFast() {
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - mLastClickTime;
        if (elapsedTime < 2000L) { // 时间间隔为N秒钟
            mClickCount++;
        } else {
            mClickCount = 1;
        }
        if (mClickCount >= 3) { // 点击次数达到3次
            ToastUtil.showToast(StringUtil.getInstance().getStringResources(R.string.net_error_message_code_61));
            return true;
        }
        mLastClickTime = currentTime;
        return false;
    }
}
