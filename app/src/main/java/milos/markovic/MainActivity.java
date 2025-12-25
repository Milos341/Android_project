
package milos.markovic;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    Button bt1;     // login
    Button bt2;     // register

    EditText et1;   // username
    EditText et2;   // password
    DbHelper dbHelper;
    HttpHelper httpHelper;
    private static final String BASE_URL = "http://10.198.71.165:8080/api/sessions";
    public static ArrayList<JSONObject> sessionList = new ArrayList<>();
    // cuvam JSON objekte sesija iz server odgovora

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bt1 = findViewById(R.id.bt1);
        bt2 = findViewById(R.id.bt2);
        et1 = findViewById(R.id.et1);
        et2 = findViewById(R.id.et2);

        bt1.setOnClickListener(this);
        bt2.setOnClickListener(this);

        dbHelper = new DbHelper(this);
        //dbHelper.clearAllData();
        httpHelper = new HttpHelper();
    }

    @Override
    public void onClick(View v) {

        if(v.getId() == R.id.bt1){
            String username = et1.getText().toString().trim();
            String password = et2.getText().toString().trim();

            if (username.isEmpty()) {
                et1.setError("Enter username");
                return;
            }
            if (password.isEmpty()) {
                et2.setError("Enter password");
                return;
            }




            User user = dbHelper.loginUser(username, password);


            if(user == null){
                Toast.makeText(this, "Wrong username or password. Please try again",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // dohvatimo sesije odmah nakon logovanja
            // najnoviji podaci odmah
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Log.d("MainActivity", "Sending GET request to " + BASE_URL);
                        JSONArray sessions = httpHelper.getJSONArrayFromURL(BASE_URL);
                        //Log.d("MainActivity", "Raw response: " + sessions.toString());
                        if (sessions == null) {
                            Log.e("MainActivity", "sessions == null (no response or parse error)");
                        } else {
                            Log.d("MainActivity", "Raw JSON: " + sessions.toString());
                        }


                        sessionList.clear(); // ciscenje stare liste
                        if (sessions == null || sessions.length() == 0) {
                            Log.e("MainActivity", "No sessions available from server");
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(MainActivity.this, "No sessions available!", Toast.LENGTH_LONG).show();
                                }
                            });
                        }else {
                            Log.d("MainActivity", "Received " + sessions.length() + " sessions");
                            for (int i = 0; i < sessions.length(); i++) {
                                sessionList.add(sessions.getJSONObject(i)); // cuvanje sesije u memoriji
                            }
                        }

                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        boolean transactionStarted = false;

                        try {
                            if (db.isOpen()) {
                                db.beginTransaction();
                                transactionStarted = true;
                            } else {
                                Log.e("MainActivity", "Database is not open, cannot begin transaction");
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(MainActivity.this, "Database error: not open", Toast.LENGTH_LONG).show();
                                    }
                                });
                                return;
                            }

                            // brisanje starih sesija
                            db.delete(DbHelper.TABLE_NAME_S, null, null);
                            Log.d("MainActivity", "Cleared old sessions from database");

                            // Parsiraj JSON i sačuvaj u SQLite
                            for (int i = 0; i < sessions.length(); i++) {
                                JSONObject session = sessions.getJSONObject(i);
                                String date = DbHelper.normalizeDate(session.getString("date"));
                                String endOfVotingTime = DbHelper.normalizeDateTime(session.getString("endOfVotingTime"));
                                String sessionName = session.getString("sessionName");
                                String description = session.getString("description");

                                //  da li sesija vec postoji
                                if (!dbHelper.sessionExists(date, sessionName)) {
                                    dbHelper.addSession(date, sessionName, description, endOfVotingTime);
                                    Log.d("MainActivity", "Inserted session: " + sessionName + ", date: " + date);
                                    dbHelper.initVotesForSession(sessionName, date);
                                    Log.d("MainActivity", "Initialized votes for session: " + sessionName + ", date: " + date);
                                } else {
                                    Log.d("MainActivity", "Session already exists: " + sessionName + ", date: " + date);
                                }
                            }
                            db.setTransactionSuccessful();
                            Log.d("MainActivity", "Database transaction successful");
                        }catch (Exception e){
                            Log.e("MainActivity", "Error saving to database: " + e.getMessage());
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(MainActivity.this, "Failed to save sessions!", Toast.LENGTH_LONG).show();
                                }
                            });
                            return;
                        }finally {
                            if (transactionStarted && db.isOpen()) {
                                db.endTransaction();
                                Log.d("MainActivity", "Transaction ended");
                            }
                        }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, "Hello user: " + user.getmName() + " " + user.getmSurname(), Toast.LENGTH_SHORT).show();
                                if (user.getmRole().equalsIgnoreCase("admin")) {
                                    Intent i2 = new Intent(MainActivity.this, AdminActivity.class);
                                    i2.putExtra("username", username);
                                    startActivity(i2);
                                } else {
                                    Intent i1 = new Intent(MainActivity.this, StudentViewActivity.class);
                                    i1.putExtra("username", username);
                                    startActivity(i1);
                                }
                                //finish();
                            }
                        });
                    }catch (IOException | org.json.JSONException e){
                        Log.e("MainActivity", "Error fetching sessions: " + e.getMessage());
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this,
                                        "Failed to fetch sessions!", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                }
            }).start();

        }else if(v.getId() == R.id.bt2){
            Intent i3 = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(i3);
        }
    }
}