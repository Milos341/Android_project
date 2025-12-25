package milos.markovic;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class StudentViewActivity extends AppCompatActivity implements View.OnClickListener, ServiceConnection {

    Button bt4; // profile
    Button bt5; // calendar
    String username;

    private ISessionService mService = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }


        username = getIntent().getStringExtra("username");

        bt4 = findViewById(R.id.bt4);
        bt5 = findViewById(R.id.bt5);

        bt4.setOnClickListener(this);
        bt5.setOnClickListener(this);

        Intent intent = new Intent(this, SessionService.class);
        if (!bindService(intent, this, Context.BIND_AUTO_CREATE)) {
            android.util.Log.d("StudentViewActivity", "Bind failed");
        } else {
            android.util.Log.d("StudentViewActivity", "Service bound");
        }

        loadFragment(ProfileFragment.newInstance(username));
        highlightButton(bt4);
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.bt4){
            loadFragment(ProfileFragment.newInstance(username));
            highlightButton(bt4);
        }else if(v.getId() == R.id.bt5){
            loadFragment(new CalendarFragment());
            highlightButton(bt5);
        }
    }

    private void highlightButton(Button activeButton) {
        bt4.setBackgroundColor(ContextCompat.getColor(this, R.color.greenlight));
        bt5.setBackgroundColor(ContextCompat.getColor(this, R.color.greenlight));
        activeButton.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.frameLayoutASV, fragment);
        transaction.commit();
    }

    @Override
    protected void onDestroy() {
//        super.onDestroy();
//        if (mService != null) {
//            try {
//                mService.stopCheckingSessions();
//                android.util.Log.d("StudentViewActivity", "Session checking stopped");
//            } catch (RemoteException e) {
//                e.printStackTrace();
//            }
//        }
//        unbindService(this); // raskidamo vezu
        super.onDestroy();
        unbindService(this);
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mService = ISessionService.Stub.asInterface(service);
        try {
            //  pokreće proveru sesija kada se poveže
            mService.startCheckingSessions();
            Log.d("StudentViewActivity", "Session checking started");
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        mService = null;
        Log.d("StudentViewActivity", "Service disconnected");
    }
}
