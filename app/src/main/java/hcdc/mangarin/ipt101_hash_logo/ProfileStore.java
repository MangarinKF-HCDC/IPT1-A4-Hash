package hcdc.mangarin.ipt101_hash_logo;

import android.content.Context;
import android.content.SharedPreferences;

public class ProfileStore {

    private final SharedPreferences prefs;

    public ProfileStore(Context context) {
        prefs = context.getSharedPreferences("hash_prefs", Context.MODE_PRIVATE);
    }

    public String getName() {
        return prefs.getString("user_name", "User");
    }

    public void setName(String name) {
        prefs.edit().putString("user_name", name).apply();
    }
}
