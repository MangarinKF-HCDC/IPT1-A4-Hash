package hcdc.mangarin.ipt101_hash_logo.data;

import android.app.Activity;
import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import hcdc.mangarin.ipt101_hash_logo.R;

public final class GoogleLogin {
    private GoogleLogin() {}

    public interface Result {
        void token(String idToken);
        void end(String error);
    }

    public static void request(Activity activity, CancellationSignal signal, Result result) {
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(new GetSignInWithGoogleOption.Builder(
                        activity.getString(R.string.default_web_client_id)).build())
                .build();
        CredentialManager.create(activity).getCredentialAsync(activity, request, signal,
                ContextCompat.getMainExecutor(activity), new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
            @Override public void onResult(GetCredentialResponse response) {
                Credential credential = response.getCredential();
                if (!(credential instanceof CustomCredential)
                        || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
                    result.end("Google didn’t return a sign-in credential.");
                    return;
                }
                String token;
                try {
                    token = GoogleIdTokenCredential.createFrom(credential.getData()).getIdToken();
                } catch (Exception ex) {
                    result.end("Google sign-in couldn’t be completed. Try again.");
                    return;
                }
                result.token(token);
            }

            @Override public void onError(@NonNull GetCredentialException ex) {
                if (ex instanceof GetCredentialCancellationException) result.end(null);
                else if (ex instanceof NoCredentialException) result.end("No Google account is available on this device.");
                else result.end("Google sign-in isn’t available right now. Try again or log in with email.");
            }
        });
    }

    public static void clear(Activity activity) {
        CredentialManager.create(activity).clearCredentialStateAsync(new ClearCredentialStateRequest(),
                null, ContextCompat.getMainExecutor(activity), new CredentialManagerCallback<Void, ClearCredentialException>() {
            @Override public void onResult(Void ignored) {}
            @Override public void onError(@NonNull ClearCredentialException ignored) {}
        });
    }
}
