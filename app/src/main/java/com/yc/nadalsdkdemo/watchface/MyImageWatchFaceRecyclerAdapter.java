package com.yc.nadalsdkdemo.watchface;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.makeramen.roundedimageview.RoundedImageView;
import com.yc.nadalsdk.watchface.bean.WatchFaceParams;
import com.yc.nadalsdkdemo.MyApplication;
import com.yc.nadalsdkdemo.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MyImageWatchFaceRecyclerAdapter extends RecyclerView.Adapter<MyImageWatchFaceRecyclerAdapter.MyViewHolder> {
    private List<LocalImageWatchFaceInfo> mWatchFaceInfoDaoList = new ArrayList<>();
    private boolean isEdit = false;
    private WatchFaceParams mWatchFaceParamsDao;

    public MyImageWatchFaceRecyclerAdapter() {
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.my_image_watch_face_item_rv, viewGroup, false);
        MyViewHolder myViewHolder = new MyViewHolder(v);
        return myViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, @SuppressLint("RecyclerView") int i) {

        LocalImageWatchFaceInfo info = mWatchFaceInfoDaoList.get(i);
        myViewHolder.iv_watch_face_pre.setImageBitmap(info.getBitmap());

        if (mWatchFaceParamsDao.getScreenType() == 0) {
            myViewHolder.iv_watch_face_pre.setOval(true);
        } else {
            myViewHolder.iv_watch_face_pre.setOval(false);
            myViewHolder.iv_watch_face_pre.setCornerRadius(mWatchFaceParamsDao.getScreenCorner());
        }
        myViewHolder.iv_watch_face_pre.setBorderWidth(8f);
        if (getEdit()) {
            myViewHolder.iv_watch_face_delete.setVisibility(View.VISIBLE);
            myViewHolder.iv_watch_face_pre.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.transparent));
            myViewHolder.iv_watch_face_delete.setOnClickListener(v -> {
                if (mOnClickItemListener != null && mOnClickItemListener.isBleConnected()) {
                    if (mOnClickItemListener != null) {
                        mOnClickItemListener.OnClickDelete(info);
                        mWatchFaceInfoDaoList.remove(i);
                        notifyDataSetChanged();
                    }
                }
            });
        } else {
            myViewHolder.iv_watch_face_delete.setVisibility(View.INVISIBLE);
            if (info.getCurrentBg()) {
                myViewHolder.iv_watch_face_pre.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.color_00a2));
            } else {
                myViewHolder.iv_watch_face_pre.setBorderColor(MyApplication.getContext().getResources().getColor(R.color.transparent));
            }
            myViewHolder.itemView.setOnClickListener(view -> {
                if (mOnClickItemListener != null && mOnClickItemListener.isBleConnected()) {
                    for (int j = 0; j < mWatchFaceInfoDaoList.size(); j++) {
                        LocalImageWatchFaceInfo info2 = mWatchFaceInfoDaoList.get(j);
                        if (j == i) {
                            info2.setCurrentBg(true);
                            if (mOnClickItemListener != null) {
                                mOnClickItemListener.onClickItem(info2);
                            }
                        } else {
                            info2.setCurrentBg(false);
                        }
                    }
                    notifyDataSetChanged();
                }

            });
        }


    }

    @Override
    public int getItemCount() {
        int count = 0;
        if (mWatchFaceInfoDaoList != null) {
            count = mWatchFaceInfoDaoList.size();
        }

        return count;
    }

    public void notifyData(List<LocalImageWatchFaceInfo> inputList,  WatchFaceParams watchFaceParamsDao) {
        if (mWatchFaceInfoDaoList != null) {
            mWatchFaceInfoDaoList = new ArrayList<>();
        }
        this.mWatchFaceParamsDao = watchFaceParamsDao;
        mWatchFaceInfoDaoList.addAll(inputList);
        Collections.reverse(mWatchFaceInfoDaoList);
        notifyDataSetChanged();
    }

    public boolean getEdit() {
        return isEdit;
    }

    public void setEdit(boolean edit) {
        isEdit = edit;
        notifyDataSetChanged();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        public View myView;

        public RoundedImageView iv_watch_face_pre;
        public ImageView iv_watch_face_delete;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            myView = itemView;
            iv_watch_face_pre = itemView.findViewById(R.id.iv_watch_face_pre);
            iv_watch_face_delete = itemView.findViewById(R.id.iv_watch_face_delete);
        }
    }

    private OnClickItemListener mOnClickItemListener;

    public interface OnClickItemListener {
        void onClickItem(LocalImageWatchFaceInfo info);

        void OnClickDelete(LocalImageWatchFaceInfo info);

        boolean isBleConnected();
    }

    public void setOnclickItemListener(OnClickItemListener listener) {
        mOnClickItemListener = listener;
    }

}
