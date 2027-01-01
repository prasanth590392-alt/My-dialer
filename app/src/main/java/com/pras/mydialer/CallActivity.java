package com.pras.mydialer;

import android.app.Activity;
import android.os.Bundle;
import android.telecom.Call;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CallActivity extends Activity {

    private TextView statusText;

    private final Call.Callback callback = new Call.Callback() {
        @Override
        public void onStateChanged(Call call, int state) {
            updateStatus(state);
            if (state == Call.STATE_DISCONNECTED) {
                finish();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(40, 60, 40, 40);

        TextView numberText = new TextView(this);
        numberText.setTextSize(32);
        numberText.setGravity(Gravity.CENTER);
        Call call = MyInCallService.currentCall;
        if (call != null && call.getDetails().getHandle() != null) {
            numberText.setText(call.getDetails().getHandle().getSchemeSpecificPart());
        } else {
            numberText.setText("Unknown");
        }
        root.addView(numberText);

        statusText = new TextView(this);
        statusText.setTextSize(20);
        statusText.setGravity(Gravity.CENTER);
        root.addView(statusText);

        Button answerBtn = new Button(this);
        answerBtn.setText("Answer");
        answerBtn.setTextSize(24);
        answerBtn.setOnClickListener(v -> {
            if (MyInCallService.currentCall != null) {
                MyInCallService.currentCall.answer(0);
            }
        });
        root.addView(answerBtn);

        Button rejectBtn = new Button(this);
        rejectBtn.setText("Reject / End");
        rejectBtn.setTextSize(24);
        rejectBtn.setOnClickListener(v -> {
            Call c = MyInCallService.currentCall;
            if (c != null) {
                if (c.getState() == Call.STATE_RINGING) {
                    c.reject(false, null);
                } else {
                    c.disconnect();
                }
            }
            finish();
        });
        root.addView(rejectBtn);

        setContentView(root);

        if (call != null) {
            call.registerCallback(callback);
            updateStatus(call.getState());
        }
    }

    private void updateStatus(int state) {
        String text;
        switch (state) {
            case Call.STATE_RINGING: text = "Incoming call..."; break;
            case Call.STATE_DIALING: text = "Calling..."; break;
            case Call.STATE_ACTIVE: text = "On call"; break;
            case Call.STATE_DISCONNECTED: text = "Call ended"; break;
            default: text = "State: " + state;
        }
        statusText.setText(text);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (MyInCallService.currentCall != null) {
            MyInCallService.currentCall.unregisterCallback(callback);
        }
    }
}
