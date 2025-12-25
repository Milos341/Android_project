//package milos.markovic;
//
//import android.app.Service;
//import android.content.Intent;
//import android.os.IBinder;
//
//public class SessionService extends Service {
//    public SessionService() {
//    }
//
//    @Override
//    public IBinder onBind(Intent intent) {
//        TOD: Return the communication channel to the service.
//        throw new UnsupportedOperationException("Not yet implemented");
//    }
//}
package milos.markovic;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class SessionService extends Service {

    private SessionServiceBinder binder = null;

    public SessionService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        if (binder == null) {
            binder = new SessionServiceBinder(this);
        }
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        if (binder != null) {
            try {
                binder.stopCheckingSessions(); // zaustavi proveru kada se unbind-uje
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return super.onUnbind(intent);
    }
}
