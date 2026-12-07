package com.example.kiemtraandroid;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.Menu;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Trang chủ MVC");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_tip) {
            startActivity(new Intent(this, TipActivity.class));
            return true;
        } else if (id == R.id.action_caro) {
            startActivity(new Intent(this, CaroActivity.class));
            return true;
        } else if (id == R.id.action_mortgage) {
            startActivity(new Intent(this, MortgageActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}