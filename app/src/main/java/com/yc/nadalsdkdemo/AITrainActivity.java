package com.yc.nadalsdkdemo;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.yc.nadalsdk.bean.Response;
import com.yc.nadalsdk.bean.aiplan.AITrainConstant;
import com.yc.nadalsdk.bean.aiplan.AITrainDeleteBean;
import com.yc.nadalsdk.bean.aiplan.AITrainPlanBean;
import com.yc.nadalsdk.bean.aiplan.AITrainPlanReminderTime;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.ble.open.UteBleConnection;
import com.yc.nadalsdk.listener.FileService;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityAiTrainBinding;
import com.yc.nadalsdkdemo.utils.StringUtil;
import com.yc.nadalsdkdemo.utils.ToastUtil;

public class AITrainActivity extends BaseActivity<ActivityAiTrainBinding> {

    private UteBleClient mUteBleClient;
    private UteBleConnection mUteBleConnection;
    private int mPercent = 0;
    private int mLastPercent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUteBleClient = MyApplication.getBleClient();
        mUteBleConnection = mUteBleClient.getUteBleConnection();
        addClickListener(new int[]{R.id.syncAITrainPlanContent, R.id.deleteAITrainPlan, R.id.setAITrainPlanReminderTime, R.id.queryAITrainPlanParamInfo, R.id.queryAICourseTemplateParamInfo, R.id.queryAITrainPlanContent, R.id.queryAITrainPlanReminderTime, R.id.queryAITrainPlanVersion});
        initHandler();
    }

    @Override
    protected ActivityAiTrainBinding getViewBinding(LayoutInflater inflater) {
        return ActivityAiTrainBinding.inflate(inflater);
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

            case R.id.syncAITrainPlanContent:
                FileService.Callback mCallback = new FileService.Callback() {
                    @Override
                    public void onProgress(int progress, int total) {
                        mPercent = 100 * progress / total;
                        if (mLastPercent != mPercent) {
                            Message message = new Message();
                            message.what = SYNCING_MSG;
                            message.arg1 = mPercent;
                            mHandler.sendMessage(message);
                            mLastPercent = mPercent;
                        }
                    }

                    @Override
                    public void onCompleted() {
                        LogUtils.e("onCompleted");
                        Message message = new Message();
                        message.what = SYNC_FINISH_MSG;
                        mHandler.sendMessage(message);
                    }

                    @Override
                    public void onFail(int code, Throwable throwable) {
                        String error = "onFail code =" + code + ",throwable =" + throwable.getMessage();
                        LogUtils.e(error);
                        Message message = new Message();
                        message.what = SYNC_FAIL_MSG;
                        message.obj = error;
                        mHandler.sendMessage(message);
                    }
                };
                new Thread(() -> {
                    int type = AITrainConstant.TRAINING_PLAN;
                    int index = 0x0;
                    AITrainPlanBean aiTrainPlanBean = getAITrainPlanBean();
                    try {
                        Response<?> response1 = mUteBleConnection.syncAITrainPlanContent(type, index, aiTrainPlanBean, mCallback);
                        LogUtils.e("syncAITrainPlanContent response =" + new Gson().toJson(response1));
                    } catch (Exception e) {
                        LogUtils.e("出现异常 response =" + new Gson().toJson(e));
                    }
                }).start();
                break;
            case R.id.deleteAITrainPlan:
                AITrainDeleteBean aiTrainDeleteBean = new AITrainDeleteBean();
                aiTrainDeleteBean.setType(AITrainConstant.TRAINING_PLAN);
                aiTrainDeleteBean.setIndex(0);
                response = mUteBleConnection.deleteAITrainPlan(aiTrainDeleteBean);
                LogUtils.e("deleteAITrainPlan response =" + new Gson().toJson(response));
                break;
            case R.id.setAITrainPlanReminderTime:
                AITrainPlanReminderTime aiTrainPlanReminderTime = new AITrainPlanReminderTime();
                aiTrainPlanReminderTime.setEnable(true);
                aiTrainPlanReminderTime.setReminderHour(19);
                aiTrainPlanReminderTime.setReminderMinute(36);
                response = mUteBleConnection.setAITrainPlanReminderTime(aiTrainPlanReminderTime);
                LogUtils.e("setAITrainPlanReminderTime response =" + new Gson().toJson(response));
                break;
            case R.id.queryAITrainPlanParamInfo:
                response = mUteBleConnection.queryAITrainPlanParamInfo();
                LogUtils.e("queryAITrainPlanParamInfo response =" + new Gson().toJson(response));
                break;
            case R.id.queryAICourseTemplateParamInfo:
                response = mUteBleConnection.queryAICourseTemplateParamInfo();
                LogUtils.e("queryAICourseTemplateParamInfo response =" + new Gson().toJson(response));
                break;
            case R.id.queryAITrainPlanContent:
                Message message0 = new Message();
                message0.what = TEST_QUERY_START_MSG;
                mHandler.sendMessage(message0);

                int type = AITrainConstant.TRAINING_PLAN;
                int index = 0;
                response = mUteBleConnection.queryAITrainPlanContent(type, index);
                LogUtils.e("queryAITrainPlanContent response =" + new Gson().toJson(response));
                AITrainPlanBean aiTrainPlanBean = (AITrainPlanBean) response.getData();
                int fileSize = aiTrainPlanBean.getFileSize();
                Message message = new Message();
                message.what = TEST_QUERY_RESULT_MSG;
                message.arg1 = fileSize;
                mHandler.sendMessage(message);
                break;
            case R.id.queryAITrainPlanReminderTime:
                response = mUteBleConnection.queryAITrainPlanReminderTime();
                LogUtils.e("queryAITrainPlanReminderTime response =" + new Gson().toJson(response));
                break;
            case R.id.queryAITrainPlanVersion:
                response = mUteBleConnection.queryAITrainPlanVersion();
                LogUtils.e("queryAITrainPlanVersion response =" + new Gson().toJson(response));
                break;
            default:
                break;

        }
    }

    private final int START_SYNC_MSG = 1;
    private final int SYNCING_MSG = 2;
    private final int SYNC_FINISH_MSG = 3;
    private final int SYNC_FAIL_MSG = 4;
    private final int TEST_QUERY_START_MSG = 5;
    private final int TEST_QUERY_RESULT_MSG = 6;
    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case START_SYNC_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing));

                    break;
                case SYNCING_MSG:
                    int percent = msg.arg1;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.syncing) + " " + percent + "%");
                    break;
                case SYNC_FINISH_MSG:
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_finish));
                    break;
                case SYNC_FAIL_MSG:
                    String error = (String) msg.obj;
                    binding.tvSyncPress.setText(StringUtil.getInstance().getStringResources(R.string.sync_fail) + "," + error);
                    break;
                case TEST_QUERY_START_MSG:
                    binding.tvSyncPress.setText("开始查询");
                    break;
                case TEST_QUERY_RESULT_MSG:
                    int fileSize = msg.arg1;
                    binding.tvSyncPress.setText("文件大小：" + fileSize);
                    break;
                default:
                    break;
            }
        }
    };

    private AITrainPlanBean getAITrainPlanBean() {
        //模拟数据
        String jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"actionCount\":1,\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"actionCount\":2,\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"cycleGroupCount\":2,\"difficultyLevel\":0,\"sportType\":1}],\"endTimestamp\":\"20250521\",\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":\"20250514\",\"subtitle\":\"测试标题说明\",\"updateTimestamp\":\"20250514172449\"}";
        jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"calendarTimestamp\":1747238401,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1}],\"calendarTimestamp\":1747238402,\"difficultyLevel\":0,\"sportType\":31},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"calendarTimestamp\":1747411201,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1}],\"calendarTimestamp\":1747584001,\"difficultyLevel\":0,\"sportType\":31},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"calendarTimestamp\":1747670401,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1}],\"calendarTimestamp\":1747670402,\"difficultyLevel\":0,\"sportType\":31}],\"endTimestamp\":1747756800,\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":1747152000,\"subtitle\":\"测试标题说明\",\"updateTimestamp\":1747366026}\n";
        //        jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"calendarTimestamp\":1747238401,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":1}],\"calendarTimestamp\":1747670402,\"difficultyLevel\":0,\"sportType\":31}],\"endTimestamp\":1747756800,\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":1747152000,\"subtitle\":\"测试标题说明\",\"updateTimestamp\":1747366026}\n";

        jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747238401,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1002,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747411201,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":0,\"achieveGoalsValue\":0,\"actionType\":0,\"strengthenGoals\":0,\"strengthenGoalsMax\":0,\"strengthenGoalsMin\":0}],\"cycleCount\":2}],\"calendarTimestamp\":1747670401,\"difficultyLevel\":0,\"sportType\":1}],\"endTimestamp\":1747756800,\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":1747152000,\"subtitle\":\"测试标题说明\",\"updateTimestamp\":1747366026}\n";
        jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747238401,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1002,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747411201,\"difficultyLevel\":0,\"sportType\":1},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":0,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":0,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747670401,\"difficultyLevel\":0,\"sportType\":1}],\"endTimestamp\":1747756800,\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":1747152000,\"subtitle\":\"测试标题说明\",\"updateTimestamp\":1747366026}\n";
        jsonData = "{\"aiTrainClassBeanList\":[{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":8,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":9,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":10,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747238401,\"difficultyLevel\":0,\"mainTitle\":\"测试计划1\",\"sportType\":1,\"subtitle\":\"测试标题说明1\"},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":8,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1001,\"actionType\":9,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1002,\"actionType\":10,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747411201,\"difficultyLevel\":0,\"mainTitle\":\"测试计划2\",\"sportType\":1,\"subtitle\":\"测试标题说明2\"},{\"aiTrainActionGroupBeanList\":[{\"aiTrainActionBeanList\":[{\"achieveGoals\":1,\"achieveGoalsValue\":150,\"actionType\":8,\"strengthenGoals\":5,\"strengthenGoalsMax\":185,\"strengthenGoalsMin\":175}],\"cycleCount\":1},{\"aiTrainActionBeanList\":[{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":9,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2},{\"achieveGoals\":2,\"achieveGoalsValue\":1000,\"actionType\":10,\"strengthenGoals\":3,\"strengthenGoalsMax\":2,\"strengthenGoalsMin\":2}],\"cycleCount\":2}],\"calendarTimestamp\":1747670401,\"difficultyLevel\":0,\"mainTitle\":\"测试计划3\",\"sportType\":1,\"subtitle\":\"测试标题说明3\"}],\"endTimestamp\":1747756800,\"fileSize\":0,\"mainTitle\":\"测试计划\",\"planDayCount\":7,\"startTimestamp\":1747152000,\"subtitle\":\"测试标题说明\",\"updateTimestamp\":1747366026}\n";


        AITrainPlanBean aiTrainPlanBean = new AITrainPlanBean();
        if (!TextUtils.isEmpty(jsonData)) {
            aiTrainPlanBean = new Gson().fromJson(jsonData, new TypeToken<AITrainPlanBean>() {
            }.getType());
        }

        LogUtils.e("syncAITrainPlanContent aiTrainPlanBean2 =" + new Gson().toJson(aiTrainPlanBean));

/*
        String actionS =
                "{\n" + "    \"achieveGoals\": 2,\n" + "    \"achieveGoalsValue\": 1001,\n" +
                "    \"actionType\": 10,\n" + "    \"strengthenGoals\": 3,\n" +
                "    \"strengthenGoalsMax\": 2,\n" + "    \"strengthenGoalsMin\": 2\n" + "}";

        List<AITrainActionBean> aiTrainActionBeanList = new ArrayList<>();
        List<AITrainActionGroupBean> aiTrainActionGroupBeanList = new ArrayList<>();
        List<AITrainClassBean> aiTrainClassBeanList = new ArrayList<>();

        for (int i = 0; i < 240; i++) {
            AITrainActionBean actionBean = new Gson().fromJson(actionS, AITrainActionBean.class);
            aiTrainActionBeanList.add(actionBean);
        }

        for (int i = 0; i < 12; i++) {
            AITrainActionGroupBean groupBean = new AITrainActionGroupBean();
            groupBean.setAiTrainActionBeanList(aiTrainActionBeanList);
            aiTrainActionGroupBeanList.add(groupBean);
        }

        for (int i = 0; i < 365; i++) {
            AITrainClassBean classBean = new AITrainClassBean();
            classBean.setAiTrainActionGroupBeanList(aiTrainActionGroupBeanList);
            aiTrainClassBeanList.add(classBean);
        }
        aiTrainPlanBean.setAiTrainClassBeanList(aiTrainClassBeanList);
*/
        return aiTrainPlanBean;
    }
}