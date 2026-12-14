package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;

import android.content.Context;
import android.widget.ProgressBar;

import androidx.core.content.ContextCompat;

public class GoalUi {

    public static void styleBar(Context context, ProgressBar bar,
                                int max, int progress, boolean done) {
        bar.setProgressDrawable(ContextCompat.getDrawable(context,
                done ? R.drawable.progress_goal_done : R.drawable.progress_goal));
        bar.setMax(max);
        bar.setProgress(progress);
    }

    public static String coinText(int coins) {
        return "+" + coins + (coins == 1 ? " coin" : " coins");
    }
}
