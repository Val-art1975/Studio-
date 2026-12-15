
package com.aimultistudio.val;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.UUID;

public class MainActivity extends Activity {

    private LinearLayout root;
    private final int dark = Color.rgb(20,25,45);
    private final int white = Color.WHITE;
    private String currentId = null;

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences("studio_projects", MODE_PRIVATE);
    }

    private JSONArray getProjects() {
        try {
            return new JSONArray(prefs().getString("projects", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void saveProjects(JSONArray projects) {
        prefs().edit().putString("projects", projects.toString()).apply();
    }

    private TextView makeTitle(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(white);
        view.setGravity(Gravity.CENTER);
        view.setPadding(8,18,8,18);
        return view;
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        return button;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,30,24,24);
        root.setBackgroundColor(dark);

        root.addView(makeTitle("🐉 AI MULTI STUDIO VAL",27));
        root.addView(makeTitle("Твоя студія мультфільмів",18));

        Button create = makeButton("🎬 Створити мультфільм");
        create.setOnClickListener(v -> showMovieEditor(null));
        root.addView(create);

        String[] names = {
            "🐉 Персонажі",
            "🎨 Створити зображення",
            "🎤 Озвучення",
            "📚 Мої проєкти",
            "⚙️ Налаштування"
        };

        for (String name : names) {
            Button b = makeButton(name);
            b.setOnClickListener(v -> {
                if (name.contains("Мої проєкти")) {
    showProjects();
} else if (name.contains("Персонажі")) {
    showCharacters();
} else {
    Toast.makeText(this,
        "Цей розділ буде додано наступним етапом.",
        Toast.LENGTH_SHORT).show();
}
            });
            root.addView(b);
        }

        setContentView(root);
    }

    private void migrateOldDraft() {
        JSONArray projects = getProjects();

        String oldName = prefs().getString("draft_name", "");
        String oldStory = prefs().getString("draft_story", "");

        if (oldName.trim().isEmpty()) return;

        for (int i=0; i<projects.length(); i++) {
            JSONObject p = projects.optJSONObject(i);
            if (p != null && oldName.equals(p.optString("name"))
                    && oldStory.equals(p.optString("story"))) {
                return;
            }
        }

        try {
            JSONObject p = new JSONObject();
            p.put("id", UUID.randomUUID().toString());
            p.put("name", oldName);
            p.put("story", oldStory);
            projects.put(p);
            saveProjects(projects);
        } catch (Exception e) {}
    }

    private void showProjects() {
        migrateOldDraft();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20,20,20,20);
        root.setBackgroundColor(dark);

        root.addView(makeTitle("📚 МОЇ ПРОЄКТИ",25));

        JSONArray projects = getProjects();

        if (projects.length() == 0) {
            root.addView(makeTitle("Поки що проєктів немає.",17));
        }

        for (int i=0; i<projects.length(); i++) {
            JSONObject p = projects.optJSONObject(i);
            if (p == null) continue;

            String id = p.optString("id");
            String name = p.optString("name", "Без назви");
            String story = p.optString("story", "");

            TextView title = makeTitle("🎬 " + name,20);
            root.addView(title);
Button phil = new Button(this);
phil.setText("🐉 ПЕРЕГЛЯНУТИ 3D ФІЛА");
root.addView(phil);

phil.setOnClickListener(v -> showPhil3D());
            TextView description = new TextView(this);
            description.setText(story);
            description.setTextColor(Color.LTGRAY);
            description.setPadding(12,5,12,12);
            root.addView(description);

            Button edit = makeButton("✏️ Відкрити та редагувати");
            edit.setOnClickListener(v -> showMovieEditor(id));
            root.addView(edit);

            Button delete = makeButton("🗑 Видалити проєкт");
            delete.setOnClickListener(v -> deleteProject(id));
            root.addView(delete);

            View line = new View(this);
            line.setBackgroundColor(Color.GRAY);
            root.addView(line, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2));
        }

        Button add = makeButton("➕ Створити мультфільм");
        add.setOnClickListener(v -> showMovieEditor(null));
        root.addView(add);

        Button back = makeButton("⬅ Назад до меню");
        back.setOnClickListener(v -> showHome());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void showMovieEditor(String id) {
        currentId = id;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,24,24,24);
        root.setBackgroundColor(dark);

        root.addView(makeTitle("🎬 НОВИЙ МУЛЬТФІЛЬМ",24));

        TextView nameLabel = new TextView(this);
        nameLabel.setText("Назва мультфільму");
        nameLabel.setTextColor(white);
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
        root.addView(storyLabel);

        EditText storyInput = new EditText(this);
        storyInput.setHint("Опиши свою історію...");
        storyInput.setTextColor(white);
        storyInput.setHintTextColor(Color.LTGRAY);
        storyInput.setGravity(Gravity.TOP | Gravity.START);
        storyInput.setMinLines(5);
        storyInput.setInputType(
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        root.addView(storyInput);

        if (id != null) {
            JSONArray projects = getProjects();
            for (int i=0; i<projects.length(); i++) {
                JSONObject p = projects.optJSONObject(i);
                if (p != null && id.equals(p.optString("id"))) {
                    nameInput.setText(p.optString("name"));
                    storyInput.setText(p.optString("story"));
                    break;
                }
            }
        } else {
            nameInput.setText("");
            storyInput.setText("");
        }

        Button save = makeButton("💾 Зберегти проєкт");
        save.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String story = storyInput.getText().toString();

            if (name.isEmpty()) {
                nameInput.setError("Введи назву мультфільму");
                return;
            }

            JSONArray projects = getProjects();
            JSONObject found = null;

            if (currentId != null) {
                for (int i=0; i<projects.length(); i++) {
                    JSONObject p = projects.optJSONObject(i);
                    if (p != null && currentId.equals(p.optString("id"))) {
                        found = p;
                        break;
                    }
                }
            }

            try {
                if (found == null) {
                    found = new JSONObject();
                    currentId = UUID.randomUUID().toString();
                    found.put("id", currentId);
                    projects.put(found);
                }

                found.put("name", name);
                found.put("story", story);
                saveProjects(projects);

                prefs().edit()
                    .putString("draft_name", name)
                    .putString("draft_story", story)
                    .apply();

                ((InputMethodManager)getSystemService(
                    Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(
                        storyInput.getWindowToken(), 0);

                Toast.makeText(this,
                    "✅ Проєкт збережено!",
                    Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                Toast.makeText(this,
                    "Помилка збереження",
                    Toast.LENGTH_LONG).show();
            }
        });
        root.addView(save);

        Button projectsButton = makeButton("📚 Мої проєкти");
        projectsButton.setOnClickListener(v -> showProjects());
        root.addView(projectsButton);

        Button back = makeButton("⬅ Назад до меню");
        back.setOnClickListener(v -> showHome());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void deleteProject(String id) {
        new AlertDialog.Builder(this)
            .setTitle("Видалити проєкт?")
            .setMessage("Цю дію не можна скасувати.")
            .setNegativeButton("Скасувати", (d,w) -> {})
            .setPositiveButton("Видалити", (d,w) -> {
                JSONArray old = getProjects();
                JSONArray updated = new JSONArray();

                for (int i=0; i<old.length(); i++) {
                    JSONObject p = old.optJSONObject(i);
                    if (p != null && !id.equals(p.optString("id"))) {
                        updated.put(p);
                    }
                }

                saveProjects(updated);
                showProjects();
            })
            .show();
    }

   @Override
public void onBackPressed() {
    showHome();
}

private android.content.SharedPreferences characterPrefs() {
    return getSharedPreferences("studio_characters", MODE_PRIVATE);
}

private JSONArray getCharacters() {
    try {
        return new JSONArray(
            characterPrefs().getString("characters", "[]")
        );
    } catch (Exception e) {
        return new JSONArray();
    }
}

private void saveCharacters(JSONArray characters) {
    characterPrefs().edit()
        .putString("characters", characters.toString())
        .apply();
}

private void showCharacters() {
    root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(24, 24, 24, 24);
    root.setBackgroundColor(dark);

    TextView title = new TextView(this);
    title.setText("МОЇ ПЕРСОНАЖІ");
    title.setTextColor(white);
    title.setTextSize(25);
    root.addView(title);

    Button add = new Button(this);
    add.setText("+ Додати персонажа");
    root.addView(add);

    add.setOnClickListener(v -> showCharacterEditor(null));

    JSONArray characters = getCharacters();

    for (int i = 0; i < characters.length(); i++) {
        JSONObject character = characters.optJSONObject(i);
        if (character == null) continue;

        String id = character.optString("id");
        String name = character.optString("name", "Без імені");

        Button item = new Button(this);
        item.setText(name);
        root.addView(item);

        item.setOnClickListener(v -> showCharacterEditor(id));

        Button delete = new Button(this);
        delete.setText("Видалити " + name);
        root.addView(delete);

        delete.setOnClickListener(v -> deleteCharacter(id));
    }

    Button back = new Button(this);
    back.setText("Назад");
    root.addView(back);
    back.setOnClickListener(v -> showHome());

    setContentView(root);
}

private void showCharacterEditor(String id) {
    JSONObject old = null;
    JSONArray characters = getCharacters();

    if (id != null) {
        for (int i = 0; i < characters.length(); i++) {
            JSONObject item = characters.optJSONObject(i);
            if (item != null && id.equals(item.optString("id"))) {
                old = item;
                break;
            }
        }
    }

    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(24, 24, 24, 24);
    layout.setBackgroundColor(dark);

    TextView title = new TextView(this);
    title.setText("ПЕРСОНАЖ");
    title.setTextColor(white);
    title.setTextSize(24);
    layout.addView(title);

    EditText name = new EditText(this);
    name.setHint("Ім'я персонажа");
    layout.addView(name);

    EditText appearance = new EditText(this);
    appearance.setHint("Зовнішність");
    layout.addView(appearance);

    EditText personality = new EditText(this);
    personality.setHint("Характер");
    layout.addView(personality);

    EditText story = new EditText(this);
    story.setHint("Історія персонажа");
    layout.addView(story);

    if (old != null) {
        name.setText(old.optString("name"));
        appearance.setText(old.optString("appearance"));
        personality.setText(old.optString("personality"));
        story.setText(old.optString("story"));
    }

    Button save = new Button(this);
    save.setText("ЗБЕРЕГТИ");
    layout.addView(save);

    save.setOnClickListener(v -> {
        try {
            String characterId = id == null
                ? UUID.randomUUID().toString() : id;

            JSONObject character = new JSONObject();
            character.put("id", characterId);
            character.put("name", name.getText().toString());
            character.put("appearance", appearance.getText().toString());
            character.put("personality", personality.getText().toString());
            character.put("story", story.getText().toString());

            JSONArray updated = new JSONArray();
            boolean found = false;

            for (int i = 0; i < characters.length(); i++) {
                JSONObject item = characters.optJSONObject(i);
                if (item == null) continue;

                if (characterId.equals(item.optString("id"))) {
                    updated.put(character);
                    found = true;
                } else {
                    updated.put(item);
                }
            }

            if (!found) updated.put(character);

            saveCharacters(updated);
            Toast.makeText(this, "Персонажа збережено", Toast.LENGTH_SHORT).show();
            showCharacters();

        } catch (Exception e) {
            Toast.makeText(this, "Помилка збереження", Toast.LENGTH_SHORT).show();
        }
    });

    Button back = new Button(this);
    back.setText("Назад");
    layout.addView(back);
    back.setOnClickListener(v -> showCharacters());

    setContentView(layout);
}

private void deleteCharacter(String id) {
    new AlertDialog.Builder(this)
        .setTitle("Видалити персонажа?")
        .setPositiveButton("Так", (dialog, which) -> {
            JSONArray old = getCharacters();
            JSONArray updated = new JSONArray();

            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item != null && !id.equals(item.optString("id"))) {
                    updated.put(item);
                }
            }

            saveCharacters(updated);
            showCharacters();
        })
        .setNegativeButton("Ні", null)
        .show(); }
         private void showPhil3D() {
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(20, 30, 20, 20);
    layout.setBackgroundColor(dark);

    layout.addView(makeTitle("🐉 ФІЛ — МІЙ 3D ПЕРСОНАЖ", 24));

    TextView info = new TextView(this);
    info.setText("Модель Phil.glb підготовлена для перегляду.");
    info.setTextColor(white);
    info.setTextSize(18);
    layout.addView(info);

    Button back = makeButton("⬅ Назад до персонажів");
    back.setOnClickListener(v -> showCharacters());
    layout.addView(back);

    setContentView(layout);
} }
