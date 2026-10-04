package hcdc.mangarin.ipt101_hash_logo;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class SavedStore {

    private static final String KEY = "saved_ids";
    private final SharedPreferences prefs;

    public SavedStore(Context context) {
        prefs = context.getSharedPreferences("hash_prefs", Context.MODE_PRIVATE);
    }

    public List<Integer> getIds() {
        List<Integer> ids = new ArrayList<>();
        String raw = prefs.getString(KEY, "");
        if (raw.isEmpty()) return ids;
        for (String s : raw.split(",")) {
            try {
                ids.add(Integer.parseInt(s.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }

    public boolean isSaved(int id) {
        return getIds().contains(id);
    }

    public boolean toggle(int id) {
        List<Integer> ids = getIds();
        boolean nowSaved;
        if (ids.contains(id)) {
            ids.remove(Integer.valueOf(id));
            nowSaved = false;
        } else {
            ids.add(0, id);
            nowSaved = true;
        }
        List<String> strList = new ArrayList<>();
        for (Integer num : ids) {
            strList.add(String.valueOf(num));
        }
        prefs.edit().putString(KEY, TextUtils.join(",", strList)).apply();
        return nowSaved;
    }
}
