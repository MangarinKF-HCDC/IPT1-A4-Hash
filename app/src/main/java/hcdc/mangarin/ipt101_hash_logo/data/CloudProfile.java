package hcdc.mangarin.ipt101_hash_logo.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public final class CloudProfile {
    private CloudProfile() {}

    public static final int MAX_NAME_LENGTH = 80;

    public static Task<String> loadOrCreate(FirebaseUser user, String preferredName) {
        return transact(user, preferredName, null);
    }

    public static Task<String> changeName(FirebaseUser user, String name) {
        return transact(user, name, name);
    }

    private static Task<String> transact(FirebaseUser user, String preferredName, String newName) {
        String candidate = preferredName == null ? "" : preferredName.trim();
        if (candidate.isEmpty()) candidate = user.getDisplayName() == null ? "" : user.getDisplayName().trim();
        final String seed = candidate.isEmpty() ? "Reader"
                : candidate.substring(0, Math.min(candidate.length(), MAX_NAME_LENGTH));
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference ref = db.collection("users").document(user.getUid());
        return db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(ref);
            if (!snapshot.exists()) {
                Map<String, Object> fields = new HashMap<>();
                fields.put("displayName", seed);
                fields.put("createdAt", FieldValue.serverTimestamp());
                transaction.set(ref, fields);
                return seed;
            }
            if (newName != null) {
                transaction.update(ref, "displayName", newName);
                return newName;
            }
            String saved = snapshot.getString("displayName");
            return saved == null || saved.trim().isEmpty() ? seed : saved;
        });
    }
}
