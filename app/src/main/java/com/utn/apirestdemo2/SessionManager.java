package com.utn.apirestdemo2;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences("MiAppSession", Context.MODE_PRIVATE);
    }

    public void saveToken(String token) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("TOKEN", token);
        editor.apply();
    }

    public String getToken() {
        return prefs.getString("TOKEN", null);
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}