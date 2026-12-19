package id.kantortab;

import android.app.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Menjalankan satu editor web dari aset APK dan menyambungkan buka/simpan ke pemilih berkas Android. */
public class Editor extends Activity {
  private static final String ASAL = "https://kantor-tab.invalid", TAG = "KantorTab";
  private static final int BUKA = 1, SIMPAN = 2, PILIH_WEB = 3;
  private WebView web; private Jenis jenis; private boolean siap; private volatile boolean kotor, gagalSimpan;
  private Uri dokumen, menunggu; private String namaDokumen;       // berkas yang sedang diedit; berkas yang menunggu editor siap
  private File tunda; private String namaTunda; private boolean tundaJadiDokumen; // hasil simpan yang belum punya tempat
  private ValueCallback<Uri[]> pilihWeb;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b); Intent i = getIntent(); Uri u = i.getData();
    jenis = u != null ? Jenis.cocok(i.getType(), nama(u)) : Jenis.id(i.getStringExtra("jenis"));
    if (jenis == null) { pesan("Jenis berkas ini belum didukung"); finish(); return; }
    menunggu = u;
    if (b != null) { String t = b.getString("tunda"); if (t != null) { tunda = new File(t); namaTunda = b.getString("namaTunda"); tundaJadiDokumen = false; } String d = b.getString("dokumen"); if (d != null) menunggu = Uri.parse(d); }
    if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) { WebView.setWebContentsDebuggingEnabled(true); getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); }
    web = new WebView(this); WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setTextZoom(100);
    web.addJavascriptInterface(new Jembatan(), "Jembatan"); web.setWebViewClient(new Penyaji());
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> c, FileChooserParams p) { if (pilihWeb != null) pilihWeb.onReceiveValue(null); pilihWeb = c; pemilih(PILIH_WEB); return true; }
      @Override public boolean onConsoleMessage(ConsoleMessage m) { Log.i(TAG, m.messageLevel() + " " + m.message()); return true; }
    });
    setContentView(web); web.requestFocus(); web.loadUrl(ASAL + "/" + jenis.id + "/index.html");
    if (b == null && i.getBooleanExtra("pilih", false)) pemilih(BUKA);
  }
  @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); if (tunda != null) { b.putString("tunda", tunda.getPath()); b.putString("namaTunda", namaTunda); } if (dokumen != null) b.putString("dokumen", dokumen.toString()); }
  @Override protected void onDestroy() { if (web != null) { web.destroy(); web = null; } super.onDestroy(); }
  @Override public void onBackPressed() {
    if (!kotor && !gagalSimpan && tunda == null) { finish(); return; }
    new AlertDialog.Builder(this).setTitle("Perubahan belum disimpan").setMessage("Kalau keluar sekarang, perubahan terakhir hilang.").setPositiveButton("Kembali mengedit", null).setNegativeButton("Keluar tanpa menyimpan", (d, w) -> { if (tunda != null) tunda.delete(); finish(); }).show();
  }

  /** Semua berkas web dibaca dari APK; alamat lain ditolak. */
  private class Penyaji extends WebViewClient {
    @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest r) {
      Uri u = r.getUrl(); String p = u.getPath();
      if (!ASAL.equals(u.getScheme() + "://" + u.getHost()) || p == null || p.contains("..")) return jawab(403, "text/plain", new ByteArrayInputStream(new byte[0]));
      try {
        if (p.equals("/_berkas")) { Uri d = menunggu; if (d == null) throw new FileNotFoundException(); return jawab(200, "application/octet-stream", getContentResolver().openInputStream(d)); }
        InputStream a = getAssets().open(p.substring(1));
        if (p.endsWith("/index.html")) return jawab(200, "text/html", new ByteArrayInputStream(halaman(a).getBytes(StandardCharsets.UTF_8)));
        return jawab(200, p.endsWith(".wasm") ? "application/wasm" : p.endsWith(".js") ? "text/javascript" : p.endsWith(".ico") ? "image/x-icon" : "text/plain", a);
      } catch (IOException | SecurityException e) { Log.w(TAG, "tidak terbaca " + p, e); return jawab(404, "text/plain", new ByteArrayInputStream(new byte[0])); }
    }
    @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r) { return !r.getUrl().toString().startsWith(ASAL + "/"); }
    @Override public boolean onRenderProcessGone(WebView w, RenderProcessGoneDetail d) { Log.e(TAG, "mesin web berhenti, crash=" + d.didCrash()); Toast.makeText(Editor.this, "Editor berhenti, kemungkinan memori tablet penuh. Tutup aplikasi lain lalu coba lagi.", Toast.LENGTH_LONG).show(); web = null; finish(); return true; }
  }
  private static WebResourceResponse jawab(int k, String mime, InputStream i) { Map<String, String> h = new HashMap<>(); h.put("Cache-Control", "no-store"); h.put("Access-Control-Allow-Origin", ASAL); return new WebResourceResponse(mime, mime.startsWith("text/") ? "utf-8" : null, k, k == 200 ? "OK" : "Ditolak", h, i); }
  private String halaman(InputStream i) throws IOException {
    String h = new String(baca(i), StandardCharsets.UTF_8), k = "<canvas id=\"" + jenis.id + "_canvas\"></canvas>"; if (!h.contains(k)) throw new IOException("halaman editor berubah");
    return h.replace(k, "<canvas id=\"" + jenis.id + "_canvas\" data-host=\"page\"></canvas><script>" + new String(baca(getAssets().open("jembatan.js")), StandardCharsets.UTF_8).replace("__APP__", jenis.id) + "</script>");
  }
  private static byte[] baca(InputStream i) throws IOException { try (InputStream a = i) { ByteArrayOutputStream o = new ByteArrayOutputStream(); salin(a, o); return o.toByteArray(); } }
  private static void salin(InputStream i, OutputStream o) throws IOException { byte[] b = new byte[65536]; int n; while ((n = i.read(b)) > 0) o.write(b, 0, n); }

  private void buka(Uri u) { menunggu = u; if (!siap || web == null) return; web.evaluateJavascript("kantorBuka(" + org.json.JSONObject.quote(nama(u)) + ")", null); }

  private class Jembatan { // dipanggil dari utas JavaScript
    private File f; private OutputStream o; private String n; private boolean sebagai;
    @JavascriptInterface public void siap() { runOnUiThread(() -> { siap = true; if (menunggu != null) buka(menunggu); if (tunda != null) tawarkan(); }); }
    @JavascriptInterface public void kotor(boolean k) { kotor = k; }
    @JavascriptInterface public void gagal(String p) { runOnUiThread(() -> pesan("Editor gagal: " + p)); }
    /** Editor sudah menganggap berkasnya tersimpan, jadi kegagalan harus diingat di sini. */
    @JavascriptInterface public void gagalSimpan(String p) { gagalSimpan = true; runOnUiThread(() -> new AlertDialog.Builder(Editor.this).setTitle("Gagal menyimpan").setMessage("Perubahan masih ada di layar, tetapi belum tersimpan. Coba simpan lagi.\n\n" + p).setPositiveButton("Mengerti", null).show()); }
    @JavascriptInterface public void terbuka(String nm) { runOnUiThread(() -> { dokumen = menunggu; namaDokumen = nm; menunggu = null; }); }
    @JavascriptInterface public void mulai(String nm, boolean s) throws IOException { if (o != null) o.close(); File d = new File(getFilesDir(), "simpan"); d.mkdirs(); n = nm.replaceAll("[\\\\/:*?\"<>|]", "_"); sebagai = s; f = File.createTempFile("simpan", ".tmp", d); o = new FileOutputStream(f); }
    @JavascriptInterface public void potong(String b) throws IOException { o.write(Base64.decode(b, Base64.DEFAULT)); }
    @JavascriptInterface public void selesai() throws IOException { o.close(); o = null; gagalSimpan = false; final File g = f; final String nm = n; final boolean s = sebagai; runOnUiThread(() -> terimaSimpan(g, nm, s)); }
  }

  private void terimaSimpan(File f, String n, boolean sebagai) {
    if (tunda != null) tunda.delete(); tunda = f; namaTunda = n; tundaJadiDokumen = sebagai;
    if (!sebagai && dokumen != null && n.equals(namaDokumen)) { tulis(dokumen); return; }
    tanyaTempat();
  }
  private void tanyaTempat() { Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(Jenis.mime(namaTunda)).putExtra(Intent.EXTRA_TITLE, namaTunda); mulai(i, SIMPAN); }
  private void tulis(Uri u) {
    try (InputStream i = new FileInputStream(tunda); OutputStream o = getContentResolver().openOutputStream(u, "wt")) { if (o == null) throw new IOException("tidak bisa ditulis"); salin(i, o); }
    catch (IOException | RuntimeException e) { Log.w(TAG, "simpan gagal", e); tawarkan(); return; }
    if (tundaJadiDokumen) { dokumen = u; namaDokumen = namaTunda; } tunda.delete(); tunda = null; pesan("Tersimpan: " + nama(u));
  }
  /** Editor mengira berkas sudah tersimpan, jadi hasilnya tidak boleh dibuang diam-diam. */
  private void tawarkan() { new AlertDialog.Builder(this).setTitle("Belum tersimpan").setMessage("\"" + namaTunda + "\" belum punya tempat penyimpanan.").setCancelable(false).setPositiveButton("Pilih tempat", (d, w) -> tanyaTempat()).setNegativeButton("Nanti", null).show(); }

  private void pemilih(int kode) { mulai(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), kode); }
  private void mulai(Intent i, int kode) { try { startActivityForResult(i, kode); } catch (ActivityNotFoundException e) { pesan("Pemilih berkas tidak tersedia"); } }
  @Override protected void onActivityResult(int kode, int h, Intent d) {
    Uri u = h == RESULT_OK && d != null ? d.getData() : null;
    if (kode == PILIH_WEB) { if (pilihWeb != null) pilihWeb.onReceiveValue(u == null ? null : new Uri[] { u }); pilihWeb = null; }
    else if (kode == BUKA && u != null) { if (Jenis.cocok(null, nama(u)) != jenis) pesan("Berkas ini mungkin bukan untuk " + jenis.nama); buka(u); }
    else if (kode == SIMPAN && tunda != null) { if (u != null) tulis(u); else tawarkan(); }
  }
  private String nama(Uri u) { try (Cursor c = getContentResolver().query(u, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) { if (c != null && c.moveToFirst() && c.getString(0) != null) return c.getString(0); } catch (RuntimeException e) { Log.w(TAG, "nama", e); } String s = u.getLastPathSegment(); return s == null ? "berkas" : s; }
  private void pesan(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
