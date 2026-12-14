package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.AccountState;
import hcdc.mangarin.ipt101_hash_logo.data.ArticleComments;
import hcdc.mangarin.ipt101_hash_logo.data.GoalStore;
import hcdc.mangarin.ipt101_hash_logo.data.NewsRepository;
import hcdc.mangarin.ipt101_hash_logo.data.ArticleActivityStore;
import hcdc.mangarin.ipt101_hash_logo.model.Goal;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.InputFilter;
import android.text.format.DateFormat;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ArticleActivity extends AppCompatActivity {

    private NewsItem news;
    private final ArticleActivityStore activityStore = new ArticleActivityStore();
    private ListenerRegistration likeListener, saveListener;
    private String renderedUid;
    private boolean liked;
    private boolean saved;
    private TextView likeLabel;
    private TextView likeCountText;
    private Button saveButton;
    private TextView commentsHeader;
    private LinearLayout commentList;
    private ArticleComments articleComments;
    private ListenerRegistration commentListener;
    private boolean posting;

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

        news = NewsRepository.getById(this, getIntent().getIntExtra("news_id", 0));
        if (news == null) {
            finish();
            return;
        }

        articleComments = new ArticleComments(news.id);
        likeLabel = findViewById(R.id.likeLabel);
        likeCountText = findViewById(R.id.likeCountText);
        saveButton = findViewById(R.id.superButtonSave);
        commentsHeader = findViewById(R.id.commentsHeader);
        commentList = findViewById(R.id.commentList);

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

        findViewById(R.id.superButtonBack).setOnClickListener(v -> finish());
        findViewById(R.id.superButtonLike).setOnClickListener(v -> requireAccount(this::toggleLike));
        saveButton.setOnClickListener(v -> requireAccount(this::toggleSave));
        findViewById(R.id.superButtonShare).setOnClickListener(v -> shareStory());
        findViewById(R.id.superButtonSendComment).setOnClickListener(v -> requireAccount(this::sendComment));

        announce(new GoalStore(this).addRead(news.id));
    }

    @Override protected void onResume() {
        super.onResume();
        if (news != null) refreshSession();
    }

    @Override protected void onPause() {
        stopCommentListener();
        stopArticleActivity();
        super.onPause();
    }

    private void refreshSession() {
        String uid = AccountState.uid();
        if (renderedUid != null && !renderedUid.equals(uid)) {
            ((EditText) findViewById(R.id.etComment)).setText("");
        }
        if (!java.util.Objects.equals(renderedUid, uid)) {
            liked = false;
            saved = false;
        }
        renderedUid = uid;
        startArticleActivity(uid);
        refreshLike();
        refreshSave();
        refreshComments(uid);
    }

    private void requireAccount(Runnable action) {
        if (AccountState.uid() == null) {
            GuestPrompt.show(this);
            return;
        }
        if (!AccountState.uid().equals(renderedUid)) refreshSession();
        action.run();
    }

    private void sendComment() {
        EditText input = findViewById(R.id.etComment);
        String uid = AccountState.uid();
        if (uid == null || posting) return;
        String draft = input.getText().toString();
        String message = validateComment(input);
        if (message == null) return;
        posting = true;
        View send = findViewById(R.id.superButtonSendComment);
        send.setEnabled(false);
        articleComments.post(uid, message).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            posting = false;
            send.setEnabled(true);
            if (!uid.equals(AccountState.uid())) return;
            if (task.isSuccessful()) {
                if (draft.equals(input.getText().toString())) input.setText("");
            } else if (task.getException() instanceof FirebaseFirestoreException
                    && ((FirebaseFirestoreException) task.getException()).getCode()
                    == FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                Toast.makeText(this, R.string.comment_profile_required, Toast.LENGTH_LONG).show();
            } else showCommentError();
        });
    }

    private void startArticleActivity(String uid) {
        stopArticleActivity();
        if (uid == null) return;
        likeListener = activityStore.state(uid, ArticleActivityStore.Kind.LIKES, news.id)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !uid.equals(AccountState.uid())) return;
                    liked = snapshot.exists();
                    refreshLike();
                });
        saveListener = activityStore.state(uid, ArticleActivityStore.Kind.SAVES, news.id)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !uid.equals(AccountState.uid())) return;
                    saved = snapshot.exists();
                    refreshSave();
                });
    }

    private void stopArticleActivity() {
        if (likeListener != null) likeListener.remove();
        if (saveListener != null) saveListener.remove();
        likeListener = null;
        saveListener = null;
    }

    private void toggleLike() {
        toggleActivity(ArticleActivityStore.Kind.LIKES, findViewById(R.id.superButtonLike));
    }

    private void toggleSave() {
        toggleActivity(ArticleActivityStore.Kind.SAVES, saveButton);
    }

    private void toggleActivity(ArticleActivityStore.Kind kind, View control) {
        String uid = AccountState.uid();
        if (uid == null || !control.isEnabled()) return;
        control.setEnabled(false);
        activityStore.toggle(uid, kind, news.id).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            control.setEnabled(true);
            if (!uid.equals(AccountState.uid())) return;
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Couldn’t sync. Check your connection and try again.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            boolean selected = Boolean.TRUE.equals(task.getResult());
            // The active listener is the source of truth, including changes from other devices.
            if (kind == ArticleActivityStore.Kind.LIKES && selected) {
                announce(new GoalStore(this).addLike(news.id));
            } else if (kind == ArticleActivityStore.Kind.SAVES) {
                Toast.makeText(this, selected ? "Saved to your profile" : "Removed from saved",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshLike() {
        if (likeLabel != null) likeLabel.setText(liked ? "Liked" : "Like");
        if (likeCountText != null) likeCountText.setText(liked ? "1" : "0");
    }

    private void refreshSave() {
        if (saveButton != null) saveButton.setText(saved ? "Saved" : "Save");
    }

    private void shareStory() {
        announce(new GoalStore(this).addShare(news.id));
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        String message = getString(R.string.article_share_via_hash, news.title);
        Uri link = Uri.parse(news.link);
        if ("https".equalsIgnoreCase(link.getScheme()) && link.getHost() != null) {
            message += "\n" + news.link;
        }
        send.putExtra(Intent.EXTRA_TEXT, message);
        startActivity(Intent.createChooser(send, getString(R.string.article_share_title)));
    }

    private void announce(List<Goal> completed) {
        for (Goal g : completed) {
            Toast.makeText(this,
                    g.title + " complete! " + GoalUi.coinText(g.coins),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void stopCommentListener() {
        if (commentListener != null) {
            commentListener.remove();
            commentListener = null;
        }
    }

    private void refreshComments(String uid) {
        stopCommentListener();
        commentList.removeAllViews();
        if (uid == null) {
            commentsHeader.setText(R.string.comment_signed_out);
            return;
        }
        commentsHeader.setText(R.string.comment_loading);
        commentListener = articleComments.recent().addSnapshotListener((snapshot, error) -> {
            if (isFinishing() || isDestroyed() || !uid.equals(AccountState.uid())) return;
            if (error != null || snapshot == null) {
                commentList.removeAllViews();
                commentsHeader.setText(R.string.comment_unavailable);
                return;
            }
            renderComments(snapshot.getDocuments(), uid);
        });
    }

    private void renderComments(List<DocumentSnapshot> comments, String uid) {
        commentList.removeAllViews();
        for (DocumentSnapshot comment : comments) {
            View row = getLayoutInflater().inflate(R.layout.item_comment, commentList, false);
            String author = comment.getString("authorName");
            if (author == null || author.trim().isEmpty()) author = getString(R.string.comment_reader);
            String initial = new String(Character.toChars(author.codePointAt(0))).toUpperCase(Locale.getDefault());
            ((TextView) row.findViewById(R.id.comment_avatar)).setText(initial);
            ((TextView) row.findViewById(R.id.comment_author)).setText(author);
            ((TextView) row.findViewById(R.id.comment_body)).setText(comment.getString("body"));
            com.google.firebase.Timestamp createdAt = comment.getTimestamp("createdAt");
            String time = getString(R.string.comment_sending);
            if (createdAt != null) {
                Date date = createdAt.toDate();
                time = DateFormat.getMediumDateFormat(this).format(date) + " · "
                        + DateFormat.getTimeFormat(this).format(date);
                if (comment.getTimestamp("editedAt") != null)
                    time = getString(R.string.comment_edited_time, time);
            }
            ((TextView) row.findViewById(R.id.comment_time)).setText(time);
            if (uid.equals(comment.getString("authorUid")) && !comment.getMetadata().hasPendingWrites()) {
                View more = row.findViewById(R.id.comment_more);
                more.setVisibility(View.VISIBLE);
                more.setOnClickListener(v -> openCommentMenu(v, comment, uid));
            }
            commentList.addView(row);
        }
        int count = comments.size();
        commentsHeader.setText(count < ArticleComments.RECENT_LIMIT
                ? getResources().getQuantityString(R.plurals.comment_count, count, count)
                : getString(R.string.comment_at_least, count));
    }

    private void openCommentMenu(View anchor, DocumentSnapshot comment, String uid) {
        if (!uid.equals(AccountState.uid())) return;
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.comment_edit);
        menu.getMenu().add(0, 2, 1, R.string.comment_delete);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) editComment(comment, uid);
            else if (item.getItemId() == 2) confirmDeleteComment(comment, uid);
            else return false;
            return true;
        });
        menu.show();
    }

    private void editComment(DocumentSnapshot comment, String uid) {
        EditText input = new EditText(this);
        input.setMinLines(2);
        input.setMaxLines(5);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(ArticleComments.MAX_LENGTH)});
        input.setText(comment.getString("body"));
        input.setSelection(input.length());
        LinearLayout content = new LinearLayout(this);
        int margin = Math.round(24 * getResources().getDisplayMetrics().density);
        content.setPadding(margin, 0, margin, 0);
        content.addView(input, new LinearLayout.LayoutParams(-1, -2));
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(R.string.comment_edit_title)
                .setView(content).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.comment_save, null).create();
        dialog.setOnShowListener(ignored -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {
                String message = validateComment(input);
                if (message == null || !uid.equals(AccountState.uid())) return;
                if (message.equals(comment.getString("body"))) {
                    dialog.dismiss();
                    return;
                }
                save.setEnabled(false);
                articleComments.edit(comment.getId(), message).addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed() || !uid.equals(AccountState.uid())) return;
                    if (task.isSuccessful()) dialog.dismiss();
                    else {
                        save.setEnabled(true);
                        showCommentError();
                    }
                });
            });
        });
        dialog.show();
    }

    private void confirmDeleteComment(DocumentSnapshot comment, String uid) {
        new AlertDialog.Builder(this).setTitle(R.string.comment_delete_title)
                .setMessage(R.string.comment_delete_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.comment_delete, (dialog, which) -> {
                    if (!uid.equals(AccountState.uid())) return;
                    Task<Void> task = articleComments.delete(uid, comment.getId());
                    task.addOnFailureListener(this, error -> showCommentError());
                }).show();
    }

    private String validateComment(EditText input) {
        String message = input.getText().toString().trim();
        if (message.isEmpty()) input.setError(getString(R.string.comment_empty_error));
        else if (message.length() > ArticleComments.MAX_LENGTH) input.setError(getString(R.string.comment_length_error));
        else return message;
        return null;
    }

    private void showCommentError() {
        Toast.makeText(this, R.string.comment_error, Toast.LENGTH_LONG).show();
    }
}
