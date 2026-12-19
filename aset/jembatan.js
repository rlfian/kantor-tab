// Menyambungkan kontrak host aplikasi Craft (CustomEvent di kanvas) ke sisi Android.
(() => { const A = '__APP__', c = document.getElementById(A + '_canvas'), el = (n, f) => c.addEventListener(A + ':' + n, e => f(e.detail || {}));
  window.kantorBuka = async nama => { try { const r = await fetch('/_berkas'); if (!r.ok) throw new Error('berkas tidak terbaca'); const bytes = await r.arrayBuffer(); Jembatan.terbuka(nama); c.dispatchEvent(new CustomEvent(A + ':open', { detail: { name: nama, bytes } })); } catch (e) { Jembatan.gagal(String(e.message || e)); } };
  el('ready', () => Jembatan.siap()); el('dirty', d => Jembatan.kotor(!!d.dirty)); el('failed', d => Jembatan.gagal(String(d.error)));
  el('save', d => { try { const u = new Uint8Array(d.bytes), P = 0x60000; Jembatan.mulai(d.name || 'berkas', !!d.saveAs);
    for (let i = 0; i < u.length; i += P) { let s = ''; for (let k = i; k < Math.min(u.length, i + P); k += 0x8000) s += String.fromCharCode.apply(null, u.subarray(k, Math.min(u.length, i + P, k + 0x8000))); Jembatan.potong(btoa(s)); }
    Jembatan.selesai(); } catch (e) { Jembatan.gagalSimpan(String(e.message || e)); } });
})();
