package com.example.messenger;

import android.content.Context;
import android.os.Vibrator;
import android.content.SharedPreferences;

import static com.example.messenger.UserStaticInfo.LOGIN;
import static com.example.messenger.UserStaticInfo.PASSWORD;

public class Transform {
    public static final String APP_PREFERENCES = "mysettings";
    public static int parseIntOrDefault(String whatParse, int defaultValue) {
        int parse;
        // проверяем на возможность перевода
        try {
            parse = Integer.parseInt(whatParse);
        } catch (NumberFormatException e) {
            // устанавливаем defaultValue, если не получилось
            parse = defaultValue;
        }
        return parse;
    }
    public static Boolean StringNoNull(String string) {
        if (string == null)
            return false;
        else return string.length() != 0;
    }

    public static void Vibrate(Context context) {
        // длительность в миллисекундах
        long mills = 1000L;
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        // проверка возможности вибрации
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(mills);
        }
    }

    public static void SaveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor e = sp.edit();
        e.putString(LOGIN, login);
        e.putString(PASSWORD, password);
        e.apply(); // не забудь подтвердить изменения
    }
}