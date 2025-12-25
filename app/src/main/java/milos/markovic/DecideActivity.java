
package milos.markovic;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class DecideActivity extends AppCompatActivity implements View.OnClickListener {

    Button bt6;     // YES
    Button bt7;     // NO
    Button bt8;     // ABSTAIN

    TextView sessionName;
    TextView description;
    TextView date;
    TextView timeLeftToVote;
    DbHelper dbHelper;
    HttpHelper httpHelper;
    private String sessionId;   // za GET
    private String sessionDate;
    private static final String BASE_URL = "http://10.198.71.165:8080/api/votes?sessionId=";
    private static final String VOTE_URL = "http://10.198.71.165:8080/api/results/vote";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_decide);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //String selectedDate = getIntent().getStringExtra("selectedDate");

        sessionName = findViewById(R.id.tv1);
        description = findViewById(R.id.twDescription);
        date = findViewById(R.id.twDate);
        timeLeftToVote = findViewById(R.id.twTimeLeftToVote);

        bt6 = findViewById(R.id.bt6);
        bt7 = findViewById(R.id.bt7);
        bt8 = findViewById(R.id.bt8);

        bt6.setOnClickListener(this);
        bt7.setOnClickListener(this);
        bt8.setOnClickListener(this);

        dbHelper = new DbHelper(this);
        httpHelper = new HttpHelper();

        Intent intent = getIntent();
        sessionId = intent.getStringExtra("SESSION_ID");
        String session = intent.getStringExtra("SESSION_NAME");
        String sessionDescription = intent.getStringExtra("SESSION_DESCRIPTION");
        sessionDate = intent.getStringExtra("SESSION_DATE");
        String sessionEnd = intent.getStringExtra("SESSION_END");
        Log.d("TZDEBUG", "sessionEnd RAW: " + sessionEnd);
        Log.d("TZDEBUG", "sessionEnd LOCAL: " + DbHelper.toLocalDateTime(sessionEnd));

        String status = dbHelper.isPast(sessionDate) ? "PAST" : "UPCOMING";

        sessionName.setText(session);
        //description.setText(status);
        description.setText(sessionDescription);
        //date.setText(sessionDate);
        //timeLeftToVote.setText(dbHelper.getTimeLeft(sessionEnd));
        //date.setText(DbHelper.normalizeDate(sessionDate)); -ovo sam komentarisao
        String localEnd = DbHelper.toLocalDateTime(sessionEnd);
        date.setText(localEnd);
        String timeLeft = dbHelper.getTimeLeft(sessionEnd);
        timeLeftToVote.setText(timeLeft.isEmpty() ? "Time calculation error" : timeLeft);
        Log.d("DecideActivity", "sessionEnd: " + sessionEnd + ", timeLeft: " + timeLeft);

        if(status.equals("PAST")){
            bt6.setEnabled(false);
            bt7.setEnabled(false);
            bt8.setEnabled(false);

            bt6.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));
            bt7.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));
            bt8.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));
        } else {
            bt6.setEnabled(true);
            bt7.setEnabled(true);
            bt8.setEnabled(true);

            bt6.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
            bt7.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
            bt8.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
        }

        // pokrenem dobijanje rezultata glasanja nakon ucitavanja sesije
        fetchVotingResults();
    }

    private void vote(String id, String vote){
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject voteData = new JSONObject();
                    voteData.put("sessionId", id);
                    voteData.put("vote", vote.toLowerCase());
                    Log.d("DecideActivity", "Sending POST request to " + VOTE_URL + " with data: " + voteData.toString());
                    JSONObject response = httpHelper.postJSONObjectToURL(VOTE_URL, voteData);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(response != null && response.has("message") && "Vote recorded".equals(response.optString("message"))){
                                Toast.makeText(DecideActivity.this, "Vote submitted to server", Toast.LENGTH_SHORT).show();
                                fetchVotingResults();
                            }else{
                                Toast.makeText(DecideActivity.this, "Failed to submit vote to server", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } catch (Exception e){
                    Log.e("DecideActivity", "Error submitting vote to server: " + e.getMessage(), e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(DecideActivity.this, "Error submitting vote: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    // salje se GET
    private void fetchVotingResults(){
        if (sessionId == null || sessionId.isEmpty()) {
            Log.e("DecideActivity", "sessionId is null or empty");
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(DecideActivity.this, "Invalid session ID", Toast.LENGTH_LONG).show();
                }
            });
            refreshVotingResults();
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String url = BASE_URL + sessionId; // Dodaj sessionId na rutu
                    Log.d("DecideActivity", "Sending GET request to " + url);
                    JSONArray votes = httpHelper.getJSONArrayFromURL(url);
                    if (votes == null || votes.length() == 0) {
                        Log.e("DecideActivity", "No data from server");
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(DecideActivity.this, "No data from server!", Toast.LENGTH_LONG).show();
                            }
                        });
                        refreshVotingResults();
                        return;
                    }

                    Log.d("DecideActivity", "Received " + votes.length() + " votes");
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    boolean transactionStarted = false;
                    try {
                        if (db.isOpen()) {
                            db.beginTransaction();
                            transactionStarted = true;
                        } else {
                            Log.e("DecideActivity", "Database is not open, cannot begin transaction");
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(DecideActivity.this, "Database error: not open", Toast.LENGTH_LONG).show();
                                }
                            });
                            return;
                        }

                        if (sessionName.getText().toString().isEmpty() || sessionDate == null || sessionDate.isEmpty()) {
                            Log.e("DecideActivity", "Invalid session name or date for deletion");
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(DecideActivity.this, "Invalid session data", Toast.LENGTH_LONG).show();
                                }
                            });
                            return;
                        }

                        // Obriši stare glasove za ovu sesiju
                        db.delete(DbHelper.TABLE_NAME_V, DbHelper.COLUMN_SESSION_NAME + " = ? AND " + DbHelper.COLUMN_SESSION_DATE + " = ?", new String[]{sessionName.getText().toString(), sessionDate});

                        // Parsiraj JSON i sačuvaj u VOTES tabelu
                        for (int i = 0; i < votes.length(); i++) {
                            JSONObject vote = votes.getJSONObject(i);
                            String sessionIdFromServer = vote.getString("sessionId");
                            String sessionNameFromServer = vote.getString("sessionName");
                            //String sessionDateFromServer = DbHelper.normalizeDate(vote.getString("date"));
                            String sessionDateFromServer = DbHelper.normalizeDate(vote.getString("sessionDate"));
                            int yes = vote.getInt("yes");
                            int no = vote.getInt("no");
                            int abstain = vote.getInt("abstain");
                            String updatedAt = vote.getString("updatedAt");

                            ContentValues values = new ContentValues();
                            values.put(DbHelper.COLUMN_SESSION_NAME, sessionNameFromServer);
                            values.put(DbHelper.COLUMN_SESSION_DATE, sessionDateFromServer);
                            values.put(DbHelper.COLUMN_NUMBER_OF_YES_VOTES, yes);
                            values.put(DbHelper.COLUMN_NUMBER_OF_NO_VOTES, no);
                            values.put(DbHelper.COLUMN_NUMBER_OF_ABSTAIN_VOTES, abstain);
                            db.insertOrThrow(DbHelper.TABLE_NAME_V, null, values);
                            Log.d("DecideActivity", "Inserted votes for session: " + sessionNameFromServer + ", date: " + sessionDateFromServer);
                        }
                        db.setTransactionSuccessful();
                        Log.d("DecideActivity", "Database transaction successful");
                    }catch (Exception e){
                        Log.e("DecideActivity", "Error saving to database: " + e.getMessage(), e);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(DecideActivity.this, "Failed to save votes!", Toast.LENGTH_LONG).show();
                            }
                        });
                        return;
                    } finally {
                        if (transactionStarted && db.isOpen()) {
                            db.endTransaction();
                        }
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // Osveži prikaz rezultata iz lokalne baze
                            refreshVotingResults();
                        }
                    });
                } catch (IOException | org.json.JSONException e){
                    Log.e("DecideActivity", "Error fetching votes: " + e.getMessage(), e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(DecideActivity.this, "Failed to fetch votes!", Toast.LENGTH_LONG).show();
                        }
                    });
                    refreshVotingResults();
                }
            }
        }).start();
    }

    // uzimam glasove sa servera i cuvam ih u db
    private void refreshVotingResults() {
        if (sessionDate == null || sessionDate.isEmpty() || sessionName.getText().toString().isEmpty()) {
            Log.e("DecideActivity", "sessionDate is null or empty");
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(DecideActivity.this, "Invalid session date", Toast.LENGTH_LONG).show();
                    //return;
                }
            });
            return;
        }

        Vote vote = dbHelper.getVotesForSession(sessionName.getText().toString(), sessionDate);
        if (vote != null) {
            Log.d("DecideActivity", "Votes found: Yes=" + vote.getmYes() + ", No=" + vote.getmNo() + ", Abstain=" + vote.getmAbstain());
            Toast.makeText(this, "Votes refreshed from database", Toast.LENGTH_SHORT).show();
        } else {
            Log.d("DecideActivity", "No votes found for session: " + sessionName.getText().toString() + ", date: " + sessionDate);
            Toast.makeText(this, "No votes found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View v) {
        String vote = "";

        if(!bt6.isEnabled()){
            return;
        }

        if(v.getId() == R.id.bt6){
            highlightButton(bt6);
            vote = "YES";
        }else if(v.getId() == R.id.bt7){
            highlightButton(bt7);
            vote = "NO";
        }else if(v.getId() == R.id.bt8){
            highlightButton(bt8);
            vote = "ABSTAIN";
        }

        dbHelper.addVote(sessionName.getText().toString(), date.getText().toString(), vote);

        if(sessionId == null || sessionId.isEmpty()){
            Log.e("DecideActivity", "Cannot send vote: sessionId is null or empty");
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(DecideActivity.this, "Invalid session ID", Toast.LENGTH_LONG).show();
                }
            });
            return;
        }

        String finalVote = vote.toLowerCase();

        vote(sessionId, vote);



        bt6.setEnabled(false);
        bt7.setEnabled(false);
        bt8.setEnabled(false);

        bt6.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));
        bt7.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));
        bt8.setBackgroundColor(ContextCompat.getColor(this, R.color.gray));

        finish();
    }

    private void highlightButton(Button activeButton) {
        bt6.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
        bt7.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
        bt8.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
        activeButton.setBackgroundColor(ContextCompat.getColor(this, R.color.greenlight));
    }
}