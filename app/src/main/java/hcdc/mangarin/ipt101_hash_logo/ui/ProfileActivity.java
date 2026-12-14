package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.GoalStore;
import hcdc.mangarin.ipt101_hash_logo.data.NewsRepository;
import hcdc.mangarin.ipt101_hash_logo.data.ProfileStore;
import hcdc.mangarin.ipt101_hash_logo.data.ArticleActivityStore;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import android.os.Bundle;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import hcdc.mangarin.ipt101_hash_logo.data.AccountState;
import hcdc.mangarin.ipt101_hash_logo.data.CloudProfile;
import hcdc.mangarin.ipt101_hash_logo.data.GoogleLogin;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends BaseActivity {

    private NewsGridAdapter adapter;
    private ProfileStore profile;
    private View nameRow;
    private View editRow;
    private View editButton;
    private EditText etName;
    private boolean savingName;
    private String displayedUid;
    private int nameRevision;
    private ListenerRegistration savedListener;

    @Override
    protected int getTabIndex() {
        return 3;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setupNav();
        setupIndicator(3);
        animatePageContent();
        findViewById(R.id.profile_login).setOnClickListener(v -> AuthActivity.open(this));
        profile = new ProfileStore(this);
        findViewById(R.id.profile_logout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            GoogleLogin.clear(this);
            endEdit();
            showSession();
        });

        nameRow = findViewById(R.id.nameRow);
        editRow = findViewById(R.id.editRow);
        editButton = findViewById(R.id.superButtonEditProfile);
        etName = findViewById(R.id.etName);

        RecyclerView grid = findViewById(R.id.savedGrid);
        grid.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        adapter = new NewsGridAdapter(item -> openArticle(item.id));
        grid.setAdapter(adapter);

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startEdit();
            }
        });
        findViewById(R.id.superButtonConfirmName).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmEdit();
            }
        });
        findViewById(R.id.superButtonCancelName).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                endEdit();
            }
        });
        etName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                confirmEdit();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showSession();
    }

    @Override protected void onPause() {
        stopSavedListener();
        super.onPause();
    }

    private void stopSavedListener() {
        if (savedListener != null) savedListener.remove();
        savedListener = null;
    }

    private void showSession() {
        stopSavedListener();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = user == null ? null : user.getUid();
        if (!java.util.Objects.equals(displayedUid, uid)) {
            displayedUid = uid;
            savingName = false;
            findViewById(R.id.superButtonConfirmName).setEnabled(true);
            etName.setText("");
            endEdit();
        }
        findViewById(R.id.profile_guest_content).setVisibility(user == null ? View.VISIBLE : View.GONE);
        findViewById(R.id.profile_signed_in_content).setVisibility(user == null ? View.GONE : View.VISIBLE);
        if (user == null) {
            adapter.submit(new ArrayList<>());
            return;
        }
        profile = new ProfileStore(this);
        refresh();
        loadSavedArticles(uid);
        int revision = ++nameRevision;
        CloudProfile.loadOrCreate(user, user.getDisplayName() == null ? profile.getName() : null)
                .addOnSuccessListener(this, name -> {
                    if (!uid.equals(AccountState.uid()) || savingName || revision != nameRevision) return;
                    profile.setName(name);
                    refresh();
                });
    }

    private void refresh() {
        ((TextView) findViewById(R.id.userName)).setText(profile.getName());

        boolean premium = new GoalStore(this).isPremium();
        findViewById(R.id.premiumBadge).setVisibility(premium ? View.VISIBLE : View.GONE);

    }

    private void loadSavedArticles(String uid) {
        TextView header = findViewById(R.id.savedHeading);
        View empty = findViewById(R.id.savedEmpty);
        adapter.submit(new ArrayList<>());
        header.setText("Loading saved stories…");
        empty.setVisibility(View.GONE);
        savedListener = new ArticleActivityStore().savedArticles(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (isFinishing() || isDestroyed() || !uid.equals(AccountState.uid())) return;
                    if (error != null || snapshot == null) {
                        header.setText("Saved stories unavailable");
                        return;
                    }
                    List<NewsItem> saved = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        try {
                            NewsItem article = NewsRepository.getById(this, Integer.parseInt(doc.getId()));
                            if (article != null) saved.add(article);
                        } catch (NumberFormatException ignored) {
                            // Ignore records that do not map to a bundled article.
                        }
                    }
                    adapter.submit(saved);
                    header.setText("Saved Stories (" + saved.size() + ")");
                    empty.setVisibility(saved.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void startEdit() {
        nameRow.setVisibility(View.GONE);
        editButton.setVisibility(View.GONE);
        editRow.setVisibility(View.VISIBLE);

        etName.setText(profile.getName());
        etName.setSelection(etName.getText().length());
        etName.requestFocus();

        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etName, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void confirmEdit() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.length() > CloudProfile.MAX_NAME_LENGTH) {
            etName.setError("Use 80 characters or fewer.");
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || savingName) return;
        savingName = true;
        nameRevision++;
        View confirm = findViewById(R.id.superButtonConfirmName);
        confirm.setEnabled(false);
        CloudProfile.changeName(user, name).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed() || !user.getUid().equals(AccountState.uid())) return;
            savingName = false;
            confirm.setEnabled(true);
            if (task.isSuccessful()) {
                profile.setName(task.getResult());
                endEdit();
            } else {
                Toast.makeText(this, "Name couldn’t sync. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void endEdit() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etName.getWindowToken(), 0);
        }

        editRow.setVisibility(View.GONE);
        nameRow.setVisibility(View.VISIBLE);
        editButton.setVisibility(View.VISIBLE);
        if (AccountState.uid() != null) refresh();
    }
}
