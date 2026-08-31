package com.yc.nadalsdkdemo.watchface;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.SPUtil;
import com.yc.nadalsdk.watchface.bean.ImageWatchFace;
import com.yc.nadalsdk.watchface.bean.ImageWatchFaceConfig;
import com.yc.nadalsdk.watchface.bean.WatchFaceCustomInfo;
import com.yc.nadalsdk.watchface.open.WatchFaceUtil;
import com.yc.nadalsdkdemo.R;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by ${jc.huang} on 2020/3/5.
 */
public class WatchFaceCustomPreGirdAdapter extends BaseAdapter {
    private Context mContext;
    List<WatchFaceCustomInfo> mWatchFaceCustomInfoList = new ArrayList<>();

    public WatchFaceCustomPreGirdAdapter(Context context, List<WatchFaceCustomInfo> list) {
        mContext = context;
        this.mWatchFaceCustomInfoList = list;
    }

    public void setData(List<WatchFaceCustomInfo> list) {

        this.mWatchFaceCustomInfoList = list;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return mWatchFaceCustomInfoList.size();
    }

    @Override
    public Object getItem(int position) {
        return mWatchFaceCustomInfoList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder = null;
        if (convertView == null) {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.item_watch_face_custom, null);
            viewHolder = new ViewHolder();
            viewHolder.ivBiaoPan = convertView.findViewById(R.id.ivBiaoPan);
            viewHolder.rivImageWatchFaceWidget = convertView.findViewById(R.id.rivImageWatchFaceWidget);
            convertView.setTag(viewHolder);

        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
//        viewHolder.ivBiaoPan.setImageBitmap(dalZipPreInfoList.get(position).getBitmap());
        WatchFaceCustomInfo watchFaceCustomInfo = mWatchFaceCustomInfoList.get(position);
        String defaultBg = watchFaceCustomInfo.getDefaultBg();
        BitmapUtil.loadBitmap(mContext, defaultBg, viewHolder.ivBiaoPan);
        updatePreWidgetPosition(viewHolder,watchFaceCustomInfo);
        if (mWatchFaceCustomInfoList.get(position).getType()== WatchFaceUtil.WATCH_FACE_SHAPE_TYPE_CIRCLE) {
            viewHolder.ivBiaoPan.setOval(true);
        } else {
            viewHolder.ivBiaoPan.setOval(false);
        }

        return convertView;
    }


    class ViewHolder {
        RoundedImageView ivBiaoPan;
        RoundedImageView rivImageWatchFaceWidget;

    }

    private void updatePreWidgetPosition(ViewHolder viewHolder,  WatchFaceCustomInfo listBean) {
        int mPositionIndex = ImageWatchFaceConfig.POSITION_TOP_CENTER;
        ImageWatchFace imageWatchFace = SPUtil.getInstance().getGetImageWatchFaceSp();
        if (imageWatchFace.getPositionIndex() != 0) {
            mPositionIndex = imageWatchFace.getPositionIndex();
        }

        List<WatchFaceCustomInfo.PositionBean>  positionBeans = listBean.getPosition();
        if (positionBeans != null && positionBeans.size() > 0) {
            for (int i = 0; i < positionBeans.size(); i++) {
                int widgetPosition = positionBeans.get(i).getWidgetPosition();
                if (mPositionIndex == widgetPosition) {
                    BitmapUtil.loadBitmap(mContext, positionBeans.get(i).getDefaultWidget(), viewHolder.rivImageWatchFaceWidget);
                    break;
                }
            }
        }
        LogUtils.e("updatePreWidgetPosition positionBeans = " + new Gson().toJson(positionBeans));
    }
}
