package com.yc.nadalsdkdemo.test;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;

import com.google.gson.Gson;
import com.yc.nadalsdk.bean.MessageInfo;
import com.yc.nadalsdk.ble.open.UteBleClient;
import com.yc.nadalsdk.constants.RemindType;
import com.yc.nadalsdk.log.LogUtils;
import com.yc.nadalsdkdemo.R;
import com.yc.nadalsdkdemo.basebinding.BaseActivity;
import com.yc.nadalsdkdemo.databinding.ActivityPushTestBinding;

public class PushTestActivity extends BaseActivity<ActivityPushTestBinding> {

    private Context mContext;
    private String appList[];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getApplicationContext();
        addClickListener(new int[]{R.id.btSms, R.id.btCall, R.id.btOther,
                R.id.btQQ, R.id.btWechat,
                R.id.btFacebook, R.id.btTwitter, R.id.btWhatsApp,
                R.id.btSkype, R.id.btFacebookMessenger, R.id.btHangouts,
                R.id.btLine, R.id.btLinkedIn, R.id.btInstagram,
                R.id.btViber, R.id.btKakaoTalk, R.id.btVKontakte,
                R.id.btSnapchat, R.id.btGooglePlus, R.id.btGmail,
                R.id.btFlickr, R.id.btTumblr, R.id.btPinterest,
                R.id.btYouTube, R.id.btTelegram, R.id.btTruecaller,
                R.id.btPaytm, R.id.btZalo, R.id.btimo,
                R.id.btMicrosoftTeams, R.id.btOutlook, R.id.btSwiggy,
                R.id.btZomato, R.id.btGpay, R.id.btPhonePe,
                R.id.btHotstar, R.id.btPrimeVideo, R.id.btFlipkart,
                R.id.btAmazon, R.id.btMyntra, R.id.btNoiseApp,
                R.id.btDailyHunt, R.id.btInshorts, R.id.btBookMyShow,
                R.id.btCalendar, R.id.btJioTv, R.id.btMakeMyTrip,
                R.id.btNetflix, R.id.btOla, R.id.btReflexApp,
                R.id.btUber, R.id.btYTMusic, R.id.btWhatsAppBusiness,
                R.id.btDunzo, R.id.btGaana, R.id.btGoogleDrive,
                R.id.btGoogleChat, R.id.btWynkMusic, R.id.btYahoo,
                R.id.btTitanSmartWorld, R.id.btSlack, R.id.btSpotify,
                R.id.btOKRu, R.id.btYandex, R.id.btMagalu,
                R.id.btAmericanas, R.id.btEnjoei, R.id.btAliexpress,
                R.id.btShopee, R.id.btTikTok, R.id.bt99taxi,
                R.id.btIfood, R.id.btMercadolivre, R.id.btAlarm,
                R.id.btTechnosConnect, R.id.btNubank, R.id.btBradesco,
                R.id.btItau, R.id.btBancoDoBrasil, R.id.btCorreios,
                R.id.btBancoInter, R.id.btCaixaEconomica, R.id.btNeon,
                R.id.btSantander, R.id.btNext, R.id.btGoogleCalendar,
                R.id.btShein, R.id.btGoogleTask, R.id.btMicrosoftToDo,
                R.id.btTickTick, R.id.btTodoist, R.id.btMeesho,
                R.id.btZivame, R.id.btAjio, R.id.btUrbanic,
                R.id.btNykaa, R.id.btHealthifyme, R.id.btCultfit,
                R.id.btFlo, R.id.btHinge, R.id.btBumble,
                R.id.btAlipay, R.id.btMeituan, R.id.btWeibo


        });
        appList = mContext.getResources().getStringArray(R.array.push_app_list);
    }


    @Override
    protected ActivityPushTestBinding getViewBinding(LayoutInflater inflater) {
        return ActivityPushTestBinding.inflate(inflater);
    }

    @Override
    protected void onViewClick(View v) {
        switch (v.getId()) {
            case R.id.btSms:
                sendMessage(RemindType.TYPE_SMS, "");
                break;
            case R.id.btCall:
                notifyIncomingCall();
                break;
            case R.id.btOther:
                sendMessage(RemindType.TYPE_OTHERS, "");
                break;
            case R.id.btQQ:
                sendMessage(RemindType.TYPE_QQ, RemindType.PACKAGE_NAME_QQ);
                break;
            case R.id.btWechat:
                sendMessage(RemindType.TYPE_WECHAT, RemindType.PACKAGE_NAME_WECHAT);
                break;

            case R.id.btFacebook:
                sendMessage(RemindType.TYPE_FACEBOOK, RemindType.PACKAGE_NAME_FACEBOOK);
                break;
            case R.id.btTwitter:
                sendMessage(RemindType.TYPE_TWITTER, RemindType.PACKAGE_NAME_TWITTER);
                break;
            case R.id.btWhatsApp:
                sendMessage(RemindType.TYPE_WHATSAPP, RemindType.PACKAGE_NAME_WHATSAPP);
                break;

            case R.id.btSkype:
                sendMessage(RemindType.TYPE_SKYPE, RemindType.PACKAGE_NAME_SKYPE_2);
                break;
            case R.id.btFacebookMessenger:
                sendMessage(RemindType.TYPE_FACEBOOK_MESSENGER, RemindType.PACKAGE_NAME_FACEBOOK_MESSENGER);
                break;
            case R.id.btHangouts:
                sendMessage(RemindType.TYPE_HANGOUTS, RemindType.PACKAGE_NAME_HANGOUTS);
                break;

            case R.id.btLine:
                sendMessage(RemindType.TYPE_LINE, RemindType.PACKAGE_NAME_LINE);
                break;
            case R.id.btLinkedIn:
                sendMessage(RemindType.TYPE_LINKEDIN, RemindType.PACKAGE_NAME_LINKEDIN);
                break;
            case R.id.btInstagram:
                sendMessage(RemindType.TYPE_INSTAGRAM, RemindType.PACKAGE_NAME_INSTAGRAM);
                break;

            case R.id.btViber:
                sendMessage(RemindType.TYPE_VIBER, RemindType.PACKAGE_NAME_VIBER);
                break;
            case R.id.btKakaoTalk:
                sendMessage(RemindType.TYPE_KAKAO_TALK, RemindType.PACKAGE_NAME_KAKAO_TALK);
                break;
            case R.id.btVKontakte:
                sendMessage(RemindType.TYPE_VKONTAKTE, RemindType.PACKAGE_NAME_VKONTAKTE);
                break;

            case R.id.btSnapchat:
                sendMessage(RemindType.TYPE_SNAPCHAT, RemindType.PACKAGE_NAME_SNAPCHAT);
                break;
            case R.id.btGooglePlus:
                sendMessage(RemindType.TYPE_GOOGLE_PLUS, RemindType.PACKAGE_NAME_GOOGLE_PLUS);
                break;
            case R.id.btGmail:
                sendMessage(RemindType.TYPE_GMAIL, RemindType.PACKAGE_NAME_GMAIL);
                break;

            case R.id.btFlickr:
                sendMessage(RemindType.TYPE_FLICKR, RemindType.PACKAGE_NAME_FLICKR);
                break;
            case R.id.btTumblr:
                sendMessage(RemindType.TYPE_TUMBLR, RemindType.PACKAGE_NAME_TUMBLR);
                break;
            case R.id.btPinterest:
                sendMessage(RemindType.TYPE_PINTEREST, RemindType.PACKAGE_NAME_PINTEREST);
                break;

            case R.id.btYouTube:
                sendMessage(RemindType.TYPE_YOUTUBE, RemindType.PACKAGE_NAME_YouTube);
                break;
            case R.id.btTelegram:
                sendMessage(RemindType.TYPE_TELEGRAM, RemindType.PACKAGE_NAME_TELEGRAM);
                break;
            case R.id.btTruecaller:
                sendMessage(RemindType.TYPE_TRUECALLER, RemindType.PACKAGE_NAME_TRUECALLER);
                break;

            case R.id.btPaytm:
                sendMessage(RemindType.TYPE_PAYTM, RemindType.PACKAGE_NAME_PAYTM);
                break;
            case R.id.btZalo:
                sendMessage(RemindType.TYPE_ZALO, RemindType.PACKAGE_NAME_ZALO);
                break;
            case R.id.btimo:
                sendMessage(RemindType.TYPE_IMO, RemindType.PACKAGE_NAME_IMO);
                break;

            case R.id.btMicrosoftTeams:
                sendMessage(RemindType.TYPE_MICROSOFT_TEAMS, RemindType.PACKAGE_NAME_MICROSOFT_TEAMS);
                break;
            case R.id.btOutlook:
                sendMessage(RemindType.TYPE_OUTLOOK, RemindType.PACKAGE_NAME_OUTLOOK);
                break;
            case R.id.btSwiggy:
                sendMessage(RemindType.TYPE_SWIGGY, "");
                break;

            case R.id.btZomato:
                sendMessage(RemindType.TYPE_ZOMATO, "");
                break;
            case R.id.btGpay:
                sendMessage(RemindType.TYPE_GPAY, "");
                break;
            case R.id.btPhonePe:
                sendMessage(RemindType.TYPE_PHONEPE, "");
                break;

            case R.id.btHotstar:
                sendMessage(RemindType.TYPE_HOTSTAR, "");
                break;
            case R.id.btPrimeVideo:
                sendMessage(RemindType.TYPE_PRIMEVIDEO, "");
                break;
            case R.id.btFlipkart:
                sendMessage(RemindType.TYPE_FLIPKART, "");
                break;

            case R.id.btAmazon:
                sendMessage(RemindType.TYPE_AMAZON, "");
                break;
            case R.id.btMyntra:
                sendMessage(RemindType.TYPE_MYNTRA, "");
                break;
            case R.id.btNoiseApp:
                sendMessage(RemindType.TYPE_NOISEAPP, "");
                break;

            case R.id.btDailyHunt:
                sendMessage(RemindType.TYPE_DAILYHUNT, "");
                break;
            case R.id.btInshorts:
                sendMessage(RemindType.TYPE_INSHORTS, "");
                break;
            case R.id.btBookMyShow:
                sendMessage(RemindType.TYPE_BOOKMYSHOW, "");
                break;

            case R.id.btCalendar:
                sendMessage(RemindType.TYPE_CALENDAR, "");
                break;
            case R.id.btJioTv:
                sendMessage(RemindType.TYPE_JIO_TV, "");
                break;
            case R.id.btMakeMyTrip:
                sendMessage(RemindType.TYPE_MAKE_MY_TRIP, "");
                break;

            case R.id.btNetflix:
                sendMessage(RemindType.TYPE_NETFLIX, "");
                break;
            case R.id.btOla:
                sendMessage(RemindType.TYPE_OLA, "");
                break;
            case R.id.btReflexApp:
                sendMessage(RemindType.TYPE_REFLEX_APP, "");
                break;

            case R.id.btUber:
                sendMessage(RemindType.TYPE_UBER, "");
                break;
            case R.id.btYTMusic:
                sendMessage(RemindType.TYPE_YT_MUSIC, "");
                break;
            case R.id.btWhatsAppBusiness:
                sendMessage(RemindType.TYPE_WHATSAPP_BUSINESS, "");
                break;

            case R.id.btDunzo:
                sendMessage(RemindType.TYPE_DUNZO, "");
                break;
            case R.id.btGaana:
                sendMessage(RemindType.TYPE_GAANA, "");
                break;
            case R.id.btGoogleDrive:
                sendMessage(RemindType.TYPE_GOOGLE_DRIVE, "");
                break;

            case R.id.btGoogleChat:
                sendMessage(RemindType.TYPE_GOOGLECHAT, "");
                break;
            case R.id.btWynkMusic:
                sendMessage(RemindType.TYPE_WYNK_MUSIC, "");
                break;
            case R.id.btYahoo:
                sendMessage(RemindType.TYPE_YAHOO, "");
                break;

            case R.id.btTitanSmartWorld:
                sendMessage(RemindType.TYPE_TITAN_SMART_WORLD, "");
                break;
            case R.id.btSlack:
                sendMessage(RemindType.TYPE_SLACK, "");
                break;
            case R.id.btSpotify:
                sendMessage(RemindType.TYPE_SPOTIFY, "");
                break;

            case R.id.btOKRu:
                sendMessage(RemindType.TYPE_OK_RU, "");
                break;
            case R.id.btYandex:
                sendMessage(RemindType.TYPE_YANDEX, "");
                break;
            case R.id.btMagalu:
                sendMessage(RemindType.TYPE_MAGALU, "");
                break;

            case R.id.btAmericanas:
                sendMessage(RemindType.TYPE_AMERICANAS, "");
                break;
            case R.id.btEnjoei:
                sendMessage(RemindType.TYPE_ENJOEI, "");
                break;
            case R.id.btAliexpress:
                sendMessage(RemindType.TYPE_ALIEXPRESS, "");
                break;

            case R.id.btShopee:
                sendMessage(RemindType.TYPE_SHOPEE, "");
                break;
            case R.id.btTikTok:
                sendMessage(RemindType.TYPE_TIKTOK, "");
                break;
            case R.id.bt99taxi:
                sendMessage(RemindType.TYPE_99TAXI, "");
                break;

            case R.id.btIfood:
                sendMessage(RemindType.TYPE_IFOOD, "");
                break;
            case R.id.btMercadolivre:
                sendMessage(RemindType.TYPE_MERCADO_LIVRE, "");
                break;
            case R.id.btAlarm:
                sendMessage(RemindType.TYPE_ALARM, "");
                break;

            case R.id.btTechnosConnect:
                sendMessage(RemindType.TYPE_TECHNOS_CONNECT, "");
                break;
            case R.id.btNubank:
                sendMessage(RemindType.TYPE_NUBANK, "");
                break;
            case R.id.btBradesco:
                sendMessage(RemindType.TYPE_BRADESCO, "");
                break;

            case R.id.btItau:
                sendMessage(RemindType.TYPE_ITAU, "");
                break;
            case R.id.btBancoDoBrasil:
                sendMessage(RemindType.TYPE_BANCO_DO_BRASIL, "");
                break;
            case R.id.btCorreios:
                sendMessage(RemindType.TYPE_CORREIOS, "");
                break;

            case R.id.btBancoInter:
                sendMessage(RemindType.TYPE_BANCO_DO_BRASIL, "");
                break;
            case R.id.btCaixaEconomica:
                sendMessage(RemindType.TYPE_CAIXA_ECONOMICA, "");
                break;
            case R.id.btNeon:
                sendMessage(RemindType.TYPE_NEON, "");
                break;

            case R.id.btSantander:
                sendMessage(RemindType.TYPE_SANTANDER, "");
                break;
            case R.id.btNext:
                sendMessage(RemindType.TYPE_NEXT, "");
                break;
            case R.id.btGoogleCalendar:
                sendMessage(RemindType.TYPE_GOOGLE_CALENDAR, "");
                break;

            case R.id.btShein:
                sendMessage(RemindType.TYPE_SHEIN, "");
                break;
            case R.id.btGoogleTask:
                sendMessage(RemindType.TYPE_GOOGLE_TASK, "");
                break;
            case R.id.btMicrosoftToDo:
                sendMessage(RemindType.TYPE_MICROSOFT_TO_DO, "");
                break;

            case R.id.btTickTick:
                sendMessage(RemindType.TYPE_TICK_TICK, "");
                break;
            case R.id.btTodoist:
                sendMessage(RemindType.TYPE_TODOIST, "");
                break;
            case R.id.btMeesho:
                sendMessage(RemindType.TYPE_MEESHO, "");
                break;
            case R.id.btZivame:
                sendMessage(RemindType.TYPE_ZIVAME, "");
                break;
            case R.id.btAjio:
                sendMessage(RemindType.TYPE_AJIO, "");
                break;
            case R.id.btUrbanic:
                sendMessage(RemindType.TYPE_URBANIC, "");
                break;
            case R.id.btNykaa:
                sendMessage(RemindType.TYPE_NYKAA, "");
                break;
            case R.id.btHealthifyme:
                sendMessage(RemindType.TYPE_HEALTHIFYME, "");
                break;
            case R.id.btCultfit:
                sendMessage(RemindType.TYPE_CULTFIT, "");
                break;
            case R.id.btFlo:
                sendMessage(RemindType.TYPE_FLO, "");
                break;
            case R.id.btHinge:
                sendMessage(RemindType.TYPE_HINGE, "");
                break;
            case R.id.btBumble:
                sendMessage(RemindType.TYPE_BUMBLE, "");
                break;
            case R.id.btAlipay:
                sendMessage(RemindType.TYPE_ALIPAY, "");
                break;
            case R.id.btMeituan:
                sendMessage(RemindType.TYPE_MEITUAN, "");
                break;
            case R.id.btWeibo:
                sendMessage(RemindType.TYPE_WEIBO, "");
                break;
            default:
                break;
        }
    }

    private String content = "APP/短信推送内容";
    private String contact = "张三";
    private String phoneNumber = "18812345678";

    private void sendMessage(int type, String pack) {
        if (!TextUtils.isEmpty(binding.edtAppPushContent.getText().toString())) {
            content = binding.edtAppPushContent.getText().toString();
        }
        if (!TextUtils.isEmpty(binding.edtContact.getText().toString())) {
            contact = binding.edtContact.getText().toString();
        }
        if (!TextUtils.isEmpty(binding.edtPhoneNumber.getText().toString())) {
            phoneNumber = binding.edtPhoneNumber.getText().toString();
        }
        MessageInfo info = new MessageInfo();
        info.setType(type);
        info.setContent(content);
        if (type == RemindType.TYPE_SMS) {
            info.setContact(contact);
            info.setPhoneNumber(phoneNumber);
        } else {
            info.setTitle(getTitle(type));
        }
        if (!TextUtils.isEmpty(pack)) {
            info.setSourcePackage(pack);
        }
        info.setVibrate(true);
        LogUtils.i("sendMessage info=" + new Gson().toJson(info));
        UteBleClient.getUteBleClient().getUteBleConnection().sendMessage(info);
    }

    private void notifyIncomingCall() {

        if (!TextUtils.isEmpty(binding.edtContact.getText().toString())) {
            contact = binding.edtContact.getText().toString();
        }
        if (!TextUtils.isEmpty(binding.edtPhoneNumber.getText().toString())) {
            phoneNumber = binding.edtPhoneNumber.getText().toString();
        }
        LogUtils.i("notifyIncomingCall contact=" + contact + ",phoneNumber=" + phoneNumber);
        UteBleClient.getUteBleClient().getUteBleConnection().notifyIncomingCall(contact, phoneNumber);
    }


    //消息类型的包名转换成SDK枚举
    public int packageToType(String pack) {
        int type = RemindType.TYPE_OTHERS;
        switch (pack) {
            case RemindType.PACKAGE_NAME_QQ:
                type = RemindType.TYPE_QQ;
                break;
            case RemindType.PACKAGE_NAME_WECHAT:
                type = RemindType.TYPE_WECHAT;
                break;
            case RemindType.PACKAGE_NAME_FACEBOOK:
                type = RemindType.TYPE_FACEBOOK;
                break;
            case RemindType.PACKAGE_NAME_FACEBOOK_MESSENGER:
                type = RemindType.TYPE_FACEBOOK_MESSENGER;
                break;
            case RemindType.PACKAGE_NAME_TWITTER:
                type = RemindType.TYPE_TWITTER;
                break;
            case RemindType.PACKAGE_NAME_WHATSAPP:
                type = RemindType.TYPE_WHATSAPP;
                break;
            case RemindType.PACKAGE_NAME_LINE:
                type = RemindType.TYPE_LINE;
                break;
            case RemindType.PACKAGE_NAME_SKYPE_2:
                type = RemindType.TYPE_SKYPE;
                break;
            case RemindType.PACKAGE_NAME_HANGOUTS:
                type = RemindType.TYPE_HANGOUTS;
                break;
            case RemindType.PACKAGE_NAME_LINKEDIN:
                type = RemindType.TYPE_LINKEDIN;
                break;
            case RemindType.PACKAGE_NAME_INSTAGRAM:
                type = RemindType.TYPE_INSTAGRAM;
                break;
            case RemindType.PACKAGE_NAME_VIBER:
                type = RemindType.TYPE_VIBER;
                break;
            case RemindType.PACKAGE_NAME_KAKAO_TALK:
                type = RemindType.TYPE_KAKAO_TALK;
                break;
            case RemindType.PACKAGE_NAME_VKONTAKTE:
                type = RemindType.TYPE_VKONTAKTE;
                break;
            case RemindType.PACKAGE_NAME_SNAPCHAT:
                type = RemindType.TYPE_SNAPCHAT;
                break;
            case RemindType.PACKAGE_NAME_GOOGLE_PLUS:
                type = RemindType.TYPE_GOOGLE_PLUS;
                break;
            case RemindType.PACKAGE_NAME_GMAIL:
                type = RemindType.TYPE_GMAIL;
                break;
            case RemindType.PACKAGE_NAME_FLICKR:
                type = RemindType.TYPE_FLICKR;
                break;
            case RemindType.PACKAGE_NAME_TUMBLR:
                type = RemindType.TYPE_TUMBLR;
                break;
            case RemindType.PACKAGE_NAME_PINTEREST:
                type = RemindType.TYPE_PINTEREST;
                break;
            case RemindType.PACKAGE_NAME_YouTube:
                type = RemindType.TYPE_YOUTUBE;
                break;
            case RemindType.PACKAGE_NAME_TELEGRAM:
                type = RemindType.TYPE_TELEGRAM;
                break;
            case RemindType.PACKAGE_NAME_TRUECALLER:
                type = RemindType.TYPE_TRUECALLER;
                break;
            case RemindType.PACKAGE_NAME_PAYTM:
                type = RemindType.TYPE_PAYTM;
                break;
            case RemindType.PACKAGE_NAME_ZALO:
                type = RemindType.TYPE_ZALO;
                break;
            case RemindType.PACKAGE_NAME_IMO:
                type = RemindType.TYPE_IMO;
                break;
            case RemindType.PACKAGE_NAME_MICROSOFT_TEAMS:
                type = RemindType.TYPE_MICROSOFT_TEAMS;
                break;
            case RemindType.PACKAGE_NAME_OK_RU:
                break;
            case RemindType.PACKAGE_NAME_YANDEX:
                break;
        }

        return type;
    }

    public String getTitle(int type) {
        String title = "other";
        title = appList[type];

//        switch (type) {
//            case RemindType.TYPE_QQ:
//                title = "QQ";
//                break;
//            case RemindType.TYPE_WECHAT:
//                title = "WECHAT";
//                break;
//
//            case RemindType.TYPE_FACEBOOK:
//                title = "FACEBOOK";
//                break;
//            case RemindType.TYPE_FACEBOOK_MESSENGER:
//                title = "FACEBOOK_MESSENGER";
//                break;
//            case RemindType.TYPE_TWITTER:
//                title = "TWITTER";
//                break;
//
//            case RemindType.TYPE_WHATSAPP:
//                title = "WHATSAPP";
//                break;
//            case RemindType.TYPE_LINE:
//                title = "LINE";
//                break;
//            case RemindType.TYPE_SKYPE:
//                title = "SKYPE";
//                break;
//            case RemindType.TYPE_HANGOUTS:
//                title = "HANGOUTS";
//                break;
//            case RemindType.TYPE_LINKEDIN:
//                title = "LINKEDIN";
//                break;
//            case RemindType.TYPE_INSTAGRAM:
//                title = "INSTAGRAM";
//                break;
//            case RemindType.TYPE_VIBER:
//                title = "VIBER";
//                break;
//            case RemindType.TYPE_KAKAO_TALK:
//                title = "KAKAO_TALK";
//                break;
//            case RemindType.TYPE_VKONTAKTE:
//                title = "VKONTAKTE";
//                break;
//            case RemindType.TYPE_SNAPCHAT:
//                title = "SNAPCHAT";
//                break;
//            case RemindType.TYPE_GOOGLE_PLUS:
//                title = "GOOGLE_PLUS";
//                break;
//            case RemindType.TYPE_GMAIL:
//                title = "GMAIL";
//                break;
//            case RemindType.TYPE_FLICKR:
//                title = "FLICKR";
//                break;
//            case RemindType.TYPE_TUMBLR:
//                title = "TUMBLR";
//                break;
//            case RemindType.TYPE_PINTEREST:
//                title = "PINTEREST";
//                break;
//            case RemindType.TYPE_YOUTUBE:
//                title = "YOUTUBE";
//                break;
//            case RemindType.TYPE_TELEGRAM:
//                title = "TELEGRAM";
//                break;
//            case RemindType.TYPE_TRUECALLER:
//                title = "TRUECALLER";
//                break;
//            case RemindType.TYPE_PAYTM:
//                title = "PAYTM";
//                break;
//            case RemindType.TYPE_ZALO:
//                title = "ZALO";
//                break;
//            case RemindType.TYPE_IMO:
//                title = "IMO";
//                break;
//            case RemindType.TYPE_MICROSOFT_TEAMS:
//                title = "TEAMS";
//                break;
//        }

        return title;
    }
}