package milos.markovic;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    Button bt3;
    EditText etName;
    EditText etSurname;
    EditText etUsername;
    EditText etPassword;
    Spinner spRole;
    User user;
    DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bt3 = findViewById(R.id.bt3);

        etName = findViewById(R.id.et5);
        etSurname = findViewById(R.id.et7);
        etUsername = findViewById(R.id.et3);
        etPassword = findViewById(R.id.et6);
        spRole = findViewById(R.id.spRole);

        dbHelper = new DbHelper(this);

        /*      prve dvije kt
        bt3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i3 = new Intent(RegisterActivity.this, MainActivity.class);
                startActivity(i3);
            }
        });
        */

        bt3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String surname = etSurname.getText().toString().trim();
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String role = spRole.getSelectedItem().toString();

                User newUser = new User(name, surname, username, password, role);
                boolean success = dbHelper.registerUser(newUser);

                if(success){
                    Toast.makeText(RegisterActivity.this, "User registered!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Username already exists!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}