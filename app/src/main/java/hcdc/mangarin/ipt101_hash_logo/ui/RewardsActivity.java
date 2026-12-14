package hcdc.mangarin.ipt101_hash_logo.ui;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.GoalStore;
import hcdc.mangarin.ipt101_hash_logo.model.Goal;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RewardsActivity extends BaseActivity {

    private static final int PREMIUM_COST = 10;

    @Override
    protected int getTabIndex() {
        return 2;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rewards);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rewards_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setupNav();
        setupIndicator(2);
        animatePageContent();

        findViewById(R.id.superButtonRedeem).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                redeemPremium();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        GoalStore store = new GoalStore(this);

        ((TextView) findViewById(R.id.coinCount)).setText(String.valueOf(store.getCoins()));

        Button redeem = findViewById(R.id.superButtonRedeem);
        TextView info = findViewById(R.id.premiumInfo);
        if (store.isPremium()) {
            redeem.setText("Owned");
            redeem.setEnabled(false);
            redeem.setAlpha(0.6f);
            info.setText("Premium badge unlocked. It shows beside your name on Profile.");
        } else {
            redeem.setText("Redeem");
            redeem.setEnabled(true);
            redeem.setAlpha(1f);
            info.setText("Premium badge costs " + PREMIUM_COST + " coins");
        }

        ((TextView) findViewById(R.id.goalsDone)).setText(
                store.doneCount() + " of " + Goal.ALL.size() + " done");

        LinearLayout list = findViewById(R.id.goalList);
        list.removeAllViews();
        for (Goal goal : Goal.ALL) {
            View row = getLayoutInflater().inflate(R.layout.item_goal_row, list, false);
            boolean done = store.isDone(goal);
            int progress = store.progress(goal);

            ((TextView) row.findViewById(R.id.goalTitle)).setText(goal.title);
            ((TextView) row.findViewById(R.id.goalCount)).setText(progress + "/" + goal.target);
            ((TextView) row.findViewById(R.id.goalReward)).setText(
                    done ? "Done, " + GoalUi.coinText(goal.coins) + " earned"
                         : "Reward: " + GoalUi.coinText(goal.coins));
            GoalUi.styleBar(this, row.findViewById(R.id.goalBar), goal.target, progress, done);
            list.addView(row);
        }
    }

    private void redeemPremium() {
        GoalStore store = new GoalStore(this);
        if (store.isPremium()) {
            Toast.makeText(this, "You already own the Premium badge", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!store.spendCoins(PREMIUM_COST)) {
            Toast.makeText(this, "You need " + PREMIUM_COST + " coins", Toast.LENGTH_SHORT).show();
            return;
        }
        store.setPremium(true);
        Toast.makeText(this, "Premium badge unlocked", Toast.LENGTH_SHORT).show();
        refresh();
    }
}
