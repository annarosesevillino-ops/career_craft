package com.example.careercraft.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "cc_prefs";
    private SharedPreferences prefs;
    public SharedPrefManager(Context ctx){
        prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    public void setLoggedIn(boolean v){ prefs.edit().putBoolean("logged_in", v).apply(); }
    public boolean isLoggedIn(){ return prefs.getBoolean("logged_in", false); }
}
