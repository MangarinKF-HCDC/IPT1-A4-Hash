package hcdc.mangarin.ipt101_hash_logo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class ArticleActivity extends AppCompatActivity {

    private NewsItem news;
    private SharedPreferences prefs;
    private boolean liked;
    private int likeCount;
    private TextView likeLabel;
    private TextView likeCountText;
    private Button saveButton;
    private TextView commentsHeader;
    private LinearLayout commentList;
    private ScrollView scroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_article);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.article_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        news = NewsRepository.getById(getIntent().getIntExtra("news_id", 0));
        if (news == null) {
            finish();
            return;
        }

        prefs = getSharedPreferences("hash_prefs", MODE_PRIVATE);
        scroll = findViewById(R.id.articleScroll);
        likeLabel = findViewById(R.id.likeLabel);
        likeCountText = findViewById(R.id.likeCountText);
        saveButton = findViewById(R.id.superButtonSave);
        commentsHeader = findViewById(R.id.commentsHeader);
        commentList = findViewById(R.id.commentList);
        EditText etComment = findViewById(R.id.etComment);

        ImageView cover = findViewById(R.id.coverImage);
        if (news.imageRes != 0) {
            cover.setImageResource(news.imageRes);
            cover.setVisibility(View.VISIBLE);
        } else if (news.assetPath != null && !news.assetPath.isEmpty()) {
            try (InputStream is = getAssets().open(news.assetPath)) {
                Drawable d = Drawable.createFromStream(is, null);
                cover.setImageDrawable(d);
                cover.setVisibility(View.VISIBLE);
            } catch (IOException e) {
                cover.setVisibility(View.GONE);
            }
        } else {
            cover.setVisibility(View.GONE);
        }

        ((TextView) findViewById(R.id.categoryText)).setText(news.category.toUpperCase());
        ((TextView) findViewById(R.id.titleText)).setText(news.title);
        ((TextView) findViewById(R.id.authorText)).setText("By " + news.author + ", " + news.source);
        ((TextView) findViewById(R.id.dateText)).setText(news.time);
        ((TextView) findViewById(R.id.bodyText)).setText(news.body);

        liked = prefs.getBoolean("liked_" + news.id, false);
        likeCount = prefs.getInt("likes_" + news.id, 0);
        refreshLike();
        refreshSave();

        findViewById(R.id.superButtonBack).setOnClickListener(v -> finish());
        findViewById(R.id.superButtonLike).setOnClickListener(v -> toggleLike());
        saveButton.setOnClickListener(v -> toggleSave());
        findViewById(R.id.superButtonShare).setOnClickListener(v -> shareStory());
        findViewById(R.id.superButtonSendComment).setOnClickListener(v -> {
            String text = etComment.getText().toString().trim();
            if (text.isEmpty()) return;
            NewsRepository.addComment(news.id, text);
            etComment.setText("");
            renderComments();
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        });

        renderComments();
        announce(new GoalStore(this).addRead(news.id));
    }

    private void toggleLike() {
        liked = !liked;
        likeCount += liked ? 1 : -1;
        prefs.edit()
                .putBoolean("liked_" + news.id, liked)
                .putInt("likes_" + news.id, likeCount)
                .apply();
        if (liked) {
            announce(new GoalStore(this).addLike(news.id));
        }
        refreshLike();
    }

    private void refreshLike() {
        if (likeLabel != null) likeLabel.setText(liked ? "Liked" : "Like");
        if (likeCountText != null) likeCountText.setText(String.valueOf(likeCount));
    }

    private void toggleSave() {
        boolean saved = new SavedStore(this).toggle(news.id);
        Toast.makeText(this, saved ? "Saved to your profile" : "Removed from saved",
                Toast.LENGTH_SHORT).show();
        refreshSave();
    }

    private void refreshSave() {
        if (saveButton != null) {
            saveButton.setText(new SavedStore(this).isSaved(news.id) ? "Saved" : "Save");
        }
    }

    private void shareStory() {
        announce(new GoalStore(this).addShare(news.id));
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, news.title + " via Hash");
        startActivity(Intent.createChooser(send, "Share story"));
    }

    private void announce(List<Goal> completed) {
        for (Goal g : completed) {
            Toast.makeText(this,
                    g.title + " complete! " + GoalUi.coinText(g.coins),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void renderComments() {
        List<String> comments = NewsRepository.getComments(news.id);
        commentList.removeAllViews();
        for (String c : comments) {
            TextView row = (TextView) getLayoutInflater()
                    .inflate(R.layout.item_comment, commentList, false);
            row.setText(c);
            commentList.addView(row);
        }
        commentsHeader.setText("Comments (" + comments.size() + ")");
    }
}
