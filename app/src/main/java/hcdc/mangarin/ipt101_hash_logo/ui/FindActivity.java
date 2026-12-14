package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.NewsRepository;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FindActivity extends BaseActivity {

    private NewsGridAdapter adapter;
    private final List<NewsItem> shuffled = new ArrayList<>();

    @Override
    protected int getTabIndex() {
        return 1;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_find);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.find_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setupNav();
        setupIndicator(1);
        animatePageContent();

        RecyclerView grid = findViewById(R.id.newsGrid);
        grid.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        adapter = new NewsGridAdapter(item -> openArticle(item.id));
        grid.setAdapter(adapter);

        EditText input = findViewById(R.id.etSearch);
        Button search = findViewById(R.id.superButtonSearch);
        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filter(input.getText().toString());
            }
        });

        shuffled.addAll(NewsRepository.getAll(this));
        Collections.shuffle(shuffled);

        filter("");
    }

    private void filter(String query) {
        String q = query.trim().toLowerCase();
        List<NewsItem> results = new ArrayList<>();
        for (NewsItem item : shuffled) {
            if (q.isEmpty()
                    || item.title.toLowerCase().contains(q)
                    || item.category.toLowerCase().contains(q)
                    || item.author.toLowerCase().contains(q)
                    || item.source.toLowerCase().contains(q)) {
                results.add(item);
            }
        }
        adapter.submit(results);
    }
}
