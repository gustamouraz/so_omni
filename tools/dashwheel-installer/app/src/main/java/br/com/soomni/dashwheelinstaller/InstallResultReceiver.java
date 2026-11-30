package br.com.soomni.dashwheelinstaller;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

public final class InstallResultReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent result) {
        int status = result.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirmation = result.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirmation != null) {
                confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(confirmation);
            } else {
                save(context, "O Android pediu confirmação, mas não forneceu a janela de instalação.");
            }
            return;
        }
        String detail = result.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
        String message = status == PackageInstaller.STATUS_SUCCESS
                ? "Dashwheel instalado. Abra o aplicativo na central."
                : "Instalação recusada pelo Android. Código " + status + ". " + (detail == null ? "Sem detalhes." : detail);
        save(context, message);
    }

    private static void save(Context context, String message) {
        context.getSharedPreferences("install", Context.MODE_PRIVATE)
                .edit().putString("result", message).apply();
    }
}
