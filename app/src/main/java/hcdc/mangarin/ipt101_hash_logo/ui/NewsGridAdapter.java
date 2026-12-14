package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class NewsGridAdapter extends RecyclerView.Adapter<NewsGridAdapter.Holder> {

    public interface OnNewsClick {
        void onClick(NewsItem item);
    }

    private final List<NewsItem> items = new ArrayList<>();
    private final OnNewsClick listener;

    public NewsGridAdapter(OnNewsClick listener) {
        this.listener = listener;
    }

    public void submit(List<NewsItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_news_card, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        NewsItem item = items.get(position);
        if (item.imageRes != 0) {
            h.image.setImageResource(item.imageRes);
        } else if (item.assetPath != null && !item.assetPath.isEmpty()) {
            try (InputStream is = h.itemView.getContext().getAssets().open(item.assetPath)) {
                Drawable d = Drawable.createFromStream(is, null);
                h.image.setImageDrawable(d);
            } catch (IOException e) {
                h.image.setImageResource(R.drawable.bg_gradient);
            }
        } else {
            h.image.setImageResource(R.drawable.bg_gradient);
        }

        h.category.setText(item.category.toUpperCase());
        h.title.setText(item.title);
        h.itemView.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView category;
        final TextView title;

        Holder(View v) {
            super(v);
            image = v.findViewById(R.id.cardImage);
            category = v.findViewById(R.id.cardCategory);
            title = v.findViewById(R.id.cardTitle);
        }
    }
}
