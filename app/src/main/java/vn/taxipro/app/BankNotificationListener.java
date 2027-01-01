package vn.taxipro.app;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.Arrays;
import java.util.List;

public class BankNotificationListener extends NotificationListenerService {
    private static final List<String> BANK_PACKAGES = Arrays.asList(
        // Ngân hàng truyền thống
        "com.VCB",                          // Vietcombank
        "com.mbmobile",                     // MB Bank
        "vn.com.techcombank.bb.app",        // Techcombank
        "com.vnpay.bidv",                   // BIDV SmartBanking
        "com.vnpay.Agribank3g",             // Agribank Plus
        "com.vietinbank.ipay",              // VietinBank iPay
        "https://acb.com.vn",                // ACB ONE
        "com.vnpay.vpbankonline",           // VPBank NEO
        "com.tpb.mb.gprsandroid",           // TPBank Mobile
        "com.sacombank.ewallet",            // Sacombank Pay / mBanking
        "com.vib.myvib2",                   // MyVIB
        "com.vnpay.hdbank",                 // HDBank
        "com.shb.mbanking",                 // SHB Mobile
        "vn.com.msb.smartBanking",          // MSB mBank
        "com.ocb.omniextra",                // OCB OMNI
        "com.lienviet24h.mobile",           // LPBank
        // Ví điện tử & Ngân hàng số
        "com.mservice.momotransfer",        // Ví MoMo
        "vn.com.vng.zalopay",               // Ví ZaloPay
        "com.bplus.vtpay",                  // Viettel Money
        "vn.vnpay.merchant",                // Ví VNPAY / VNPAY Merchant
        "com.airpay.ecommerce.vn",          // Ví ShopeePay
        "io.timo.digitalbank",              // Ngân hàng số Timo
        "xyz.be.cake",                      // Ngân hàng số Cake by VPBank
        "vn.tnex.consumer"                  // Ngân hàng số TNEX
    );

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;
        String pkg = sbn.getPackageName();
        if (pkg == null || !BANK_PACKAGES.contains(pkg)) return;

        Bundle extras = sbn.getNotification().extras;
        if (extras == null) return;

        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence bigTextCs = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);

        String title = titleCs != null ? titleCs.toString() : "";
        String text = bigTextCs != null ? bigTextCs.toString() : (textCs != null ? textCs.toString() : "");

        if (!title.isEmpty() || !text.isEmpty()) {
            MainActivity.sendBankNotificationToWeb(pkg, title, text);
        }
    }
}
