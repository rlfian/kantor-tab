package id.kantortab;

import java.util.Locale;

/** Tiga editor dan jenis berkasnya. */
final class Jenis {
  final String id, nama, ket, huruf, mime; final int warna; final String[] akhiran;
  private Jenis(String id, String nama, String ket, String huruf, int warna, String mime, String... akhiran) { this.id = id; this.nama = nama; this.ket = ket; this.huruf = huruf; this.warna = warna; this.mime = mime; this.akhiran = akhiran; }
  static final Jenis[] SEMUA = {
    new Jenis("wordcraft", "Dokumen", "WordCraft, untuk berkas Word (.docx)", "W", 0xff2b57b5, "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx", "doc", "odt", "rtf"),
    new Jenis("gridcraft", "Lembar kerja", "GridCraft, untuk berkas Excel (.xlsx)", "G", 0xff1f7a4d, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx", "xls", "csv", "ods"),
    new Jenis("deckcraft", "Presentasi", "DeckCraft, untuk berkas PowerPoint (.pptx)", "D", 0xffc2541b, "application/vnd.openxmlformats-officedocument.presentationml.presentation", "pptx", "ppt", "ppsx", "deckcraft") };
  static Jenis id(String s) { for (Jenis j : SEMUA) if (j.id.equals(s)) return j; return null; }
  static Jenis cocok(String mime, String nama) { for (Jenis j : SEMUA) if (j.mime.equals(mime)) return j; String a = akhiran(nama); for (Jenis j : SEMUA) for (String x : j.akhiran) if (x.equals(a)) return j; return null; }
  static String akhiran(String n) { int i = n == null ? -1 : n.lastIndexOf('.'); return i < 0 ? "" : n.substring(i + 1).toLowerCase(Locale.ROOT); }
  static String mime(String nama) { String a = akhiran(nama); for (Jenis j : SEMUA) if (j.akhiran[0].equals(a)) return j.mime; if (a.equals("pdf")) return "application/pdf"; if (a.equals("png")) return "image/png"; return "application/octet-stream"; }
}
