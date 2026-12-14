package hcdc.mangarin.ipt101_hash_logo.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public final class AccountState {
    private AccountState() {}

    public static String uid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public static SharedPreferences preferences(Context context) {
        String uid = uid();
        return context.getSharedPreferences(
                uid == null ? "hash_guest" : "hash_user_" + uid, Context.MODE_PRIVATE);
    }
}
