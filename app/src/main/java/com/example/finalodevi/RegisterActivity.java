package com.example.finalodevi;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etRegName, etRegCity, etRegDistrict, etRegNo;
    Button btnCompleteRegister;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etRegName = findViewById(R.id.etRegName);
        etRegCity = findViewById(R.id.etRegCity);
        etRegDistrict = findViewById(R.id.etRegDistrict);
        etRegNo = findViewById(R.id.etRegNo);
        btnCompleteRegister = findViewById(R.id.btnCompleteRegister);

        dbHelper = new DatabaseHelper(this);

        btnCompleteRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etRegName.getText().toString();
                String city = etRegCity.getText().toString();
                String district = etRegDistrict.getText().toString();
                String regNo = etRegNo.getText().toString();

                if (name.isEmpty() || city.isEmpty() || district.isEmpty() || regNo.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                    return;
                }


                if (regNo.length() < 6) {
                    Toast.makeText(RegisterActivity.this, "Kayıt Numarası 6 hane olmalıdır!", Toast.LENGTH_LONG).show();
                    return;
                }


                boolean basarili = dbHelper.registerStore(name, city, district, regNo);

                if (basarili) {
                    Toast.makeText(RegisterActivity.this, "Kaydınız başarıyla oluşturulmuştur. Giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Bu Kayıt No zaten kullanılıyor!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}