package com.example.manga.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class NetworkUtils {

    public static boolean isOnline(Context context){

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if(cm == null) return false;

        NetworkInfo net = cm.getActiveNetworkInfo();

        return net != null && net.isConnected();
    }
}