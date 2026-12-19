package id.kantortab;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** Layar awal: pilih editor, mulai berkas baru atau buka berkas yang ada. */
public class Beranda extends Activity {
  private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
  private TextView teks(String s, float sp, int warna, boolean tebal) { TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(warna); if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b); getWindow().setStatusBarColor(0xfff4f5f8); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    LinearLayout k = new LinearLayout(this); k.setOrientation(LinearLayout.VERTICAL); k.setPadding(dp(32), dp(40), dp(32), dp(32));
    k.addView(teks("Kantor Tab", 32, 0xff17233b, true));
    TextView s = teks("Dokumen, lembar kerja, dan presentasi. Semua berjalan di tablet ini, tanpa internet.", 16, 0xff56607a, false); s.setPadding(0, dp(6), 0, dp(28)); k.addView(s);
    for (Jenis j : Jenis.SEMUA) k.addView(kartu(j));
    TextView c = teks("Memakai WordCraft, GridCraft, dan DeckCraft (MIT/Apache-2.0) buatan tim ArtCraft. Ini bukan aplikasi resmi ArtCraft. Ketiganya masih muda, jadi simpan salinan dokumen penting.", 13, 0xff6b748a, false); c.setPadding(0, dp(16), 0, 0); k.addView(c);
    ScrollView g = new ScrollView(this); g.setBackgroundColor(0xfff4f5f8); g.addView(k); setContentView(g);
  }

  private View kartu(final Jenis j) {
    LinearLayout l = new LinearLayout(this); l.setGravity(Gravity.CENTER_VERTICAL); l.setPadding(dp(20), dp(18), dp(20), dp(18));
    GradientDrawable d = new GradientDrawable(); d.setColor(0xffffffff); d.setCornerRadius(dp(14)); d.setStroke(dp(1), 0xffdfe3ec); l.setBackground(d);
    TextView h = teks(j.huruf, 22, 0xffffffff, true); h.setGravity(Gravity.CENTER); GradientDrawable w = new GradientDrawable(); w.setColor(j.warna); w.setCornerRadius(dp(10)); h.setBackground(w); l.addView(h, new LinearLayout.LayoutParams(dp(52), dp(52)));
    LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(16), 0, dp(12), 0); t.addView(teks(j.nama, 20, 0xff17233b, true)); t.addView(teks(j.ket, 14, 0xff56607a, false)); l.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    l.addView(tombol("Baru", j, false)); l.addView(tombol("Buka berkas", j, true));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(14); l.setLayoutParams(p); return l;
  }
  private Button tombol(String s, final Jenis j, final boolean buka) {
    Button b = new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(15);
    b.setOnClickListener(v -> startActivity(new Intent(this, Editor.class).putExtra("jenis", j.id).putExtra("pilih", buka))); return b;
  }
}
