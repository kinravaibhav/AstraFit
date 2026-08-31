package com.yc.nadalsdkdemo;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;

import com.android.mltcode.paycertification.call.VerificationListener;
import com.android.mltcode.paycertificationapi.IWrite;
import com.android.mltcode.paycertificationapi.PayCertificationApi;
import com.google.gson.Gson;
import com.yc.nadalsdk.bean.AIAgentMemoInfo;
import com.yc.nadalsdk.bean.AIAgentType;
import com.yc.nadalsdk.bean.AIWatchVoiceContent;
import com.yc.nadalsdk.bean.AuthorizationCode;
import com.yc.nadalsdk.bean.ChatGptAnswerContent;
import com.yc.nadalsdk.bean.ChatGptMemoInfo;
import com.yc.nadalsdk.bean.ChatGptStatus;
import com.yc.nadalsdk.bean.ChatGptVoiceContent;
import com.yc.nadalsdk.bean.LargeModeType;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.ble.open.DeviceModeJX;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.constants.ChatGptLanguageEnvironment;
import com.yc.nadalsdk.listener.AIAgentMemoSyncListener;
import com.yc.nadalsdk.listener.ChatGptMemoSyncListener;
import com.yc.nadalsdk.listener.OlvDeviceAuthListener;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdk.utils.open.GBUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityChatGptBinding;
import com.yc.nadalsdkdemo.utils.ToastUtil;

import java.util.ArrayList;
import java.util.List;


public class ChatGptActivity extends BaseActivity<ActivityChatGptBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();

        addClickListener(new int[]{R.id.queryAIProvider, R.id.setChatGptLanguageEnvironment,
                R.id.queryChatGptEnable, R.id.setChatGptEnable, R.id.queryAIWatchEnable, R.id.setAIWatchEnable,
                R.id.enterChatGpt, R.id.startRecording, R.id.endRecording,
                R.id.exitChatGpt, R.id.theContentOver, R.id.remindOpenAPP,
                R.id.setChatGptVoiceContent, R.id.setChatGptAnswerContent,
                R.id.syncChatGptMemoToDevice, R.id.setAIWatchVoiceContent,
                R.id.queryOlvDeviceAuthState, R.id.initOlvDeviceAuth,
                R.id.setAuthorizationCode,R.id.queryOlvDeviceAuthInfo,
                R.id.setAIAgentType, R.id.syncAIAgentMemoToDevice,
                R.id.setLargeModeType, R.id.queryWechatPayAuthState,
                R.id.initWechatPayAuth, R.id.queryChatGptLengthOfReply, R.id.queryMemoLength,
        });
        initHandler();
        mUteBleConnection.setOlvDeviceAuthListener(mOlvDeviceAuthListener);
    }

    @Override
    protected ActivityChatGptBinding getViewBinding(LayoutInflater inflater) {
        return ActivityChatGptBinding.inflate(inflater);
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
            case R.id.queryAIProvider:
                response = mUteBleConnection.queryAIProvider();
                LogUtils.e("queryAIProvider response = " + new Gson().toJson(response));
                break;
            case R.id.setChatGptLanguageEnvironment:
                response = mUteBleConnection.setChatGptLanguageEnvironment(ChatGptLanguageEnvironment.CHINA);
                LogUtils.e("setChatGptLanguageEnvironment response = " + new Gson().toJson(response));
                break;
            case R.id.queryChatGptEnable:
                response = mUteBleConnection.queryChatGptEnable();
                LogUtils.e("queryChatGptEnable response = " + new Gson().toJson(response));
                break;
            case R.id.setChatGptEnable:
                response = mUteBleConnection.setChatGptEnable(true);
                LogUtils.e("setChatGptEnable response = " + new Gson().toJson(response));
                break;
            case R.id.queryAIWatchEnable:
                response = mUteBleConnection.queryAIWatchEnable();
                LogUtils.e("queryAIWatchEnable response = " + new Gson().toJson(response));
                break;
            case R.id.setAIWatchEnable:
                response = mUteBleConnection.setAIWatchEnable(true);
                LogUtils.e("setAIWatchEnable response = " + new Gson().toJson(response));
                break;
            case R.id.enterChatGpt:
                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.ENTER_CHAT_GPT));
                LogUtils.e("enterChatGpt response = " + new Gson().toJson(response));
                break;
            case R.id.startRecording:
                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.START_RECORDING));
                LogUtils.e("startRecording response = " + new Gson().toJson(response));
                break;
            case R.id.endRecording:
                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.END_RECORDING));
                LogUtils.e("endRecording response = " + new Gson().toJson(response));
                break;
            case R.id.exitChatGpt:
                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.EXIT_CHAT_GPT));
                LogUtils.e("exitChatGpt response = " + new Gson().toJson(response));
                break;
            case R.id.theContentOver:
