package hcdc.mangarin.ipt101_hash_logo.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

public final class ArticleComments {
    public static final int RECENT_LIMIT = 50;
    public static final int MAX_LENGTH = 1000;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference comments;
    private final String articleId;

    public ArticleComments(int articleId) {
        this.articleId = String.valueOf(articleId);
        comments = db.collection("articles").document(this.articleId).collection("comments");
    }

    public Query recent() {
        return comments.orderBy("createdAt", Query.Direction.DESCENDING).limit(RECENT_LIMIT);
    }

    public Task<Void> post(String uid, String message) {
        DocumentReference profile = db.collection("users").document(uid);
        DocumentReference comment = comments.document();
        return db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(profile);
            String name = snapshot.getString("displayName");
            if (name == null || name.trim().isEmpty()) {
                throw new FirebaseFirestoreException("Profile not ready",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> fields = new HashMap<>();
            fields.put("authorUid", uid);
            fields.put("authorName", name);
            fields.put("body", message);
            fields.put("createdAt", FieldValue.serverTimestamp());
            transaction.set(comment, fields);
            Map<String, Object> link = new HashMap<>();
            link.put("articleId", articleId);
            link.put("createdAt", FieldValue.serverTimestamp());
            transaction.set(commentLink(uid, comment.getId()), link);
            return null;
        });
    }

    public Task<Void> edit(String id, String message) {
        return comments.document(id).update("body", message, "editedAt", FieldValue.serverTimestamp());
    }

    public Task<Void> delete(String uid, String id) {
        return db.batch().delete(comments.document(id)).delete(commentLink(uid, id)).commit();
    }

    private DocumentReference commentLink(String uid, String id) {
        return db.collection("users").document(uid).collection("comments").document(id);
    }
}
