package hcdc.mangarin.ipt101_hash_logo;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GoalStore {

    private static final String PREFS = "hash_prefs";
    private final SharedPreferences prefs;

    public GoalStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        resetIfNewDay();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private void resetIfNewDay() {
        if (!today().equals(prefs.getString("goal_date", ""))) {
            prefs.edit()
                    .putString("goal_date", today())
                    .putStringSet("read_ids", new HashSet<>())
                    .putStringSet("share_ids", new HashSet<>())
                    .putStringSet("like_ids", new HashSet<>())
                    .putStringSet("claimed", new HashSet<>())
                    .apply();
        }
    }

    public int getCoins() {
        return prefs.getInt("coins_total", 0);
    }

    public boolean spendCoins(int amount) {
        int coins = getCoins();
        if (coins < amount) return false;
        prefs.edit().putInt("coins_total", coins - amount).apply();
        return true;
    }

    public boolean isPremium() {
        return prefs.getBoolean("premium_owned", false);
    }

    public void setPremium(boolean owned) {
        prefs.edit().putBoolean("premium_owned", owned).apply();
    }

    public int count(Goal.Type type) {
        String key;
        switch (type) {
            case READ:
                key = "read_ids";
                break;
            case SHARE:
                key = "share_ids";
                break;
            default:
                key = "like_ids";
                break;
        }
        return prefs.getStringSet(key, new HashSet<>()).size();
    }

    public int progress(Goal goal) {
        return Math.min(count(goal.type), goal.target);
    }

    public boolean isDone(Goal goal) {
        return count(goal.type) >= goal.target;
    }

    public int doneCount() {
        int done = 0;
        for (Goal g : Goal.ALL) {
            if (isDone(g)) done++;
        }
        return done;
    }

    public Goal nextOpen(Goal.Type type) {
        for (Goal g : Goal.ALL) {
            if (g.type == type && !isDone(g)) return g;
        }
        return null;
    }

    public List<Goal> addRead(int newsId) {
        return add("read_ids", newsId);
    }

    public List<Goal> addShare(int newsId) {
        return add("share_ids", newsId);
    }

    public List<Goal> addLike(int newsId) {
        return add("like_ids", newsId);
    }

    private List<Goal> add(String key, int newsId) {
        List<Goal> completed = new ArrayList<>();
        Set<String> ids = new HashSet<>(prefs.getStringSet(key, new HashSet<>()));
        if (!ids.add(String.valueOf(newsId))) return completed;
        prefs.edit().putStringSet(key, ids).apply();

        Set<String> claimed = new HashSet<>(prefs.getStringSet("claimed", new HashSet<>()));
        int coins = getCoins();
        for (Goal g : Goal.ALL) {
            if (!claimed.contains(g.id) && isDone(g)) {
                claimed.add(g.id);
                coins += g.coins;
                completed.add(g);
            }
        }
        prefs.edit()
                .putStringSet("claimed", claimed)
                .putInt("coins_total", coins)
                .apply();
        return completed;
    }
}
