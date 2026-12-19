import React from 'react';
import {
  ShoppingBag,
  Store,
  Package,
  Shield,
  User,
  ShoppingCart,
  LogOut,
  Server,
} from 'lucide-react';

export default function Navbar({
  activeTab,
  setActiveTab,
  user,
  cartCount,
  onOpenCart,
  onLogout,
  baseUrl,
  onChangeBaseUrl,
}) {
  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="brand" onClick={() => setActiveTab('shop')} style={{ cursor: 'pointer' }}>
          <div className="brand-icon">
            <ShoppingBag size={18} />
          </div>
          <div>
            <div>My E-Commerce</div>
            <div style={{ fontSize: 11, color: 'var(--text-muted)', fontWeight: 400 }}>
              Microservices v1.0
            </div>
          </div>
        </div>

        <nav className="nav-tabs">
          <button
            className={`nav-tab ${activeTab === 'shop' ? 'active' : ''}`}
            onClick={() => setActiveTab('shop')}
          >
            <Store size={15} /> Mağaza
          </button>
          <button
            className={`nav-tab ${activeTab === 'orders' ? 'active' : ''}`}
            onClick={() => setActiveTab('orders')}
          >
            <Package size={15} /> Sifarişlər
          </button>
          <button
            className={`nav-tab ${activeTab === 'admin' ? 'active' : ''}`}
            onClick={() => setActiveTab('admin')}
          >
            <Shield size={15} /> Admin Panel
          </button>
          <button
            className={`nav-tab ${activeTab === 'auth' ? 'active' : ''}`}
            onClick={() => setActiveTab('auth')}
          >
            <User size={15} /> {user ? 'Hesab / JWT' : 'Giriş / Qeydiyyat'}
          </button>
        </nav>

        <div className="nav-actions">
          <div style={{ display: 'flex', alignItems: 'center', gap: 6 }} title="API Gateway / Nginx ünvanı">
            <Server size={14} color="var(--text-muted)" />
            <select
              className="endpoint-select"
              value={baseUrl}
              onChange={(e) => onChangeBaseUrl(e.target.value)}
            >
              <option value="http://localhost">Nginx (:80)</option>
              <option value="http://localhost:8080">Gateway (:8080)</option>
            </select>
          </div>

          <button className="btn btn-secondary btn-sm" onClick={onOpenCart}>
            <ShoppingCart size={15} />
            Səbət
            {cartCount > 0 && <span className="badge badge-primary">{cartCount}</span>}
          </button>

          {user ? (
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span
                className={`badge ${
                  user.role === 'ROLE_ADMIN' ? 'badge-warning' : 'badge-success'
                }`}
              >
                {user.role === 'ROLE_ADMIN' ? 'ADMIN' : 'USER'}
              </span>
              <button className="btn btn-danger btn-sm" onClick={onLogout} title="Çıxış">
                <LogOut size={14} />
              </button>
            </div>
          ) : (
            <button className="btn btn-primary btn-sm" onClick={() => setActiveTab('auth')}>
              Daxil ol
            </button>
          )}
        </div>
      </div>
    </header>
  );
}
