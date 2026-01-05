package com.example.finalodevi;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;

public class ProductAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Product> productList;
    private LayoutInflater inflater;

    public ProductAdapter(Context context, ArrayList<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public void setFilteredList(ArrayList<Product> filteredList) {
        this.productList = filteredList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return productList.size();
    }

    @Override
    public Object getItem(int position) {
        return productList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return productList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = inflater.inflate(R.layout.row_product, null);

        TextView rowUrunAd = view.findViewById(R.id.rowUrunAd);
        TextView rowToplamDeger = view.findViewById(R.id.rowToplamDeger);
        TextView rowAdet = view.findViewById(R.id.rowAdet);
        TextView rowFiyat = view.findViewById(R.id.rowFiyat);
        TextView rowTarih = view.findViewById(R.id.rowTarih);

        Product product = productList.get(position);

        rowUrunAd.setText(product.getName());
        rowFiyat.setText("Birim: " + product.getPrice() + " TL");
        rowTarih.setText(product.getDate());

        double toplam = product.getQuantity() * product.getPrice();
        rowToplamDeger.setText(toplam + " TL");


        if (product.getQuantity() <= 5) {
            rowAdet.setText("⚠️ STOK AZ: " + product.getQuantity());
            rowAdet.setTextColor(Color.RED);
            rowAdet.setTypeface(null, android.graphics.Typeface.BOLD);

            rowUrunAd.setTextColor(Color.RED);
        } else {

            rowAdet.setText("Adet: " + product.getQuantity());
            rowAdet.setTextColor(Color.BLACK);
            rowUrunAd.setTextColor(Color.BLACK);
        }

        return view;
    }
}