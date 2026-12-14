package hcdc.mangarin.ipt101_hash_logo.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

public final class ArticleActivityStore {
    public enum Kind {
        LIKES("likes"), SAVES("savedArticles");
        private final String collection;
        Kind(String collection) { this.collection = collection; }
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference collection(String uid, Kind kind) {
        return db.collection("users").document(uid).collection(kind.collection);
    }

    public DocumentReference state(String uid, Kind kind, int articleId) {
        return collection(uid, kind).document(String.valueOf(articleId));
    }

    public Query savedArticles(String uid) {
        return collection(uid, Kind.SAVES).orderBy("createdAt", Query.Direction.DESCENDING).limit(16);
    }

    public Task<Boolean> toggle(String uid, Kind kind, int articleId) {
        DocumentReference ref = state(uid, kind, articleId);
        return db.runTransaction(transaction -> {
            if (transaction.get(ref).exists()) {
                transaction.delete(ref);
                return false;
            }
            Map<String, Object> activity = new HashMap<>();
            activity.put("createdAt", FieldValue.serverTimestamp());
            transaction.set(ref, activity);
            return true;
        });
    }
}
