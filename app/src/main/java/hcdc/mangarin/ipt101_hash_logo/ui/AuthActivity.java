package hcdc.mangarin.ipt101_hash_logo.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;

import hcdc.mangarin.ipt101_hash_logo.R;
import hcdc.mangarin.ipt101_hash_logo.data.CloudProfile;
import hcdc.mangarin.ipt101_hash_logo.data.GoogleLogin;
import hcdc.mangarin.ipt101_hash_logo.data.ProfileStore;

public class AuthActivity extends AppCompatActivity {
    private static final int LOGIN = 0, REGISTER = 1, RESET = 2;
    private int mode = LOGIN;
    private boolean busy;
    private CancellationSignal googleRequest;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private EditText name, email, password, confirm;
    private ImageButton passwordEye, confirmEye;

    static void open(Activity from) {
        from.startActivity(new Intent(from, AuthActivity.class));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);
        View root = findViewById(R.id.auth_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        name = findViewById(R.id.auth_name);
        email = findViewById(R.id.auth_email);
        password = findViewById(R.id.auth_password);
        confirm = findViewById(R.id.auth_confirm);
        passwordEye = findViewById(R.id.auth_password_eye);
        confirmEye = findViewById(R.id.auth_confirm_eye);
        TextWatcher clearFormError = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                findViewById(R.id.auth_error).setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable value) {}
        };
        name.addTextChangedListener(clearFormError);
        email.addTextChangedListener(clearFormError);
        password.addTextChangedListener(clearFormError);
        confirm.addTextChangedListener(clearFormError);
        passwordEye.setOnClickListener(v -> setPasswordVisible(password, passwordEye, isMasked(password), false));
        confirmEye.setOnClickListener(v -> setPasswordVisible(confirm, confirmEye, isMasked(confirm), true));
        confirm.setOnEditorActionListener((v, action, event) -> {
            if (mode != REGISTER || action != EditorInfo.IME_ACTION_DONE) return false;
            submitForm();
            return true;
        });
        findViewById(R.id.auth_back).setOnClickListener(v -> goBack());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { goBack(); }
        });
        findViewById(R.id.auth_switch).setOnClickListener(v -> show(mode == LOGIN ? REGISTER : LOGIN));
        findViewById(R.id.auth_forgot_button).setOnClickListener(v -> show(RESET));
        findViewById(R.id.auth_submit).setOnClickListener(v -> submitForm());
        findViewById(R.id.auth_google).setOnClickListener(v -> google());
        password.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            submitForm();
            return true;
        });
        email.setOnEditorActionListener((v, action, event) -> {
            if (mode != RESET || action != EditorInfo.IME_ACTION_DONE) return false;
            submitForm();
            return true;
        });
        show(state == null ? LOGIN : state.getInt("mode", LOGIN));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("mode", mode);
    }

    private void show(int next) {
        if (mode != next) {
            password.setText("");
            confirm.setText("");
        }
        setPasswordVisible(password, passwordEye, false, false);
        setPasswordVisible(confirm, confirmEye, false, true);
        mode = next;
        boolean register = mode == REGISTER;
        boolean reset = mode == RESET;
        name.setVisibility(register ? View.VISIBLE : View.GONE);
        findViewById(R.id.auth_error).setVisibility(View.GONE);
        findViewById(R.id.auth_password_row).setVisibility(reset ? View.GONE : View.VISIBLE);
        findViewById(R.id.auth_confirm_row).setVisibility(register ? View.VISIBLE : View.GONE);
        password.setImeOptions(register ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);
        email.setImeOptions(reset ? EditorInfo.IME_ACTION_DONE : EditorInfo.IME_ACTION_NEXT);
        findViewById(R.id.auth_google).setVisibility(reset ? View.GONE : View.VISIBLE);
        findViewById(R.id.auth_forgot_button).setVisibility(mode == LOGIN ? View.VISIBLE : View.GONE);
        label(R.id.auth_title, reset ? R.string.auth_reset_title : register ? R.string.auth_register : R.string.auth_login);
        findViewById(R.id.auth_subtitle).setVisibility(reset ? View.VISIBLE : View.GONE);
        label(R.id.auth_submit, reset ? R.string.auth_send_reset : register ? R.string.auth_register : R.string.auth_login);
        label(R.id.auth_switch, mode == LOGIN ? R.string.auth_register : R.string.auth_back_to_login);
    }

    private boolean isMasked(EditText field) {
        return field.getTransformationMethod() instanceof PasswordTransformationMethod;
    }

    private void setPasswordVisible(EditText field, ImageButton eye, boolean visible, boolean confirmation) {
        int start = field.getSelectionStart(), end = field.getSelectionEnd();
        field.setTransformationMethod(visible ? null : PasswordTransformationMethod.getInstance());
        if (start >= 0 && end >= 0) field.setSelection(start, end);
        eye.setImageResource(visible ? R.drawable.ic_hash_eye_off : R.drawable.ic_hash_eye);
        eye.setContentDescription(getString(confirmation
                ? (visible ? R.string.auth_confirm_hide : R.string.auth_confirm_show)
                : (visible ? R.string.auth_password_hide : R.string.auth_password_show)));
    }

    private void label(int id, int text) {
        ((TextView) findViewById(id)).setText(text);
    }

    private void goBack() {
        if (busy) return;
        if (mode == LOGIN) finish();
        else show(LOGIN);
    }

    private void submitForm() {
        if (busy) return;
        final String address = email.getText().toString().trim();
        final String displayName = name.getText().toString().trim();
        if (mode == REGISTER && name.getText().toString().trim().isEmpty()) {
            showFormError(R.string.auth_name_error);
        } else if (mode == REGISTER && displayName.length() > CloudProfile.MAX_NAME_LENGTH) {
            showFormError("Use 80 characters or fewer for your name.");
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.getText().toString().trim()).matches()) {
            showFormError(R.string.auth_email_error);
        } else if (mode != RESET && password.length() == 0) {
            showFormError(R.string.auth_password_error);
        } else if (mode == REGISTER && confirm.length() == 0) {
            showFormError(R.string.auth_confirm_required);
        } else if (mode == REGISTER && !TextUtils.equals(password.getText(), confirm.getText())) {
            showFormError(R.string.auth_password_mismatch);
        } else if (mode == REGISTER && password.length() < 6) {
            showFormError("Use at least 6 characters for your password.");
        } else {
            findViewById(R.id.auth_error).setVisibility(View.GONE);
            setBusy(true);
            if (mode == RESET) {
                auth.sendPasswordResetEmail(address).addOnCompleteListener(task -> {
                    if (!active()) return;
                    setBusy(false);
                    if (task.isSuccessful() || authCode(task.getException()).equals("ERROR_USER_NOT_FOUND")) {
                        show(LOGIN);
                        Toast.makeText(this, "If this email has a password account, a reset link will be sent.",
                                Toast.LENGTH_LONG).show();
                    } else showFormError(authError(task.getException()));
                });
            } else if (mode == REGISTER) {
                completeSignIn(auth.createUserWithEmailAndPassword(address, password.getText().toString()), displayName);
            } else {
                completeSignIn(auth.signInWithEmailAndPassword(address, password.getText().toString()), null);
            }
        }
    }

    private void showFormError(int message) {
        TextView error = findViewById(R.id.auth_error);
        error.setText(message);
        error.setVisibility(View.VISIBLE);
    }

    private void showFormError(String message) {
        TextView error = findViewById(R.id.auth_error);
        error.setText(message);
        error.setVisibility(View.VISIBLE);
    }

    private void google() {
        if (busy) return;
        findViewById(R.id.auth_error).setVisibility(View.GONE);
        setBusy(true);
        googleRequest = new CancellationSignal();
        GoogleLogin.request(this, googleRequest, new GoogleLogin.Result() {
            @Override public void token(String idToken) {
                if (active()) completeSignIn(auth.signInWithCredential(
                        GoogleAuthProvider.getCredential(idToken, null)), null);
            }
            @Override public void end(String error) {
                if (!active()) return;
                setBusy(false);
                if (error != null) showFormError(error);
            }
        });
    }

    private void completeSignIn(Task<AuthResult> operation, String registrationName) {
        operation.addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult().getUser() == null) {
                if (active()) {
                    setBusy(false);
                    showFormError(authError(task.getException()));
                }
                return;
            }
            FirebaseUser user = task.getResult().getUser();
            if (registrationName != null) {
                new ProfileStore(this).setName(registrationName);
                user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(registrationName).build())
                        .addOnCompleteListener(ignored -> syncProfile(user, registrationName));
            } else syncProfile(user, null);
        });
    }

    private void syncProfile(FirebaseUser user, String registrationName) {
        CloudProfile.loadOrCreate(user, registrationName).addOnCompleteListener(task -> {
            FirebaseUser current = auth.getCurrentUser();
            if (current == null || !user.getUid().equals(current.getUid())) return;
            if (task.isSuccessful()) new ProfileStore(this).setName(task.getResult());
            else if (user.getDisplayName() != null && registrationName == null)
                new ProfileStore(this).setFallbackName(user.getDisplayName());
            if (active()) {
                if (!task.isSuccessful()) Toast.makeText(this,
                        "Signed in, but your profile couldn’t sync. Open Profile to retry.", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            }
        });
    }

    private boolean active() {
        return !isFinishing() && !isDestroyed();
    }

    private void setBusy(boolean value) {
        busy = value;
        int[] controls = {R.id.auth_submit, R.id.auth_google, R.id.auth_switch,
                R.id.auth_forgot_button, R.id.auth_back, R.id.auth_name,
                R.id.auth_email, R.id.auth_password, R.id.auth_confirm};
        for (int id : controls) findViewById(id).setEnabled(!value);
    }

    private static String authCode(Exception error) {
        return error instanceof FirebaseAuthException ? ((FirebaseAuthException) error).getErrorCode() : "";
    }

    private String authError(Exception error) {
        if (error instanceof FirebaseNetworkException) return "Check your internet connection and try again.";
        if (error instanceof FirebaseTooManyRequestsException) return "Too many tries. Wait a bit and try again.";
        switch (authCode(error)) {
            case "ERROR_WEAK_PASSWORD": return "Choose a stronger password.";
            case "ERROR_EMAIL_ALREADY_IN_USE":
            case "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL":
                return "Log in with the method you used to create this account.";
            case "ERROR_WRONG_PASSWORD":
            case "ERROR_USER_NOT_FOUND":
            case "ERROR_INVALID_CREDENTIAL":
            case "ERROR_INVALID_LOGIN_CREDENTIALS":
                return "That sign-in didn’t work. Check your details and try again.";
            case "ERROR_USER_DISABLED": return "This account has been disabled.";
            case "ERROR_OPERATION_NOT_ALLOWED": return "This sign-in method isn’t enabled yet.";
            default: return mode == RESET ? "Couldn’t send the reset link. Try again."
                    : "Couldn’t complete sign-in. Try again.";
        }
    }

    @Override protected void onDestroy() {
        if (googleRequest != null) googleRequest.cancel();
        super.onDestroy();
    }
}
