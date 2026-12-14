package hcdc.mangarin.ipt101_hash_logo.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;

final class GuestPrompt {
    private GuestPrompt() {}

    static void show(Activity host) {
        if (host.isFinishing()) return;
        InputMethodManager keyboard = host.getSystemService(InputMethodManager.class);
        if (keyboard != null && host.getCurrentFocus() != null) {
            keyboard.hideSoftInputFromWindow(host.getCurrentFocus().getWindowToken(), 0);
        }

        Dialog dialog = new Dialog(host);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(hcdc.mangarin.ipt101_hash_logo.R.layout.dialog_hash_guest);
        dialog.findViewById(hcdc.mangarin.ipt101_hash_logo.R.id.guest_dialog_cancel)
                .setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(hcdc.mangarin.ipt101_hash_logo.R.id.guest_dialog_login)
                .setOnClickListener(v -> {
                    dialog.dismiss();
                    AuthActivity.open(host);
                });
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.45f);
        }
        dialog.show();
        if (window != null) {
            float density = host.getResources().getDisplayMetrics().density;
            int usable = Math.round((host.getResources().getConfiguration().screenWidthDp - 40) * density);
            window.setLayout(Math.min(usable, Math.round(360 * density)), WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}
