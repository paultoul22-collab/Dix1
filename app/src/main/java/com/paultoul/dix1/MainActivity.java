package com.paultoul.dix1;

import android.app.*;
import android.os.*;
import android.hardware.display.DisplayManager;
import android.view.*;
import android.webkit.*;
import android.widget.*;

public class MainActivity extends Activity {
    Presentation screen;
    FrameLayout root;
    TextView cursor;
    View target;
    float x = 200, y = 200, lx, ly, sx, sy;
    long down;
    boolean drag;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout phone = new LinearLayout(this);
        phone.setOrientation(LinearLayout.VERTICAL);

        EditText text = new EditText(this);
        text.setHint("Site, pesquisa ou texto");
        phone.addView(text);
        button(phone, "Enviar", () -> {
            String s = text.getText().toString().trim();
            if (target instanceof WebView) {
                String url = s.startsWith("http") ? s
                    : s.contains(".") && !s.contains(" ") ? "https://" + s
                    : "https://www.google.com/search?q=" + android.net.Uri.encode(s);
                ((WebView) target).loadUrl(url);
            } else if (target instanceof EditText) {
                ((EditText) target).append(s + "\n");
            }
            text.setText("");
        });
        Button mode = button(phone, "Arrastar: não", null);
        mode.setOnClickListener(v -> {
            drag = !drag;
            mode.setText(drag ? "Arrastar: sim" : "Arrastar: não");
        });
        button(phone, "Rolar ↑", () -> { if (target != null) target.scrollBy(0, -300); });
        button(phone, "Rolar ↓", () -> { if (target != null) target.scrollBy(0, 300); });

        TextView pad = new TextView(this);
        pad.setText("TOUCHPAD\nToque = clique");
        pad.setGravity(Gravity.CENTER);
        pad.setBackgroundColor(0xFF303030);
        pad.setTextColor(0xFFFFFFFF);
        pad.setOnTouchListener((v, e) -> {
            if (root == null) return true;
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                lx = sx = e.getX();
                ly = sy = e.getY();
                down = e.getEventTime();
                if (drag) send(MotionEvent.ACTION_DOWN);
            } else if (a == MotionEvent.ACTION_MOVE) {
                x = Math.max(0, Math.min(root.getWidth() - 1, x + (e.getX() - lx) * 1.5f));
                y = Math.max(0, Math.min(root.getHeight() - 1, y + (e.getY() - ly) * 1.5f));
                lx = e.getX();
                ly = e.getY();
                cursor.setX(x);
                cursor.setY(y);
                if (drag) send(MotionEvent.ACTION_MOVE);
            } else if (a == MotionEvent.ACTION_UP) {
                if (drag) send(MotionEvent.ACTION_UP);
                else if (Math.hypot(e.getX() - sx, e.getY() - sy) < 20
                        && e.getEventTime() - down < 300) {
                    send(MotionEvent.ACTION_DOWN);
                    send(MotionEvent.ACTION_UP);
                }
            }
            return true;
        });
        phone.addView(pad, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(phone);
    }

    Button button(ViewGroup parent, String name, Runnable action) {
        Button b = new Button(parent.getContext());
        b.setText(name);
        if (action != null) b.setOnClickListener(v -> action.run());
