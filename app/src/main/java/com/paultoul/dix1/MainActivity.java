package com.paultoul.dix1;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.view.Display;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int here = getWindowManager().getDefaultDisplay().getDisplayId();

        // No celular: abre o desktop também no monitor
        if (here == Display.DEFAULT_DISPLAY) {
            for (Display d : getSystemService(DisplayManager.class).getDisplays()) {
                if (d.getDisplayId() != here) {
                    Intent i = new Intent(this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                    try {
                        startActivity(i, ActivityOptions.makeBasic()
                            .setLaunchDisplayId(d.getDisplayId()).toBundle());
                    } catch (RuntimeException e) {
                        // o monitor não aceita apps
                    }
                    break;
                }
            }
        }

        Intent query = new Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        List<String> names = new ArrayList<>();
        for (ResolveInfo r : apps) {
            names.add(r.loadLabel(getPackageManager()).toString());
        }

        GridView grid = new GridView(this);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(300);
        grid.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, names));
        grid.setOnItemClickListener((parent, view, pos, id) -> {
            ResolveInfo r = apps.get(pos);
            Intent i = new Intent(query)
                .setClassName(r.activityInfo.packageName, r.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ActivityOptions o = ActivityOptions.makeBasic()
                .setLaunchDisplayId(here)
                .setLaunchBounds(new Rect(100, 100, 1100, 800));
            startActivity(i, o.toBundle());
        });
        setContentView(grid);
    }
}
