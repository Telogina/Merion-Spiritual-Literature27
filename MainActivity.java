package com.merion.spiritualliterature;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int PICK_PDF = 41;
    private static final String PREFS = "merion_books";
    private LinearLayout bookList;
    private SharedPreferences prefs;
    private final int green = Color.rgb(18, 61, 43);
    private final int gold = Color.rgb(212, 175, 55);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildScreen();
        renderBooks();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER); t.setPadding(12, 10, 12, 10); return t;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setBackground(rounded(green, 24)); return b;
    }
    private void buildScreen() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.rgb(247,246,239));
        LinearLayout header = new LinearLayout(this); header.setOrientation(LinearLayout.VERTICAL); header.setGravity(Gravity.CENTER);
        header.setPadding(16, 26, 16, 22); header.setBackground(rounded(green, 0));
        TextView emblem = text("✝", 34, gold, true); header.addView(emblem);
        header.addView(text("MERION", 25, Color.WHITE, true));
        header.addView(text("SPIRITUAL LITERATURE", 15, gold, true));
        header.addView(text("የእውቀት ዓለም በእጅዎ", 17, Color.WHITE, false));
        root.addView(header);

        ScrollView scroll = new ScrollView(this); LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(18,18,18,24);
        content.addView(text("እንኳን ወደ መርዮን መንፈሳዊ ሥነ ጽሑፍ በደህና መጡ", 18, green, true));
        content.addView(text("መጽሐፍትዎን ይምረጡና ያንብቡ", 15, Color.DKGRAY, false));
        Button add = button("＋  PDF መጽሐፍ ጨምር");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.setMargins(0,16,0,16); content.addView(add,bp);
        add.setOnClickListener(v -> choosePdf());
        content.addView(text("የመጽሐፍ ዝርዝር", 19, green, true));
        bookList = new LinearLayout(this); bookList.setOrientation(LinearLayout.VERTICAL); content.addView(bookList);
        content.addView(text("© Merion Spiritual Literature", 12, Color.GRAY, false));
        scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
    }
    private void choosePdf() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/pdf");
        startActivityForResult(i, PICK_PDF);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (request == PICK_PDF && result == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {}
            String name = uri.getLastPathSegment(); if (name == null || name.trim().isEmpty()) name = "PDF መጽሐፍ";
            prefs.edit().putString(uri.toString(), name).apply(); renderBooks();
            Toast.makeText(this, "መጽሐፉ ተጨምሯል", Toast.LENGTH_SHORT).show();
        }
    }
    private void renderBooks() {
        if (bookList == null) return; bookList.removeAllViews();
        Map<String,?> all = prefs.getAll();
        if (all.isEmpty()) { bookList.addView(text("ገና መጽሐፍ አልተጨመረም። PDF መጽሐፍ ጨምር የሚለውን ይጫኑ።", 14, Color.GRAY, false)); return; }
        for (Map.Entry<String,?> entry : all.entrySet()) {
            final String uriText = entry.getKey();
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(8,8,8,8); row.setBackground(rounded(Color.WHITE,18));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,-2); rp.setMargins(0,6,0,6);
            TextView name = text("📖  " + String.valueOf(entry.getValue()), 15, green, true); name.setGravity(Gravity.CENTER_VERTICAL); row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            Button open = button("አንብብ"); row.addView(open); open.setOnClickListener(v -> openPdf(uriText));
            bookList.addView(row,rp);
        }
    }
    private void openPdf(String value) {
        try { Intent i = new Intent(Intent.ACTION_VIEW); i.setDataAndType(Uri.parse(value), "application/pdf"); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); startActivity(i); }
        catch (Exception e) { Toast.makeText(this,"PDF ለማንበብ የPDF reader መተግበሪያ ያስፈልጋል።",Toast.LENGTH_LONG).show(); }
    }
}
