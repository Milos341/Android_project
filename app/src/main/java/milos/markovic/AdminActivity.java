package milos.markovic;

import android.os.Bundle;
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

public class AdminActivity extends AppCompatActivity implements View.OnClickListener {

    Button bt9;     // students
    Button bt10;    // sessions

    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = getIntent().getStringExtra("username");

        bt9 = findViewById(R.id.bt9);
        bt10 = findViewById(R.id.bt10);

        bt9.setOnClickListener(this);
        bt10.setOnClickListener(this);

        loadFragment(new StudentListFragment());
        highlightButton(bt9);
    }

    @Override
    public void onClick(View v) {
        if(v.getId() == R.id.bt9){
            loadFragment(new StudentListFragment());
            highlightButton(bt9);
        }else if(v.getId() == R.id.bt10){
            loadFragment(new SessionListFragment());
            highlightButton(bt10);
        }
    }

    private void highlightButton(Button activeButton) {
        bt9.setBackgroundColor(ContextCompat.getColor(this, R.color.greenlight));
        bt10.setBackgroundColor(ContextCompat.getColor(this, R.color.greenlight));
        activeButton.setBackgroundColor(ContextCompat.getColor(this, R.color.green));
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.frameLayoutAA1, fragment);
        transaction.commit();
    }
}