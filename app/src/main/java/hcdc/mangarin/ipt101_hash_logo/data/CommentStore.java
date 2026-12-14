package hcdc.mangarin.ipt101_hash_logo.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public final class CommentStore {
    private final SharedPreferences preferences;

    public CommentStore(Context context) {
        preferences = AccountState.preferences(context);
    }

    public List<String> get(int articleId) {
        List<String> result = new ArrayList<>();
        try {
            JSONArray values = new JSONArray(preferences.getString(key(articleId), "[]"));
            for (int i = 0; i < values.length(); i++) result.add(values.getString(i));
        } catch (JSONException ignored) {
            // A malformed local record should not stop readers from opening an article.
        }
        return result;
    }

    public void add(int articleId, String text) {
        List<String> values = get(articleId);
        values.add(text);
        preferences.edit().putString(key(articleId), new JSONArray(values).toString()).apply();
    }

    private static String key(int articleId) {
        return "comments_" + articleId;
    }
}
