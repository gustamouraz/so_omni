package br.com.soomni.dashwheelinstaller;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

public final class MainActivity extends Activity {
    static final String SOURCE_URL = "https://github.com/deviloufr-ai/Dashwheel/releases/download/v1.0.992/Dashwheel-1.0.992.apk";
    static final String EXPECTED_SHA256 = "6c3ece5e20f4e615f315dc087851e391d193e50df52a1ad8f5ad193b37cf1051";
    static final long EXPECTED_BYTES = 48879837L;

    private Button installButton;
    private TextView status;
    private SharedPreferences preferences;
    private SharedPreferences.OnSharedPreferenceChangeListener resultListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int space = Math.round(getResources().getDisplayMetrics().density * 24);
        column.setPadding(space, space, space, space);
        scroll.addView(column);

        TextView title = new TextView(this);
        title.setText("Instalar Dashwheel");
        title.setTextSize(28);
        column.addView(title);

        TextView description = new TextView(this);
        description.setText("Baixa o APK original 1.0.992 do GitHub do autor, confere o SHA-256 e abre o instalador do Android. Este aplicativo não contém nem modifica o Dashwheel.");
        description.setTextSize(18);
        description.setPadding(0, space / 2, 0, space / 2);
        column.addView(description);

        TextView android = new TextView(this);
        android.setText("Android detectado: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        android.setTextSize(18);
        column.addView(android);

        installButton = new Button(this);
        installButton.setText("Baixar e instalar Dashwheel");
        installButton.setOnClickListener(v -> begin());
        column.addView(installButton);

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextIsSelectable(true);
        status.setPadding(0, space / 2, 0, 0);
        column.addView(status);

        setContentView(scroll);
        preferences = getSharedPreferences("install", MODE_PRIVATE);
        resultListener = (values, key) -> {
            if ("result".equals(key)) runOnUiThread(this::refreshResult);
        };
        preferences.registerOnSharedPreferenceChangeListener(resultListener);
        refreshResult();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (status != null) refreshResult();
    }

    private void refreshResult() {
        String saved = preferences.getString("result", "Pronto para baixar. É necessária conexão com a internet.");
        status.setText(saved);
    }

    @Override
    protected void onDestroy() {
        preferences.unregisterOnSharedPreferenceChangeListener(resultListener);
        super.onDestroy();
    }

    private void showStatus(String message) {
        runOnUiThread(() -> status.setText(message));
    }

    private void begin() {
        if (Build.VERSION.SDK_INT < 28) {
            showStatus("Dashwheel exige Android 9 (API 28) ou superior. Esta central informa API " + Build.VERSION.SDK_INT + ".");
            return;
        }
        if (!getPackageManager().canRequestPackageInstalls()) {
            showStatus("Autorize este instalador a instalar aplicativos e toque no botão novamente.");
            Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName()));
            try {
                startActivity(settings);
            } catch (ActivityNotFoundException error) {
                showStatus("Abra as configurações do Android e permita instalar aplicativos por 'Instalar Dashwheel'.");
            }
            return;
        }
        installButton.setEnabled(false);
        showStatus("Baixando APK oficial...");
        new Thread(this::downloadAndInstall, "dashwheel-download").start();
    }

    private void downloadAndInstall() {
        PackageInstaller installer = getPackageManager().getPackageInstaller();
        PackageInstaller.Session session = null;
        HttpURLConnection connection = null;
        boolean committed = false;
        try {
            connection = (HttpURLConnection) new URL(SOURCE_URL).openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setInstanceFollowRedirects(true);
            int response = connection.getResponseCode();
            if (response != 200) throw new IllegalStateException("Download HTTP " + response);

            PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                    PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            params.setAppPackageName("com.openauto.dash");
            params.setSize(EXPECTED_BYTES);
            int sessionId = installer.createSession(params);
            session = installer.openSession(sessionId);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long total = 0;
            try (InputStream input = connection.getInputStream();
                 OutputStream output = session.openWrite("base.apk", 0, EXPECTED_BYTES)) {
                byte[] buffer = new byte[64 * 1024];
                int count;
                int lastPercent = -1;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > EXPECTED_BYTES) throw new IllegalStateException("Arquivo maior que o Release oficial.");
                    digest.update(buffer, 0, count);
                    output.write(buffer, 0, count);
                    int percent = (int) (total * 100 / EXPECTED_BYTES);
                    if (percent >= lastPercent + 5) {
                        lastPercent = percent;
                        showStatus("Baixando APK oficial: " + percent + "%");
                    }
                }
                session.fsync(output);
            }
            if (total != EXPECTED_BYTES) throw new IllegalStateException("Download incompleto: " + total + " de " + EXPECTED_BYTES + " bytes.");
            if (!EXPECTED_SHA256.equals(hex(digest.digest()))) throw new IllegalStateException("Hash SHA-256 diferente do Release oficial.");

            Intent callback = new Intent(this, InstallResultReceiver.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent pending = PendingIntent.getBroadcast(this, sessionId, callback, flags);
            showStatus("APK verificado. Aguardando confirmação do Android...");
            session.commit(pending.getIntentSender());
            committed = true;
        } catch (Exception error) {
            showStatus("Falha: " + error.getClass().getSimpleName() + ": " + error.getMessage());
        } finally {
            if (session != null) {
                if (!committed) session.abandon();
                session.close();
            }
            if (connection != null) connection.disconnect();
            runOnUiThread(() -> installButton.setEnabled(true));
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) result.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return result.toString();
    }
}
