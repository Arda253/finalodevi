package com.example.finalodevi;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton; // EKLENDİ
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable; // EKLENDİ
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.integration.android.IntentIntegrator; // EKLENDİ
import com.google.zxing.integration.android.IntentResult; // EKLENDİ
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView tvBaslik, tvToplam;
    EditText etUrunAd, etUrunAdet, etUrunFiyat, etArama;
    Button btnEkle, btnCikis;
    ImageButton btnScan;
    ListView listView;

    DatabaseHelper dbHelper;
    SharedPreferences sharedPreferences;
    ArrayList<Product> urunListesi;
    ProductAdapter adapter;

    int currentStoreId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBaslik = findViewById(R.id.tvBaslik);
        tvToplam = findViewById(R.id.tvToplam);
        etUrunAd = findViewById(R.id.etUrunAd);
        etUrunAdet = findViewById(R.id.etUrunAdet);
        etUrunFiyat = findViewById(R.id.etUrunFiyat);
        etArama = findViewById(R.id.etArama);
        btnEkle = findViewById(R.id.btnEkle);
        btnCikis = findViewById(R.id.btnCikis);
        btnScan = findViewById(R.id.btnScan); // BAĞLANDI
        listView = findViewById(R.id.listView);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("MagazaPrefs", Context.MODE_PRIVATE);

        currentStoreId = sharedPreferences.getInt("storeId", -1);
        if (currentStoreId == -1) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String magazaAdi = dbHelper.getStoreName(currentStoreId);
        tvBaslik.setText(magazaAdi + " Stok Paneli");

        listeyiGuncelle();


        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IntentIntegrator integrator = new IntentIntegrator(MainActivity.this);
                integrator.setPrompt("Barkodu çizgiye hizalayın");
                integrator.setBeepEnabled(true);
                integrator.setOrientationLocked(false);
                integrator.initiateScan();
            }
        });


        etArama.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aramaYap(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });


        btnEkle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ad = etUrunAd.getText().toString();
                String adetStr = etUrunAdet.getText().toString();
                String fiyatStr = etUrunFiyat.getText().toString();

                if (ad.isEmpty() || adetStr.isEmpty() || fiyatStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Boş alan bırakmayınız!", Toast.LENGTH_SHORT).show();
                    return;
                }

                dbHelper.addProduct(currentStoreId, ad, Integer.parseInt(adetStr), Double.parseDouble(fiyatStr));

                etUrunAd.setText("");
                etUrunAdet.setText("");
                etUrunFiyat.setText("");

                listeyiGuncelle();
            }
        });


        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Product selectedProduct = (Product) adapter.getItem(position);
                showUpdateDialog(selectedProduct);
            }
        });


        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Product selectedProduct = (Product) adapter.getItem(position);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Ürünü Sil")
                        .setMessage(selectedProduct.getName() + " silinsin mi?")
                        .setPositiveButton("SİL", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dbHelper.deleteProduct(selectedProduct.getId());
                                listeyiGuncelle();
                                Toast.makeText(MainActivity.this, "Silindi", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("İPTAL", null)
                        .show();
                return true;
            }
        });


        btnCikis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharedPreferences.edit().clear().apply();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Tarama İptal Edildi", Toast.LENGTH_LONG).show();
            } else {
                // Barkod bulundu! Değeri al ve kutuya yaz
                String okunanBarkod = result.getContents();
                etUrunAd.setText(okunanBarkod);
                Toast.makeText(this, "Barkod Okundu: " + okunanBarkod, Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void aramaYap(String arananKelime) {
        ArrayList<Product> filtrelenmisListe = new ArrayList<>();
        for (Product urun : urunListesi) {
            if (urun.getName().toLowerCase().contains(arananKelime.toLowerCase())) {
                filtrelenmisListe.add(urun);
            }
        }
        if (adapter != null) adapter.setFilteredList(filtrelenmisListe);
    }

    private void showUpdateDialog(final Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Güncelle: " + product.getName());
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etName = new EditText(this);
        etName.setText(product.getName());
        layout.addView(etName);

        final EditText etQuantity = new EditText(this);
        etQuantity.setInputType(InputType.TYPE_CLASS_NUMBER);
        etQuantity.setText(String.valueOf(product.getQuantity()));
        layout.addView(etQuantity);

        final EditText etPrice = new EditText(this);
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etPrice.setText(String.valueOf(product.getPrice()));
        layout.addView(etPrice);

        builder.setView(layout);
        builder.setPositiveButton("GÜNCELLE", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newName = etName.getText().toString();
                String qtyStr = etQuantity.getText().toString();
                String priceStr = etPrice.getText().toString();
                if (newName.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) return;

                dbHelper.updateProduct(product.getId(), newName, Integer.parseInt(qtyStr), Double.parseDouble(priceStr));
                listeyiGuncelle();
            }
        });
        builder.setNegativeButton("İPTAL", null);
        builder.show();
    }

    private void listeyiGuncelle() {
        urunListesi = dbHelper.getProductsByStore(currentStoreId);
        adapter = new ProductAdapter(this, urunListesi);
        listView.setAdapter(adapter);
        double toplam = dbHelper.getTotalValue(currentStoreId);
        tvToplam.setText("Toplam Değer: " + toplam + " TL");
    }
}