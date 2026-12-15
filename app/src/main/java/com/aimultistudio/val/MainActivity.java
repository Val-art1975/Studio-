package com.aimultistudio.val;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(30, 40, 30, 30);
        layout.setBackgroundColor(Color.rgb(20, 25, 45));

        TextView title = new TextView(this);
        title.setText("AI MULTI STUDIO VAL");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        String[] buttons = {
            "🎬 Створити мультфільм",
            "🐉 Персонажі",
            "🎨 Створити зображення",
            "🎤 Озвучення",
            "📚 Мої проєкти",
            "⚙️ Налаштування"
        };

        for (String name : buttons) {
            Button button = new Button(this);
            button.setText(name);
            layout.addView(button);
        }

        setContentView(layout);
    }
}
