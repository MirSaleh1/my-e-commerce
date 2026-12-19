import React, { useEffect, useState } from 'react';
import {
  api,
  clearTokens,
  decodeJwt,
  getBaseUrl,
  getTokens,
  saveTokens,
  setBaseUrl,
  subscribeApiLogs,
} from './api/client';
import Navbar from './components/Navbar';
import ShopSection from './components/ShopSection';
import OrdersSection from './components/OrdersSection';
import AdminSection from './components/AdminSection';
import AuthSection from './components/AuthSection';
import CartDrawer from './components/CartDrawer';
import ApiLogBar from './components/ApiLogBar';

export default function App() {
  const [activeTab, setActiveTab] = useState('shop');
  const [baseUrl, setBaseUrlState] = useState(getBaseUrl());
  const [user, setUser] = useState(() => decodeJwt(getTokens().accessToken));
  const [categories, setCategories] = useState([]);
  const [cart, setCart] = useState([]);
  const [cartOpen, setCartOpen] = useState(false);
  const [toasts, setToasts] = useState([]);
  const [logs, setLogs] = useState([]);

  function notify(type, message) {
    const id = `${Date.now()}-${Math.random()}`;
    setToasts((prev) => [...prev, { id, type, message }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4000);
  }

  useEffect(() => {
    return subscribeApiLogs((entry) => {
      setLogs((prev) => [entry, ...prev].slice(0, 50));
    });
  }, []);

  async function loadCategories() {
    try {
      const data = await api.getCategories();
      setCategories(Array.isArray(data) ? data : []);
    } catch {
      // visible in ApiLogBar
    }
  }

  useEffect(() => {
    loadCategories();
  }, [baseUrl]);

  function handleChangeBaseUrl(url) {
    setBaseUrl(url);
    setBaseUrlState(url);
    notify('info', `API ünvanı dəyişdirildi: ${url}`);
  }

  function handleAuthSuccess(tokenResponse) {
    saveTokens(tokenResponse);
    setUser(decodeJwt(tokenResponse.accessToken));
  }

  async function handleLogout() {
    const { refreshToken } = getTokens();
    try {
      if (refreshToken) await api.logout(refreshToken);
    } catch {
      // still clear locally
    } finally {
      clearTokens();
      setUser(null);
      notify('info', 'Çıxış edildi (Refresh token revoke olundu)');
    }
  }

  function handleAddToCart(product) {
    setCart((prev) => {
      const existing = prev.find((i) => i.product.id === product.id);
      if (existing) {
        return prev.map((i) =>
          i.product.id === product.id ? { ...i, quantity: i.quantity + 1 } : i
        );
      }
      return [...prev, { product, quantity: 1 }];
    });
    notify('success', `"${product.name}" səbətə əlavə olundu`);
  }

  function handleUpdateQty(productId, qty) {
    if (qty <= 0) {
      setCart((prev) => prev.filter((i) => i.product.id !== productId));
      return;
    }
    setCart((prev) =>
      prev.map((i) => (i.product.id === productId ? { ...i, quantity: qty } : i))
    );
  }

  const cartCount = cart.reduce((sum, i) => sum + i.quantity, 0);

  return (
    <>
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        user={user}
        cartCount={cartCount}
        onOpenCart={() => setCartOpen(true)}
        onLogout={handleLogout}
        baseUrl={baseUrl}
        onChangeBaseUrl={handleChangeBaseUrl}
      />

      <main className="container">
        {activeTab === 'shop' && (
          <ShopSection
            key={baseUrl}
            categories={categories}
            onAddToCart={handleAddToCart}
            notify={notify}
          />
        )}
        {activeTab === 'orders' && <OrdersSection user={user} notify={notify} />}
        {activeTab === 'admin' && (
          <AdminSection
            user={user}
            categories={categories}
            onCategoriesChanged={loadCategories}
            notify={notify}
          />
        )}
        {activeTab === 'auth' && (
          <AuthSection
            user={user}
            onAuthSuccess={handleAuthSuccess}
            onLogout={handleLogout}
            notify={notify}
          />
        )}
      </main>

      <CartDrawer
        open={cartOpen}
        onClose={() => setCartOpen(false)}
        cart={cart}
        onUpdateQty={handleUpdateQty}
        onRemove={(id) => setCart((prev) => prev.filter((i) => i.product.id !== id))}
        onClear={() => setCart([])}
        user={user}
        notify={notify}
        onOrderCreated={() => setActiveTab('orders')}
      />

      <div className="toast-container">
        {toasts.map((t) => (
          <div key={t.id} className={`toast ${t.type}`}>
            {t.message}
          </div>
        ))}
      </div>

      <ApiLogBar logs={logs} onClear={() => setLogs([])} />
    </>
  );
}
