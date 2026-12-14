package hcdc.mangarin.ipt101_hash_logo.data;

import android.content.Context;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.model.NewsItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class NewsRepository {
    private static final String CATALOG = "news/articles.json";
    private static List<NewsItem> articles;
    private static final Map<Integer, List<String>> COMMENTS = new HashMap<>();

    private NewsRepository() {}

    public static synchronized List<NewsItem> getAll(Context context) {
        if (articles == null) {
            articles = Collections.unmodifiableList(loadArticles(context));
        }
        return articles;
    }

    private static List<NewsItem> loadArticles(Context context) {
        try (InputStream input = context.getAssets().open(CATALOG);
             ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                bytes.write(buffer, 0, count);
            }
            JSONArray entries = new JSONArray(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            List<NewsItem> catalog = new ArrayList<>(entries.length());
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                catalog.add(new NewsItem(
                        entry.getInt("id"), entry.getString("title"), entry.getString("category"),
                        entry.getString("author"), entry.getString("source"), entry.getString("time"),
                        entry.getString("body"), coverResource(entry.optString("drawable")),
                        entry.optString("assetPath", null), entry.optString("link", "").trim()));
            }
            return catalog;
        } catch (IOException | JSONException error) {
            throw new IllegalStateException("Cannot load bundled news catalog: " + CATALOG, error);
        }
    }

    private static int coverResource(String name) throws JSONException {
        switch (name) {
            case "": return 0;
            case "kadayawan_festival_2026": return R.drawable.kadayawan_festival_2026;
            case "valorant_ewc_viewership": return R.drawable.valorant_ewc_viewership;
            default: throw new JSONException("Unknown bundled news cover: " + name);
        }
    }

    public static NewsItem getById(Context context, int newsId) {
        for (NewsItem item : getAll(context)) {
            if (item.id == newsId) return item;
        }
        return null;
    }

    public static List<String> getComments(int newsId) {
        List<String> list = COMMENTS.get(newsId);
        if (list == null) {
            list = new ArrayList<>();
            COMMENTS.put(newsId, list);
        }
        return list;
    }

    public static void addComment(int newsId, String text) {
        getComments(newsId).add(text);
    }
}
