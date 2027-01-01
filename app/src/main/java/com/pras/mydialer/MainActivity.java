package com.pras.mydialer;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView numberText;
    private String number = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 60, 40, 40);

        numberText = new TextView(this);
        numberText.setTextSize(36);
        numberText.setGravity(Gravity.CENTER);
        numberText.setMinHeight(160);
        root.addView(numberText);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        String[] keys = {"1","2","3","4","5","6","7","8","9","*","0","#"};
        for (String key : keys) {
            Button b = new Button(this);
            b.setText(key);
            b.setTextSize(28);
            b.setOnClickListener(v -> {
                number += key;
                numberText.setText(number);
            });
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            b.setLayoutParams(p);
            grid.addView(b);
        }
        root.addView(grid);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        Button deleteBtn = new Button(this);
        deleteBtn.setText("Delete");
        deleteBtn.setOnClickListener(v -> {
            if (!number.isEmpty()) {
                number = number.substring(0, number.length() - 1);
                numberText.setText(number);
            }
        });

        Button callBtn = new Button(this);
        callBtn.setText("Call");
        callBtn.setTextSize(24);
        callBtn.setOnClickListener(v -> makeCall());

        row.addView(deleteBtn);
        row.addView(callBtn);
        root.addView(row);

        Button defaultBtn = new Button(this);
        defaultBtn.setText("Set as Default Dialer");
        defaultBtn.setOnClickListener(v -> requestDefaultDialer());
        root.addView(defaultBtn);

        setContentView(root);
    }

    private void makeCall() {
        if (number.isEmpty()) {
            Toast.makeText(this, "Number podu Pras", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.fromParts("tel", number, null);
        TelecomManager tm = (TelecomManager) getSystemService(TELECOM_SERVICE);
        try {
            tm.placeCall(uri, new Bundle());
        } catch (SecurityException e) {
            Intent i = new Intent(Intent.ACTION_CALL, uri);
            startActivity(i);
        }
    }

    private void requestDefaultDialer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager rm = (RoleManager) getSystemService(ROLE_SERVICE);
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_DIALER)
                    && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                Intent i = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER);
                startActivityForResult(i, 1);
            } else {
                Toast.makeText(this, "Already default dialer", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
