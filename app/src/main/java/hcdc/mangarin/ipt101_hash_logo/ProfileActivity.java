package hcdc.mangarin.ipt101_hash_logo;

import android.os.Bundle;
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
        profile = new ProfileStore(this);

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
        refresh();
    }

    private void refresh() {
        ((TextView) findViewById(R.id.userName)).setText(profile.getName());

        boolean premium = new GoalStore(this).isPremium();
        findViewById(R.id.premiumBadge).setVisibility(premium ? View.VISIBLE : View.GONE);

        List<NewsItem> saved = new ArrayList<>();
        for (int id : new SavedStore(this).getIds()) {
            NewsItem item = NewsRepository.getById(id);
            if (item != null) saved.add(item);
        }
        adapter.submit(saved);
        ((TextView) findViewById(R.id.savedHeading)).setText("Saved Stories (" + saved.size() + ")");
        findViewById(R.id.savedEmpty).setVisibility(saved.isEmpty() ? View.VISIBLE : View.GONE);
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
        profile.setName(name);
        endEdit();
    }

    private void endEdit() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etName.getWindowToken(), 0);
        }

        editRow.setVisibility(View.GONE);
        nameRow.setVisibility(View.VISIBLE);
        editButton.setVisibility(View.VISIBLE);
        refresh();
    }
}
