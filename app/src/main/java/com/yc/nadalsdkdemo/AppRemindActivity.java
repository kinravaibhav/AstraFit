package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.AppQuickReplyInfo;
import com.yc.nadalsdk.bean.MessageInfo;
import com.yc.nadalsdk.bean.NotificationConfig;
import com.yc.nadalsdk.bean.ReplyDeviceContentInfo;
import com.yc.nadalsdk.bean.ReplyDeviceContentStatus;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.MessageType;
import com.yc.nadalsdk.constants.RemindType;
import com.yc.nadalsdk.listener.AppQuickReplySyncListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityAppRemindBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;


public class AppRemindActivity extends BaseActivity<ActivityAppRemindBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.sendMessage, R.id.getMessageConvention, R.id.setNotificationConfig, R.id.getSupportMessageType, R.id.deleteMessage, R.id.replyDeviceVoiceContent, R.id.setReplyDeviceContentStatus, R.id.setAppQuickReplyEnable, R.id.syncAppQuickReplyContent});
        initHandler();
    }

    @Override
    protected ActivityAppRemindBinding getViewBinding(LayoutInflater inflater) {
        return ActivityAppRemindBinding.inflate(inflater);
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
            case R.id.sendMessage:
                MessageInfo messageInfo = new MessageInfo();
                messageInfo.setId(2);
                messageInfo.setType(RemindType.TYPE_WHATSAPP);
                messageInfo.setTitle("青岛日报社/观海新闻3月14日讯");
                messageInfo.setPhoneNumber("185773902312");
                messageInfo.setAppName("GloryFit");
                messageInfo.setSourcePackage("com.tencent.mm");
                messageInfo.setContact("联系人的姓名");
                messageInfo.setContent("窗外的梧桐叶渐渐染上金黄，风过时，沙沙作响，像在低诉季节的秘密。阳光透过稀疏的枝桠，在地上投下斑驳的光影，忽明忽暗，仿佛时光的碎片。远处的山峦披着一层薄雾，朦胧中透出青黛的轮廓，像一幅未干的水墨画。田埂边的野菊开得正盛，星星点点的白与黄，在秋风中轻轻摇曳，不争不抢，却自有几分倔强。巷口的老槐树下，总有三两老人闲坐，竹椅吱呀，茶香袅袅。他们谈起旧年的收成，说起孙辈的趣事，笑声混着蝉鸣，散在微凉的空气里。这样的午后，连时间都变得缓慢，仿佛能听见岁月流淌的声音。秋日的黄昏尤其温柔。夕阳将云霞烧成橘红，又渐渐褪成淡紫，最后沉入远山的怀抱。归鸟的剪影掠过天际，留下一串清脆的啼鸣");
                messageInfo.setVibrate(true);
                messageInfo.setMessageId((int) (System.currentTimeMillis()/1000));
                response = mUteBleConnection.sendMessage(messageInfo);
                LogUtils.e("sendMessage  response =" + new Gson().toJson(response));
                break;
            case R.id.getMessageConvention:
                response = mUteBleConnection.getMessageConvention();
                LogUtils.e("getMessageConvention response  =" + new Gson().toJson(response));
                break;
            case R.id.setNotificationConfig:
                boolean notificationEnable = true;
                boolean incomingEnable = true;
                NotificationConfig notificationConfig = new NotificationConfig();
                notificationConfig.setNotificationEnable(notificationEnable);
                notificationConfig.setIncomingEnable(incomingEnable);
                response = mUteBleConnection.setNotificationConfig(notificationConfig);
                LogUtils.e("setNotificationConfig response =" + new Gson().toJson(response));
                break;
            case R.id.getSupportMessageType:
                response = mUteBleConnection.getSupportMessageType();
                LogUtils.e("getSupportMessageType response =" + new Gson().toJson(response));
                break;
            case R.id.deleteMessage:
                response = mUteBleConnection.deleteMessage(MessageType.MESSAGE_TYPE_QQ_MESSAGE);
                LogUtils.e("deleteMessage response =" + new Gson().toJson(response));
                break;
            case R.id.replyDeviceVoiceContent:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MESSAGE_REPLY)) {
                    showToastNoSupport();
                    return;
                }
                ReplyDeviceContentInfo replyDeviceContentInfo = new ReplyDeviceContentInfo();
                replyDeviceContentInfo.setContent("月光在青石板上流淌成银色溪流，夜风带着樟木香穿过半开的雕花窗。晾衣绳上的蓝布衫还在滴水，每一滴都映着灶台里将熄未熄的火星。蒲公英的绒毛突然集体逃亡，乘着孩子们吹肥皂泡的气息飘向晒谷场。茶垢沁入紫砂壶的皱纹，像极了祖母手背上那些蜿蜒的河流。蚂蚁队伍扛着饼干屑翻过台阶裂缝时，露台的风铃正把夕阳敲碎成铜钱大小的光斑。晾晒的棉被鼓起又塌陷，如同某个昏昏欲睡的下午，老收音机里断续的评弹唱词");
                response = mUteBleConnection.replyDeviceVoiceContent(replyDeviceContentInfo);
                LogUtils.e("replyDeviceVoiceContent response =" + new Gson().toJson(response));
                break;
            case R.id.setReplyDeviceContentStatus:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MESSAGE_REPLY)) {
                    showToastNoSupport();
                    return;
                }
                ReplyDeviceContentStatus replyDeviceContentStatus = new ReplyDeviceContentStatus();
                replyDeviceContentStatus.setStatus(ReplyDeviceContentStatus.SEND_MESSAGE_SUCCESS);
                response = mUteBleConnection.setReplyDeviceContentStatus(replyDeviceContentStatus);
                LogUtils.e("setReplyDeviceContentStatus response =" + new Gson().toJson(response));
                break;

            case R.id.setAppQuickReplyEnable: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MESSAGE_REPLY)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.setAppQuickReplyEnable(true);
                LogUtils.i("setAppQuickReplyEnable response =" + new Gson().toJson(response));
            }
            break;
            case R.id.syncAppQuickReplyContent: {
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_MESSAGE_REPLY)) {
                    showToastNoSupport();
                    return;
                }
                AppQuickReplySyncListener appQuickReplySyncListener = new AppQuickReplySyncListener() {
                    @Override
                    public void onAppQuickReplySyncState(int state) {
                        LogUtils.i("onAppQuickReplySyncState state =" + state);
                    }

                    @Override
                    public void onAppQuickReplySyncProgress(int progress) {
                        LogUtils.i("onAppQuickReplySyncProgress progress =" + progress);
                    }
                };

                List<AppQuickReplyInfo> list = new ArrayList<>();
                for (int i = 0; i < 15; i++) {
                    AppQuickReplyInfo info = new AppQuickReplyInfo();
                    String ser = "0" + i;
                    info.setContent(ser + "晨露在蛛网上凝成水晶冠冕，薄雾如纱幔轻覆山峦。银杏叶用金色小扇裁切阳光，飘落的弧度恰似时光的叹息。野薄荷的香气在溪畔流动，与浣衣妇人的俚歌缠绕成透明的河流。旧藤椅在廊下吱呀摇晃，将斑驳树影和蝉鸣织进麻布坐垫。橱柜里白瓷碗沿的蓝花突然鲜活，那是二十年前母亲画上去的海洋。穿堂风翻动日历的声响，让人想起放学路上总在翻跟头的红书包。暮色给窗玻璃镀上蜜糖色时，炊烟便开始书写歪斜的诗行——米粥在灶上咕嘟冒泡，如同大地对星空的温柔应答。");
                    list.add(info);
                }
                response = mUteBleConnection.syncAppQuickReplyContent(list, appQuickReplySyncListener);
                LogUtils.i("syncAppQuickReplyContent response =" + new Gson().toJson(response));
            }
            break;
            default:
                break;
        }
    }
}