package com.aimultistudio.val;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;

public class MainActivity extends Activity {

    private LinearLayout root;
    private final int dark = Color.rgb(20, 25, 45);
    private final int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private TextView makeTitle(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(white);
        view.setGravity(Gravity.CENTER);
        view.setPadding(8, 18, 8, 18);
        return view;
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        return button;
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 30, 24, 24);
        root.setBackgroundColor(dark);

        root.addView(makeTitle("AI MULTI STUDIO VAL", 27));

        Button create = makeButton("🎬 Створити мультфільм");
        create.setOnClickListener(v -> showMovieEditor());
        root.addView(create);

        String[] buttons = {
            "🐉 Персонажі",
            "🎨 Створити зображення",
            "🎤 Озвучення",
            "📚 Мої проєкти",
            "⚙️ Налаштування"
        };

        for (String name : buttons) {
            Button button = makeButton(name);
            button.setOnClickListener(v ->
                Toast.makeText(this, "Цей розділ буде додано наступним етапом.", Toast.LENGTH_SHORT).show()
            );
            root.addView(button);
        }

        setContentView(root);
    }

    private void showMovieEditor() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(dark);

        root.addView(makeTitle("НОВИЙ МУЛЬТФІЛЬМ", 24));

        TextView nameLabel = new TextView(this);
        nameLabel.setText("Назва мультфільму");
        nameLabel.setTextColor(white);
        nameLabel.setTextSize(16);
        root.addView(nameLabel);

        EditText nameInput = new EditText(this);
        nameInput.setSingleLine(true);
        nameInput.setHint("Наприклад: Пригоди Філа");
        nameInput.setTextColor(white);
        nameInput.setHintTextColor(Color.LTGRAY);
        root.addView(nameInput);

        TextView storyLabel = new TextView(this);
        storyLabel.setText("Сюжет мультфільму");
        storyLabel.setTextColor(white);
        storyLabel.setTextSize(16);
        storyLabel.setPadding(0, 18, 0, 0);
        root.addView(storyLabel);

        EditText storyInput = new EditText(this);
        storyInput.setHint("Опиши, що відбувається у твоєму мультфільмі...");
        storyInput.setTextColor(white);
        storyInput.setHintTextColor(Color.LTGRAY);
        storyInput.setGravity(Gravity.TOP | Gravity.START);
        storyInput.setMinLines(5);
        storyInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        root.addView(storyInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        Button save = makeButton("💾 Зберегти чернетку");
        save.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String story = storyInput.getText().toString().trim();
            if (name.isEmpty()) {
                nameInput.setError("Введи назву мультфільму");
                nameInput.requestFocus();
                return;
            }
            getSharedPreferences("studio_projects", MODE_PRIVATE)
                .edit()
                .putString("draft_name", name)
                .putString("draft_story", story)
                .apply();
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(storyInput.getWindowToken(), 0);
            Toast.makeText(this, "Чернетку збережено на цьому телефоні!", Toast.LENGTH_LONG).show();
        });
        root.addView(save);

        Button back = makeButton("⬅ Назад");
        back.setOnClickListener(v -> showHome());
        root.addView(back);

        String savedName = getSharedPreferences("studio_projects", MODE_PRIVATE)
                .getString("draft_name", "");
        String savedStory = getSharedPreferences("studio_projects", MODE_PRIVATE)
                .getString("draft_story", "");
        nameInput.setText(savedName);
        storyInput.setText(savedStory);

        setContentView(root);
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}
