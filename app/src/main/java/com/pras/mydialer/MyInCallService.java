package com.pras.mydialer;

import android.content.Intent;
import android.telecom.Call;
import android.telecom.InCallService;

public class MyInCallService extends InCallService {

    public static Call currentCall;

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        currentCall = call;
        Intent i = new Intent(this, CallActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        if (currentCall == call) {
            currentCall = null;
        }
    }
}
