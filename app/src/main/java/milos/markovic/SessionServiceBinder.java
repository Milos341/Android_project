//package milos.markovic;
//
//import android.os.RemoteException;
//
//public class SessionServiceBinder extends ISessionService.Stub{
//    @Override
//    public void startCheckingSessions() throws RemoteException {
//
//    }
//
//    @Override
//    public void stopCheckingSessions() throws RemoteException {
//
//    }
//}
package milos.markovic;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class SessionServiceBinder extends ISessionService.Stub {

    private final Context mContext;
    private SessionChecker mChecker;

    public SessionServiceBinder(Context context) {
        this.mContext = context.getApplicationContext();
    }

    @Override
    public void startCheckingSessions() throws RemoteException {
        if (mChecker == null) {
            mChecker = new SessionChecker();
            mChecker.start();
        }
    }

    @Override
    public void stopCheckingSessions() throws RemoteException {
        if (mChecker != null) {
            mChecker.stop();
            mChecker = null;
        }
    }


    private class SessionChecker implements Runnable {

        private Handler mHandler = null;
        private static final long PERIOD = 60_000L; // 1 minut
        private boolean mRun = true;

        public void start() {
            mHandler = new Handler(Looper.getMainLooper());
            mRun = true;
            mHandler.postDelayed(this, PERIOD);
        }

        public void stop() {
            if (mHandler != null) {
                mHandler.removeCallbacks(this);
            }
            mRun = false;
        }

        @Override
        public void run() {
            if (!mRun) return;

            try {
                DbHelper db = new DbHelper(mContext);
                List<Session> sessions = db.getAllSessions();
                long now = System.currentTimeMillis();

                for (Session s : sessions) {
                    long endMillis = s.getEndOfVotingMillis(); // koristi EndOfVotingTime
                    if (endMillis <= 0) continue;

                    long minutesLeft = (endMillis - now) / (1000 * 60);

                    Log.d("Binder(SessionChecker)",
                            "Session=" + s.getmName() +
                                    " end=" + s.getmEndOfVotingTime() +
                                    " minutesLeft=" + minutesLeft);

                    if (minutesLeft == 135) {
                        notifyExpiring(s);
                    }
                }
            } catch (Throwable t) {
                Log.e("Binder(SessionChecker)", "Greška pri proveri sesija", t);
            }


            mHandler.postDelayed(this, PERIOD);

        }

    }
    private void notifyExpiring(Session session) {
        final String channelId = "session_notifications";
        NotificationManager nm =
                (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    channelId, "Session Alerts", NotificationManager.IMPORTANCE_HIGH
            );
            nm.createNotificationChannel(ch);
        }

        //  Novi thread – dohvatamo sessionId sa servera
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    HttpHelper httpHelper = new HttpHelper();
                    JSONArray allSessions = httpHelper.getJSONArrayFromURL("http://10.198.71.165:8080/api/sessions");

                    if (allSessions != null) {
                        for (int i = 0; i < allSessions.length(); i++) {
                            JSONObject obj = allSessions.getJSONObject(i);
                            String nameFromServer = obj.optString("sessionName");
                            String dateFromServer = obj.optString("date"); // u ISO formatu, npr. 2025-09-28T10:00:00Z

                            // Normalizacija formata datuma – da bi se poredilo sa lokalnim s.getmDate()
                            String localDateOnly = DbHelper.normalizeDate(dateFromServer);

                            if (nameFromServer.equals(session.getmName())
                                    && localDateOnly.equals(session.getmDate())) {

                                String sessionId = obj.optString("_id");
                                String description = obj.optString("description");
                                String endTime = obj.optString("endOfVotingTime");

                                // Kada smo našli sesiju, kreiramo Intent i PendingIntent
                                Intent intent = new Intent(mContext, DecideActivity.class);
                                intent.putExtra("SESSION_ID", sessionId);
                                intent.putExtra("SESSION_NAME", nameFromServer);
                                intent.putExtra("SESSION_DATE", localDateOnly);
                                intent.putExtra("SESSION_DESCRIPTION", description);
                                intent.putExtra("SESSION_END", endTime);

                                int uniqueRequestCode = (session.getmName() + session.getmDate()).hashCode();

                                PendingIntent pi = PendingIntent.getActivity(
                                        mContext,
                                        uniqueRequestCode,
                                        intent,
                                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                                );

                                NotificationCompat.Builder nb = new NotificationCompat.Builder(mContext, channelId)
                                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                                        .setContentTitle("Session " + session.getmName())
                                        .setContentText("Session ističe za 15 minuta. Kliknite da glasate.")
                                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                                        .setContentIntent(pi)
                                        .setAutoCancel(true);

                                nm.notify(uniqueRequestCode, nb.build());
                                return; // prekidamo for petlju čim nađemo
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("SessionServiceBinder", "Greška pri dobavljanju sessionId: " + e.getMessage(), e);
                }
            }
        }).start();
    }


}