//                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.THE_CONTENT_OVER));
//                LogUtils.e("theContentOver response = " + new Gson().toJson(response));
                break;
            case R.id.remindOpenAPP:
                response = mUteBleConnection.setChatGptStatus(new ChatGptStatus(ChatGptStatus.REMIND_OPEN_APP));
                LogUtils.e("remindOpenAPP response = " + new Gson().toJson(response));
                break;
            case R.id.setChatGptVoiceContent:
                String voiceContent = "1、LR代理录制：可以解决浏览器兼容性问题导致的脚本录制问题，包括录制时浏览器打不开、录制脚本为空2、使用LR代理录制的原理：启动LR代理服务器监听设置好的端口号是否有请求发送给服务器，有请求时，代理服务器接收请求，并转发给对应的系统服务器，LR从而获取到请求的信息与数据，生成脚本";
                voiceContent = binding.etInput.getText().toString();
                response = mUteBleConnection.setChatGptVoiceContent(new ChatGptVoiceContent(voiceContent));
                LogUtils.e("setChatGptVoiceContent response = " + new Gson().toJson(response));
                break;
            case R.id.setChatGptAnswerContent:
                String answerContent = "阿门-汤普森砍下18分11篮板10助攻的三双数据率领火箭取胜，惠特摩尔砍下21分，火箭最终以41胜41负的战绩排在西部第十一结束本赛季。快船早早锁定西部第四，主力今日全部休战，他们将在首轮对阵独行侠。雷霆135-86大胜独行侠：独行侠早早锁定西部第五，本场多位主力缺阵，雷霆全员出战大胜49分成功锁定西部第一。雷霆时隔11年，再次以西部第一结束常规赛";
                answerContent = binding.etInput.getText().toString();
                response = mUteBleConnection.setChatGptAnswerContent(new ChatGptAnswerContent(answerContent));
                LogUtils.e("setChatGptAnswerContent response = " + new Gson().toJson(response));
                break;
            case R.id.syncChatGptMemoToDevice:
                List<ChatGptMemoInfo> chatGptMemoInfos = new ArrayList<>();
                for (int i = 0; i < 10; i++) {
                    ChatGptMemoInfo info = new ChatGptMemoInfo();
                    int timestamp = (int) (System.currentTimeMillis() / 1000);
                    String questionContent = "今日体育头条111";
                    String answerContent1 = "阿门-汤普森砍下18分11篮板10助攻的三双数据率领火箭取胜，惠特摩尔砍下21分，火箭最终以41胜41负的战绩排在西部第十一结束本赛季。快船早早锁定西部第四，主力今日全部休战，他们将在首轮对阵独行侠。雷霆135-86大胜独行侠：独行侠早早锁定西部第五，本场多位主力缺阵，雷霆全员出战大胜49分成功锁定西部第一。雷霆时隔11年，再次以西部第一结束常规赛";
                    answerContent1 = binding.etInput.getText().toString();
                    info.setQuestionContent(questionContent);
                    info.setAnswerContent(answerContent1);
                    info.setTimestamp(timestamp);
                    chatGptMemoInfos.add(info);
                }
                response = mUteBleConnection.syncChatGptMemoToDevice(chatGptMemoInfos, mChatGptMemoSyncListener);
                LogUtils.e("syncChatGptMemoToDevice  response = " + new Gson().toJson(response));
                break;
            case R.id.setAIWatchVoiceContent:
                String answerContent1 = "阿门-汤普森砍下18分11篮板10助攻的三双数据率领火箭取胜，惠特摩尔砍下21分，火箭最终以41胜41负的战绩排在西部第十一结束本赛季。快船早早锁定西部第四，主力今日全部休战，他们将在首轮对阵独行侠。雷霆135-86大胜独行侠：独行侠早早锁定西部第五，本场多位主力缺阵，雷霆全员出战大胜49分成功锁定西部第一。雷霆时隔11年，再次以西部第一结束常规赛";
                response = mUteBleConnection.setAIWatchVoiceContent(new AIWatchVoiceContent(answerContent1));
                LogUtils.e("setAIWatchVoiceContent response = " + new Gson().toJson(response));
                break;
            case R.id.queryOlvDeviceAuthState:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_OFF_LINE_VOICE)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryOlvDeviceAuthState();
                LogUtils.e("queryOlvDeviceAuthState response = " + new Gson().toJson(response));
                break;
            case R.id.initOlvDeviceAuth:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_OFF_LINE_VOICE)) {
                    showToastNoSupport();
                    return;
                }
                initPayCertificationApi(getApplicationContext());
                break;
            case R.id.queryOlvDeviceAuthInfo:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_YOUJIE_AUTHORIZATION)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryOlvDeviceAuthInfo();
                LogUtils.e("queryOlvDeviceAuthInfo response = " + new Gson().toJson(response));
                break;
                case R.id.setAuthorizationCode:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_YOUJIE_AUTHORIZATION)) {
                    showToastNoSupport();
                    return;
                }
                AuthorizationCode authorizationCode = new AuthorizationCode();
                authorizationCode.setAuthorizationCode("d5cc15bd4d299da3e04cb8eb48e88595");
                response = mUteBleConnection.setAuthorizationCode(authorizationCode);
                LogUtils.e("setAuthorizationCode response = " + new Gson().toJson(response));
                break;
            case R.id.queryWechatPayAuthState:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_WECHAT_PAY)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryWechatPayAuthState();
                LogUtils.e("queryWechatPayAuthState response = " + new Gson().toJson(response));
                break;
            case R.id.initWechatPayAuth:
                if (!DeviceModeJX.isHasFunction_3(DeviceModeJX.IS_SUPPORT_WECHAT_PAY)) {
                    showToastNoSupport();
                    return;
                }
                initPayCertificationApi(getApplicationContext());
                break;
            case R.id.setLargeModeType:
                List<Integer> largeList = new ArrayList<>();
                largeList.add(LargeModeType.large_mode_doubao);
                largeList.add(LargeModeType.large_mode_deepseek);
                largeList.add(LargeModeType.large_mode_zhipu);
                largeList.add(LargeModeType.large_mode_yiyan);
                largeList.add(LargeModeType.large_mode_qianwen);
                largeList.add(LargeModeType.large_mode_xinghuo);
                largeList.add(LargeModeType.large_mode_kimi);
                response = mUteBleConnection.setLargeModeType(largeList);
                LogUtils.e("setLargeModeType response = " + new Gson().toJson(response));
                break;
            case R.id.setAIAgentType:
                List<Integer> typeList = new ArrayList<>();
                typeList.add(AIAgentType.AI_AGENT_TYPE_01);
                typeList.add(AIAgentType.AI_AGENT_TYPE_02);
                typeList.add(AIAgentType.AI_AGENT_TYPE_03);
                typeList.add(AIAgentType.AI_AGENT_TYPE_04);
                typeList.add(AIAgentType.AI_AGENT_TYPE_05);
                typeList.add(AIAgentType.AI_AGENT_TYPE_06);
                typeList.add(AIAgentType.AI_AGENT_TYPE_07);
                typeList.add(AIAgentType.AI_AGENT_TYPE_08);
                typeList.add(AIAgentType.AI_AGENT_TYPE_09);
                typeList.add(AIAgentType.AI_AGENT_TYPE_10);
                typeList.add(AIAgentType.AI_AGENT_TYPE_11);
                typeList.add(AIAgentType.AI_AGENT_TYPE_30);
                response = mUteBleConnection.setAIAgentType(typeList);
                LogUtils.e("setAIAgentType response = " + new Gson().toJson(response));
                break;
            case R.id.syncAIAgentMemoToDevice:
                List<AIAgentMemoInfo> aiAgentMemoInfoList = new ArrayList<>();
                for (int i = 0; i < 10; i++) {
                    AIAgentMemoInfo info = new AIAgentMemoInfo();
                    int timestamp = (int) (System.currentTimeMillis() / 1000);
                    String questionContent = "今日体育头条222";
                    String answerContent2 = "阿门-汤普森砍下18分11篮板10助攻的三双数据率领火箭取胜，惠特摩尔砍下21分，火箭最终以41胜41负的战绩排在西部第十一结束本赛季。快船早早锁定西部第四，主力今日全部休战，他们将在首轮对阵独行侠。雷霆135-86大胜独行侠：独行侠早早锁定西部第五，本场多位主力缺阵，雷霆全员出战大胜49分成功锁定西部第一。雷霆时隔11年，再次以西部第一结束常规赛";
                    answerContent2 = binding.etInput.getText().toString();

                    info.setQuestionContent(questionContent);
                    info.setAnswerContent(answerContent2);
                    info.setTimestamp(timestamp);
                    aiAgentMemoInfoList.add(info);
                }
                response = mUteBleConnection.syncAIAgentMemoToDevice(aiAgentMemoInfoList, new AIAgentMemoSyncListener() {
                    @Override
                    public void onAIAgentMemoSyncState(int state) {
                        LogUtils.e("onAIAgentMemoSyncState  state = " + state);
                    }

                    @Override
                    public void onAIAgentMemoSyncProgress(int progress) {
                        LogUtils.e("onAIAgentMemoSyncProgress  progress = " + progress);

                    }
                });
                LogUtils.e("syncAIAgentMemoToDevice response = " + new Gson().toJson(response));
                break;
            case R.id.queryChatGptLengthOfReply:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_EXPANSION_AI_NUMBER)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryChatGptLengthOfReply();
                LogUtils.e("queryChatGptLengthOfReply response = " + new Gson().toJson(response));
                break;
            case R.id.queryMemoLength:
                if (!DeviceModeJX.isHasFunction_4(DeviceModeJX.IS_SUPPORT_EXPANSION_AI_NUMBER)) {
                    showToastNoSupport();
                    return;
                }
                response = mUteBleConnection.queryMemoLength();
                LogUtils.e("queryMemoLength response = " + new Gson().toJson(response));
                break;
            default:
                break;
        }
    }

    private final ChatGptMemoSyncListener mChatGptMemoSyncListener = new ChatGptMemoSyncListener() {
        @Override
        public void onChatGptMemoSyncState(int state) {
            LogUtils.e("onChatGptMemoSyncState  state = " + state);
        }

        @Override
        public void onChatGptMemoSyncProgress(int progress) {
            LogUtils.e("onChatGptMemoSyncProgress  progress = " + progress);
        }
    };


    //=========================离线语音==========================
    public void initPayCertificationApi(Context context) {
        LogUtils.i("开始初始化 PayCertificationApi.init(context, KUMI U5 Pro, new IWrite()");
        PayCertificationApi.init(context, "KUMI U5 Pro", new IWrite() {
            @Override
            public boolean onWrite(byte[] bytes) {
                LogUtils.i("onWrite. bytes = " + GBUtils.getInstance().bytes2HexString(bytes));
                Response<?> response = mUteBleConnection.sendDataToOLVDevice(bytes);
                LogUtils.e("sendDataToOLVDevice response = " + new Gson().toJson(response));
                return response.isSuccess();
            }
        });
    }

    private void distributionData(byte[] data) {
        LogUtils.i("distributionData data = " + GBUtils.getInstance().bytes2HexString(data));
        PayCertificationApi.distributionData(data, new VerificationListener() {
            @Override
            public void onSuccess() {
                LogUtils.i("distributionData onSuccess");
            }

            @Override
            public void onError(int error) {
                LogUtils.i("distributionData onError = " + error);
            }

            @Override
            public void onUnknown(int error) {
                LogUtils.i("distributionData onUnknown = " + error);
            }
        });
    }

    private final OlvDeviceAuthListener mOlvDeviceAuthListener = new OlvDeviceAuthListener() {
        @Override
        public void onDeviceReplyData(byte[] data) {
            distributionData(data);
        }
    };
}