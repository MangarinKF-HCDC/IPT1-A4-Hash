package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;

import android.content.Intent;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    private boolean navigating = false;

    @Override
    protected void onResume() {
        super.onResume();
        navigating = false;
    }

    protected abstract int getTabIndex();

    protected View[] tabButtons() {
        return new View[]{
                findViewById(R.id.superButtonHome),
                findViewById(R.id.superButtonFind),
                findViewById(R.id.superButtonRewards),
                findViewById(R.id.superButtonProfile)
        };
    }

    protected int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    protected void setupNav() {
        View menuBlur = findViewById(R.id.menubar_blur_background);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && menuBlur != null) {
            RenderEffect blur = RenderEffect.createBlurEffect(30f, 30f, Shader.TileMode.CLAMP);
            menuBlur.setRenderEffect(blur);
        }

        bind(R.id.superButtonHome, MainActivity.class, 0);
        bind(R.id.label_home, MainActivity.class, 0);
        bind(R.id.superButtonFind, FindActivity.class, 1);
        bind(R.id.label_search, FindActivity.class, 1);
        bind(R.id.superButtonRewards, RewardsActivity.class, 2);
        bind(R.id.label_rewards, RewardsActivity.class, 2);
        bind(R.id.superButtonProfile, ProfileActivity.class, 3);
        bind(R.id.label_accounts, ProfileActivity.class, 3);
    }

    protected void setupIndicator(int index) {
        final View pill = findViewById(R.id.menuIndicator);
        final View[] tabs = tabButtons();
        final View home = tabs[0];
        if (pill == null || home == null) return;

        final int prev = getIntent().getIntExtra("prevTab", index);

        home.post(() -> {
            if (home.getWidth() <= 0) return;

            int previousIndex = prev >= 0 && prev < tabs.length ? prev : index;
            float homeCenter = home.getLeft() + home.getWidth() / 2f;
            View previousTab = tabs[previousIndex];
            View selectedTab = tabs[index];
            float fromX = previousTab.getLeft() + previousTab.getWidth() / 2f - homeCenter;
            float toX = selectedTab.getLeft() + selectedTab.getWidth() / 2f - homeCenter;

            pill.animate().cancel();
            pill.setTranslationX(fromX);
            pill.setVisibility(View.VISIBLE);

            if (previousIndex != index) {
                pill.animate()
                        .translationX(toX)
                        .setDuration(300)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        });
    }

    protected void goTo(Class<?> target, int currentIndex, int targetIndex) {
        if (navigating || currentIndex == targetIndex) return;
        navigating = true;
        Intent i = new Intent(this, target);
        i.putExtra("prevTab", currentIndex);
        i.putExtra("fromIndex", currentIndex);
        i.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        overridePendingTransition(0, 0);
        if (!(this instanceof MainActivity)) {
            finish();
            overridePendingTransition(0, 0);
        }
    }

    private void bind(int viewId, Class<?> target, int targetIndex) {
        View button = findViewById(viewId);
        if (button == null) return;
        button.setOnClickListener(v -> goTo(target, getTabIndex(), targetIndex));
    }

    protected void animatePageContent() {
        View pageContent = findViewById(R.id.pageContent);
        if (pageContent == null) return;

        int fromIndex = getIntent().getIntExtra("fromIndex", -1);
        int targetIndex = getTabIndex();

        float startX = 800f; // Default slide from right
        if (fromIndex != -1 && fromIndex > targetIndex) {
            startX = -800f; // Slide from left when going backwards
        }

        pageContent.setTranslationX(startX);
        pageContent.setAlpha(0f);
        pageContent.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(280)
                .start();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        animatePageContent();
        setupIndicator(getTabIndex());
    }

    protected void openArticle(int newsId) {
        Intent intent = new Intent(this, ArticleActivity.class);
        intent.putExtra("news_id", newsId);
        startActivity(intent);
    }
}
