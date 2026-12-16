package com.aap.temproot;

import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

/** Receives the pairing code typed directly in the notification. */
public class PairReplyReceiver extends BroadcastReceiver {
    static final String ACTION_PAIR_CODE = "com.aap.temproot.magic9.ACTION_PAIR_CODE";

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (!ACTION_PAIR_CODE.equals(intent.getAction())) return;
        Bundle results = RemoteInput.getResultsFromIntent(intent);
        final String code = results == null ? "" : results.getString(PairNotifier.KEY_CODE, "");
        PairNotifier.cancelPairing(context);

        final SharedPreferences sp =
                context.getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        final String host = sp.getString("adb_host", "127.0.0.1");
        int parsedPort = -1;
        try { parsedPort = Integer.parseInt(sp.getString("adb_pair_port", "")); }
        catch (Throwable ignored) {}
        final int port = parsedPort;
        final PendingResult pending = goAsync();

        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    if (code == null || code.trim().length() != 6 || port <= 0) {
                        err = "配对码或配对端口无效";
                    } else {
                        LocalAdb.init(context);
                        ok = LocalAdb.pair(host, port, code.trim());
                        if (!ok) err = "ADB 未接受配对";
                    }
                } catch (Throwable t) {
                    err = t.toString();
                }
                sp.edit()
                        .putBoolean("pair_result_ok", ok)
                        .putString("pair_result_error", err)
                        .putLong("pair_result_time", System.currentTimeMillis())
                        .apply();
                PairNotifier.postResult(context, ok, err);
                pending.finish();
            }
        }).start();
    }
}
