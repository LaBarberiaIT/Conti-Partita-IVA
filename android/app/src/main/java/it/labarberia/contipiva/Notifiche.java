package it.labarberia.contipiva;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Notifiche programmate: la pagina passa l'elenco delle scadenze (id, quando, titolo, testo),
 * qui vengono salvate e affidate ad AlarmManager. Dopo un riavvio del telefono o un
 * aggiornamento dell'app vengono riprogrammate.
 */
public class Notifiche extends BroadcastReceiver {

    static final String CANALE = "scadenze";
    private static final String PREF = "notifiche";

    /** Salva l'elenco e programma gli avvisi, togliendo quelli vecchi. */
    static void salvaEProgramma(Context c, String json) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        cancellaTutte(c, p.getString("elenco", "[]"));
        p.edit().putString("elenco", json == null ? "[]" : json).apply();
        programma(c);
    }

    static void programma(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long ora = System.currentTimeMillis();
        try {
            JSONArray a = new JSONArray(p.getString("elenco", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                long quando = o.optLong("at", 0);
                if (quando <= ora) continue;
                PendingIntent pi = avviso(c, o.optInt("id", i + 1), o.optString("title"), o.optString("text"), PendingIntent.FLAG_UPDATE_CURRENT);
                if (pi != null) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi);
            }
        } catch (Exception ignored) {
        }
    }

    private static void cancellaTutte(Context c, String json) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            JSONArray a = new JSONArray(json);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                PendingIntent pi = avviso(c, o.optInt("id", i + 1), "", "", PendingIntent.FLAG_NO_CREATE);
                if (pi != null) {
                    am.cancel(pi);
                    pi.cancel();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static PendingIntent avviso(Context c, int id, String titolo, String testo, int flag) {
        Intent i = new Intent(c, Notifiche.class);
        i.setAction("it.labarberia.contipiva.AVVISO");
        i.putExtra("id", id);
        i.putExtra("titolo", titolo);
        i.putExtra("testo", testo);
        return PendingIntent.getBroadcast(c, id, i, flag | PendingIntent.FLAG_IMMUTABLE);
    }

    static void creaCanale(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null || nm.getNotificationChannel(CANALE) != null) return;
        NotificationChannel ch = new NotificationChannel(CANALE, "Scadenze e promemoria", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("Pagamenti F24, dichiarazione e backup");
        nm.createNotificationChannel(ch);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onReceive(Context c, Intent intent) {
        String azione = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(azione) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(azione)) {
            programma(c);
            return;
        }
        creaCanale(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent apri = new Intent(c, MainActivity.class);
        apri.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tocco = PendingIntent.getActivity(c, 0, apri, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String testo = intent.getStringExtra("testo");
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CANALE) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_notifica)
                .setContentTitle(intent.getStringExtra("titolo"))
                .setContentText(testo)
                .setStyle(new Notification.BigTextStyle().bigText(testo))
                .setAutoCancel(true)
                .setContentIntent(tocco);
        try {
            nm.notify(intent.getIntExtra("id", 1), b.build());
        } catch (SecurityException ignored) {
            // permesso notifiche negato dall'utente
        }
    }
}
