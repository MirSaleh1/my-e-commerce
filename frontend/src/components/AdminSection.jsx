import React, { useEffect, useState } from 'react';
import { FolderPlus, PlusCircle, Trash2, Upload, ShieldAlert, RefreshCw } from 'lucide-react';
import { api } from '../api/client';

export default function AdminSection({ user, categories, onCategoriesChanged, notify }) {
  const [catName, setCatName] = useState('');
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);

  const [prodForm, setProdForm] = useState({
    name: '',
    description: '',
    price: '',
    stock: '10',
    categoryId: '',
    imageUrls: [],
  });

  async function loadProducts() {
    try {
      const res = await api.getProducts({ size: 50 });
      setProducts(res.products || []);
    } catch {
      // logged in ApiLogBar
    }
  }

  useEffect(() => {
    loadProducts();
  }, []);

  async function handleCreateCategory(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await api.createCategory(catName);
      setCatName('');
      notify('success', 'Kateqoriya yaradıldı!');
      onCategoriesChanged();
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDeleteCategory(id) {
    if (!confirm('Kateqoriyanı silmək istəyirsən?')) return;
    try {
      await api.deleteCategory(id);
      notify('success', 'Kateqoriya silindi');
      onCategoriesChanged();
    } catch (err) {
      notify('error', err.message);
    }
  }

  async function handleUploadImage(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      const res = await api.uploadMedia(file);
      if (res?.url) {
        setProdForm((prev) => ({ ...prev, imageUrls: [...prev.imageUrls, res.url] }));
        notify('success', 'Şəkil MinIO-ya yükləndi!');
      }
    } catch (err) {
      notify('error', `MinIO yükləmə xətası: ${err.message}`);
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  }

  async function handleCreateProduct(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await api.createProduct({
        name: prodForm.name,
        description: prodForm.description,
        price: Number(prodForm.price),
        stock: Number(prodForm.stock),
        categoryId: prodForm.categoryId || null,
        imageUrls: prodForm.imageUrls,
        videoUrls: [],
      });
      notify('success', 'Məhsul yaradıldı!');
      setProdForm({ name: '', description: '', price: '', stock: '10', categoryId: '', imageUrls: [] });
      loadProducts();
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDeleteProduct(id) {
    if (!confirm('Məhsulu silmək istəyirsən?')) return;
    try {
      await api.deleteProduct(id);
      notify('success', 'Məhsul silindi');
      loadProducts();
    } catch (err) {
      notify('error', err.message);
    }
  }

  const isAdmin = user?.role === 'ROLE_ADMIN';

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
      {!isAdmin && (
        <div
          className="card"
          style={{
            borderColor: 'rgba(245, 158, 11, 0.4)',
            background: 'rgba(245, 158, 11, 0.08)',
            display: 'flex',
            alignItems: 'center',
            gap: 12,
            fontSize: 13.5,
          }}
        >
          <ShieldAlert size={20} color="#fcd34d" />
          <div>
            Hazırda rolun: <b>{user?.role || 'Giriş edilməyib'}</b>. Burada POST/DELETE etsən API Gateway{' '}
            <b>{user ? '403 Forbidden' : '401 Unauthorized'}</b> qaytaracaq — təhlükəsizlik testini birbaşa yoxlaya bilərsən!
          </div>
        </div>
      )}

      <div className="grid-2">
        {/* Category Management */}
        <div className="card">
          <div className="card-title">
            <FolderPlus size={18} /> Kateqoriya Yarat (`POST /api/categories`)
          </div>
          <form onSubmit={handleCreateCategory} style={{ display: 'flex', gap: 8, marginBottom: 16 }}>
            <input
              required
              placeholder="Məs: Elektronika"
              value={catName}
              onChange={(e) => setCatName(e.target.value)}
            />
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ flexShrink: 0 }}>
              Əlavə et
            </button>
          </form>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Ad</th>
                  <th>Slug</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {categories.map((c) => (
                  <tr key={c.id}>
                    <td>{c.name}</td>
                    <td className="mono">{c.slug}</td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDeleteCategory(c.id)}
                      >
                        <Trash2 size={13} />
                      </button>
                    </td>
                  </tr>
                ))}
                {categories.length === 0 && (
                  <tr>
                    <td colSpan={3} style={{ color: 'var(--text-muted)', textAlign: 'center' }}>
                      Kateqoriya yoxdur
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Product Creation */}
        <div className="card">
          <div className="card-title">
            <PlusCircle size={18} /> Yeni Məhsul (`POST /api/products`)
          </div>
          <form onSubmit={handleCreateProduct}>
            <div className="form-group">
              <label>Məhsul adı</label>
              <input
                required
                placeholder="iPhone 16 Pro"
                value={prodForm.name}
                onChange={(e) => setProdForm({ ...prodForm, name: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Təsvir</label>
              <textarea
                rows={2}
                placeholder="Qısa məlumat..."
                value={prodForm.description}
                onChange={(e) => setProdForm({ ...prodForm, description: e.target.value })}
              />
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Qiymət (₼)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  required
                  placeholder="2499.99"
                  value={prodForm.price}
                  onChange={(e) => setProdForm({ ...prodForm, price: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Stok</label>
                <input
                  type="number"
                  min="0"
                  required
                  value={prodForm.stock}
                  onChange={(e) => setProdForm({ ...prodForm, stock: e.target.value })}
                />
              </div>
            </div>
            <div className="form-group">
              <label>Kateqoriya</label>
              <select
                value={prodForm.categoryId}
                onChange={(e) => setProdForm({ ...prodForm, categoryId: e.target.value })}
              >
                <option value="">Kateqoriya seç...</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Şəkil yüklə (MinIO — `POST /api/products/media/upload`)</label>
              <label className="btn btn-secondary btn-sm" style={{ alignSelf: 'flex-start' }}>
                <Upload size={14} /> {uploading ? 'Yüklənir...' : 'Fayl seç'}
                <input
                  type="file"
                  accept="image/*"
                  onChange={handleUploadImage}
                  style={{ display: 'none' }}
                  disabled={uploading}
                />
              </label>
              {prodForm.imageUrls.length > 0 && (
                <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 8 }}>
                  {prodForm.imageUrls.map((url, idx) => (
                    <img
                      key={idx}
                      src={url}
                      alt="preview"
                      style={{ width: 52, height: 52, objectFit: 'cover', borderRadius: 6, border: '1px solid var(--border)' }}
                    />
                  ))}
                </div>
              )}
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
              Məhsulu Yarat
            </button>
          </form>
        </div>
      </div>

      {/* Product List Table */}
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
          <div className="card-title" style={{ marginBottom: 0 }}>Mövcud Məhsullar ({products.length})</div>
          <button className="btn btn-secondary btn-sm" onClick={loadProducts}>
            <RefreshCw size={14} /> Yenilə
          </button>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Ad</th>
                <th>Kateqoriya</th>
                <th>Qiymət</th>
                <th>Stok</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {products.map((p) => (
                <tr key={p.id}>
                  <td>{p.name}</td>
                  <td>{p.category?.name || '—'}</td>
                  <td>{Number(p.price).toFixed(2)} ₼</td>
                  <td>{p.stock}</td>
                  <td style={{ textAlign: 'right' }}>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteProduct(p.id)}>
                      <Trash2 size={13} />
                    </button>
                  </td>
                </tr>
              ))}
              {products.length === 0 && (
                <tr>
                  <td colSpan={5} style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
                    Məhsul yoxdur
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
