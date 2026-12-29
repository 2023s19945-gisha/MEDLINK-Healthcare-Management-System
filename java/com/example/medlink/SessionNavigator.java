package com.example.medlink;

import android.app.Activity;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;

public final class SessionNavigator {

    private SessionNavigator() {
    }

    public static void signOutAndOpenLogin(Activity activity) {
        FirebaseAuth.getInstance().signOut();
        openLogin(activity);
    }

    public static void openLogin(Activity activity) {
        Intent intent = new Intent(activity, login.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
