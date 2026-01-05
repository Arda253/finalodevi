package com.example.finalodevi;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etLoginRegNo;
    Button btnLogin, btnGoToRegister;
    DatabaseHelper dbHelper;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLoginRegNo = findViewById(R.id.etLoginRegNo);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("MagazaPrefs", Context.MODE_PRIVATE);


        int kayitliStoreId = sharedPreferences.getInt("storeId", -1);
        if (kayitliStoreId != -1) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }


        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String regNo = etLoginRegNo.getText().toString();

                if (regNo.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Kayıt Numarasını giriniz!", Toast.LENGTH_SHORT).show();
                    return;
                }


                int storeId = dbHelper.loginStore(regNo);

                if (storeId != -1) {

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("storeId", storeId);
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Giriş Başarılı", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Kayıt No bulunamadı! Önce kayıt olun.", Toast.LENGTH_LONG).show();
                }
            }
        });


        btnGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }
}