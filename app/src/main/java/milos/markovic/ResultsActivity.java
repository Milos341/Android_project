package milos.markovic;

import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import milos.markovic.databinding.ActivityResultsBinding;

public class ResultsActivity extends AppCompatActivity {

    private TextView resultsYes;
    private TextView resultsNo;
    private TextView resultsAbstain;
    private DbHelper dbHelper;

    private AppBarConfiguration appBarConfiguration;
    private ActivityResultsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        resultsYes = findViewById(R.id.tvYes);
        resultsNo = findViewById(R.id.tvNo);
        resultsAbstain = findViewById(R.id.tvAbstain);

        String sessionName = getIntent().getStringExtra("sessionName");
        String sessionDate = getIntent().getStringExtra("sessionDate");

        dbHelper = new DbHelper(this);

        String normalizedSessionDate = DbHelper.normalizeDate(sessionDate);
        Log.d("ResultsActivity", "Normalized Session Date: " + normalizedSessionDate);

        Vote vote = dbHelper.getVotesForSession(sessionName, sessionDate);

        if(vote != null){
            resultsYes.setText("Voted YES: " + vote.getmYes());
            resultsNo.setText("Voted NO: " + vote.getmNo());
            resultsAbstain.setText("Voted ABSTAIN: " + vote.getmAbstain());
        }else {
            resultsYes.setText("Voted YES: 0");
            resultsNo.setText("Voted NO: 0");
            resultsAbstain.setText("Voted ABSTAIN: 0");
        }

    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_results);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}