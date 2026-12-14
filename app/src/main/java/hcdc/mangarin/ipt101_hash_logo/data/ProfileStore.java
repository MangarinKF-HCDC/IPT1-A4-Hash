package hcdc.mangarin.ipt101_hash_logo.data;

import android.content.Context;
import android.content.SharedPreferences;

public class ProfileStore {

    private final SharedPreferences prefs;

    public ProfileStore(Context context) {
        prefs = AccountState.preferences(context);
    }

    public String getName() {
        return prefs.getString("user_name", AccountState.uid() == null ? "Guest" : "Reader");
    }

    public void setFallbackName(String name) {
        if (!prefs.contains("user_name")) setName(name);
    }

    public void setName(String name) {
        prefs.edit().putString("user_name", name).apply();
    }
}
