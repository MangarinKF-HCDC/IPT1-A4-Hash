package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.GoalStore;
import hcdc.mangarin.ipt101_hash_logo.data.NewsRepository;
import hcdc.mangarin.ipt101_hash_logo.data.ProfileStore;
import hcdc.mangarin.ipt101_hash_logo.model.Goal;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends BaseActivity {

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected int getTabIndex() {
        return 0;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View blurBackground = findViewById(R.id.header_blur_background);
        View weatherBlur = findViewById(R.id.weather_blur_bg);
        View rewardsBlur = findViewById(R.id.rewards_blur_bg);
        View exclusiveBlur = findViewById(R.id.exclusive_blur_bg);
        View forYouBlur = findViewById(R.id.foryou_blur_bg);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RenderEffect blur = RenderEffect.createBlurEffect(30f, 30f, Shader.TileMode.CLAMP);
            if (blurBackground != null) blurBackground.setRenderEffect(blur);
            if (weatherBlur != null) weatherBlur.setRenderEffect(blur);
            if (rewardsBlur != null) rewardsBlur.setRenderEffect(blur);
            if (exclusiveBlur != null) exclusiveBlur.setRenderEffect(blur);
            if (forYouBlur != null) forYouBlur.setRenderEffect(blur);
        }

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        setupNav();
        setupIndicator(0);
        animatePageContent();
        showRandomStories();

        loadWeather();
        refreshGoalTile();
    }

    private void showRandomStories() {
        List<NewsItem> pool = new ArrayList<>();
        for (NewsItem item : NewsRepository.getAll(this)) {
            if (item.imageRes != 0 || (item.assetPath != null && !item.assetPath.isEmpty())) {
                pool.add(item);
            }
        }
        if (pool.size() < 2) return;
        Collections.shuffle(pool);
        bindTile(pool.get(0), R.id.exclusive_image, R.id.exclusive_title, R.id.superButtonExclusive);
        bindTile(pool.get(1), R.id.foryou_image, R.id.foryou_title, R.id.superButtonForYou);
    }

    private void bindTile(NewsItem item, int imageId, int titleId, int tileId) {
        ImageView imgView = findViewById(imageId);
        TextView txtView = findViewById(titleId);
        View tileView = findViewById(tileId);

        if (imgView != null) {
            if (item.imageRes != 0) {
                imgView.setImageResource(item.imageRes);
            } else if (item.assetPath != null && !item.assetPath.isEmpty()) {
                try (InputStream is = getAssets().open(item.assetPath)) {
                    imgView.setImageDrawable(Drawable.createFromStream(is, null));
                } catch (IOException ignored) {
                }
            }
        }
        if (txtView != null) {
            txtView.setText(item.title);
        }
        if (tileView != null) {
            tileView.setOnClickListener(v -> openArticle(item.id));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshGoalTile();
        TextView greeting = findViewById(R.id.tvUserGreeting);
        if (greeting != null) {
            greeting.setText("Howdy " + new ProfileStore(this).getName() + "!");
        }
    }

    private void refreshGoalTile() {
        GoalStore store = new GoalStore(this);
        bindGoalRow(R.id.rowRead, Goal.Type.READ, "Read", store);
        bindGoalRow(R.id.rowShare, Goal.Type.SHARE, "Share", store);
        bindGoalRow(R.id.rowLike, Goal.Type.LIKE, "Like", store);
    }

    private void bindGoalRow(int rowId, Goal.Type type, String verb, GoalStore store) {
        View row = findViewById(rowId);
        if (row == null) return;
        TextView title = row.findViewById(R.id.homeGoalTitle);
        TextView count = row.findViewById(R.id.homeGoalCount);
        ProgressBar bar = row.findViewById(R.id.homeGoalBar);

        Goal goal = store.nextOpen(type);
        if (goal == null) {
            Goal lastGoal = null;
            for (Goal g : Goal.ALL) {
                if (g.type == type) lastGoal = g;
            }
            if (title != null && lastGoal != null) title.setText(lastGoal.title);
            if (count != null) count.setText("Done");
            if (bar != null) GoalUi.styleBar(this, bar, 1, 1, true);
            return;
        }

        int progress = store.progress(goal);
        if (title != null) title.setText(goal.title);
        if (count != null) count.setText(progress + "/" + goal.target);
        if (bar != null) GoalUi.styleBar(this, bar, goal.target, progress, false);
    }

    private void loadWeather() {
        io.execute(() -> {
            try {
                URL url = new URL("https://api.open-meteo.com/v1/forecast"
                        + "?latitude=7.07&longitude=125.61&current=temperature_2m,weather_code");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                }
                JSONObject current = new JSONObject(sb.toString()).getJSONObject("current");
                int temp = (int) Math.round(current.getDouble("temperature_2m"));
                int code = current.getInt("weather_code");
                runOnUiThread(() -> {
                    TextView tempText = findViewById(R.id.temp_text);
                    ImageView weatherIcon = findViewById(R.id.imageView10);
                    if (tempText != null) tempText.setText(temp + "°C");
                    if (weatherIcon != null) weatherIcon.setImageResource(iconFor(code));
                });
            } catch (Exception e) {
                // Keep default values on network failure
            }
        });
    }

    private int iconFor(int code) {
        if (code == 0) return R.drawable.sunny;
        if (code >= 1 && code <= 3) return R.drawable.partly_cloudy;
        if (code >= 45 && code <= 48) return R.drawable.cloudy;
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return R.drawable.rainy;
        if (code >= 95 && code <= 99) return R.drawable.stormy;
        return R.drawable.sunny;
    }
}
