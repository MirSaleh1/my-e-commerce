import React, { useEffect, useState } from 'react';
import { Search, ShoppingCart, PackageOpen, RefreshCw } from 'lucide-react';
import { api } from '../api/client';

export default function ShopSection({ categories, onAddToCart, notify }) {
  const [products, setProducts] = useState([]);
  const [meta, setMeta] = useState({ currentPage: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(false);

  const [filters, setFilters] = useState({
    name: '',
    categoryId: '',
    minPrice: '',
    maxPrice: '',
    isAvailable: '',
    page: 0,
    size: 12,
  });

  async function loadProducts(override = filters) {
    setLoading(true);
    try {
      const res = await api.getProducts(override);
      setProducts(res.products || []);
      setMeta({
        currentPage: res.currentPage ?? 0,
        totalPages: res.totalPages ?? 0,
        totalElements: res.totalElements ?? 0,
      });
    } catch (err) {
      notify('error', `Məhsullar yüklənmədi: ${err.message}`);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadProducts();
  }, []);

  function handleSearch(e) {
    e.preventDefault();
    const next = { ...filters, page: 0 };
    setFilters(next);
    loadProducts(next);
  }

  function changePage(newPage) {
    const next = { ...filters, page: newPage };
    setFilters(next);
    loadProducts(next);
  }

  return (
    <div>
      <form className="card filter-bar" onSubmit={handleSearch}>
        <input
          placeholder="Məhsul adı ilə axtar..."
          value={filters.name}
          onChange={(e) => setFilters({ ...filters, name: e.target.value })}
        />
        <select
          value={filters.categoryId}
          onChange={(e) => setFilters({ ...filters, categoryId: e.target.value })}
        >
          <option value="">Bütün kateqoriyalar</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <input
          type="number"
          step="0.01"
          placeholder="Min qiymət"
          value={filters.minPrice}
          onChange={(e) => setFilters({ ...filters, minPrice: e.target.value })}
        />
        <input
          type="number"
          step="0.01"
          placeholder="Max qiymət"
          value={filters.maxPrice}
          onChange={(e) => setFilters({ ...filters, maxPrice: e.target.value })}
        />
        <select
          value={filters.isAvailable}
          onChange={(e) => setFilters({ ...filters, isAvailable: e.target.value })}
        >
          <option value="">Stok: Hamısı</option>
          <option value="true">Yalnız stokda olanlar</option>
        </select>
        <button className="btn btn-primary" type="submit" disabled={loading}>
          <Search size={15} /> Axtar
        </button>
        <button
          className="btn btn-secondary"
          type="button"
          onClick={() => loadProducts(filters)}
          disabled={loading}
          title="Yenilə"
        >
          <RefreshCw size={15} />
        </button>
      </form>

      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 14, fontSize: 13, color: 'var(--text-muted)' }}>
        <span>Cəmi məhsul: <b>{meta.totalElements}</b></span>
        <span>Səhifə: {meta.currentPage + 1} / {Math.max(meta.totalPages, 1)}</span>
      </div>

      {loading && products.length === 0 ? (
        <div className="card empty-state">Məhsullar yüklənir...</div>
      ) : products.length === 0 ? (
        <div className="card empty-state">
          <PackageOpen size={36} style={{ marginBottom: 8, opacity: 0.6 }} />
          <p>Hələ məhsul tapılmadı.</p>
          <p style={{ fontSize: 12.5, marginTop: 4 }}>
            Admin Paneldən yeni kateqoriya və məhsul əlavə edə bilərsən.
          </p>
        </div>
      ) : (
        <div className="product-grid">
          {products.map((p) => {
            const img = p.imageUrls && p.imageUrls.length > 0 ? p.imageUrls[0] : null;
            const outOfStock = !p.stock || p.stock <= 0;
            return (
              <div className="product-card" key={p.id}>
                <div className="product-img-wrap">
                  {img ? (
                    <img src={img} alt={p.name} />
                  ) : (
                    <PackageOpen size={36} color="var(--text-muted)" />
                  )}
                  <span
                    className={`badge ${outOfStock ? 'badge-danger' : 'badge-success'}`}
                    style={{ position: 'absolute', top: 10, right: 10 }}
                  >
                    {outOfStock ? 'Bitib' : `Stok: ${p.stock}`}
                  </span>
                </div>
                <div className="product-body">
                  {p.category && (
                    <span className="badge badge-muted" style={{ alignSelf: 'flex-start' }}>
                      {p.category.name}
                    </span>
                  )}
                  <div className="product-name">{p.name}</div>
                  <div className="product-desc">{p.description || 'Təsvir əlavə edilməyib.'}</div>
                  <div className="product-footer">
                    <span className="price">{Number(p.price).toFixed(2)} ₼</span>
                    <button
                      className="btn btn-primary btn-sm"
                      disabled={outOfStock}
                      onClick={() => onAddToCart(p)}
                    >
                      <ShoppingCart size={14} /> Səbətə at
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {meta.totalPages > 1 && (
        <div style={{ display: 'flex', justifyContent: 'center', gap: 10, marginTop: 20 }}>
          <button
            className="btn btn-secondary btn-sm"
            disabled={meta.currentPage <= 0}
            onClick={() => changePage(meta.currentPage - 1)}
          >
            Əvvəlki
          </button>
          <button
            className="btn btn-secondary btn-sm"
            disabled={meta.currentPage + 1 >= meta.totalPages}
            onClick={() => changePage(meta.currentPage + 1)}
          >
            Növbəti
          </button>
        </div>
      )}
    </div>
  );
}
