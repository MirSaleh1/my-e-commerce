import React, { useEffect, useState } from 'react';
import { RefreshCw, XCircle, Package } from 'lucide-react';
import { api } from '../api/client';

const STATUS_BADGE = {
  CREATED: 'badge-primary',
  CONFIRMED: 'badge-success',
  CANCELLED: 'badge-danger',
  SHIPPED: 'badge-warning',
  DELIVERED: 'badge-success',
};

export default function OrdersSection({ user, notify }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [onlyMine, setOnlyMine] = useState(true);
  const [statusFilter, setStatusFilter] = useState('');

  async function loadOrders(mine = onlyMine, status = statusFilter) {
    setLoading(true);
    try {
      const params = { size: 20 };
      if (mine && user?.userId) params.userId = user.userId;
      if (status) params.status = status;
      const res = await api.getOrders(params);
      setOrders(res.orders || []);
    } catch (err) {
      notify('error', `Sifarişlər yüklənmədi: ${err.message}`);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (user) loadOrders();
  }, [user]);

  async function handleCancel(orderNumber) {
    if (!confirm(`#${orderNumber} sifarişini ləğv etmək istəyirsən?`)) return;
    try {
      await api.cancelOrder(orderNumber);
      notify('success', `Sifariş #${orderNumber} ləğv edildi (Stok bərpa + Kafka event)!`);
      loadOrders();
    } catch (err) {
      notify('error', err.message);
    }
  }

  return (
    <div className="card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap', marginBottom: 16 }}>
        <div className="card-title" style={{ marginBottom: 0 }}>
          <Package size={18} /> Sifarişlər (`GET /api/orders`)
        </div>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
          <select
            style={{ width: 'auto' }}
            value={onlyMine ? 'mine' : 'all'}
            onChange={(e) => {
              const val = e.target.value === 'mine';
              setOnlyMine(val);
              loadOrders(val, statusFilter);
            }}
          >
            <option value="mine">Yalnız mənim sifarişlərim</option>
            <option value="all">Bütün sifarişlər</option>
          </select>

          <select
            style={{ width: 'auto' }}
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              loadOrders(onlyMine, e.target.value);
            }}
          >
            <option value="">Status: Hamısı</option>
            <option value="CREATED">CREATED</option>
            <option value="CONFIRMED">CONFIRMED</option>
            <option value="CANCELLED">CANCELLED</option>
          </select>

          <button className="btn btn-secondary btn-sm" onClick={() => loadOrders()} disabled={loading}>
            <RefreshCw size={14} /> Yenilə
          </button>
        </div>
      </div>

      {!user && (
        <div style={{ fontSize: 13, color: '#fcd34d', marginBottom: 12 }}>
          ⚠️ Sifarişləri görmək üçün əvvəlcə daxil ol (və ya "Yenilə" basıb 401 cavabını yoxla).
        </div>
      )}

      {orders.length === 0 ? (
        <div className="empty-state">
          {loading ? 'Yüklənir...' : 'Hələ sifariş yoxdur.'}
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {orders.map((o) => (
            <div
              key={o.id}
              style={{
                background: 'var(--surface-2)',
                border: '1px solid var(--border)',
                borderRadius: 10,
                padding: 14,
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <span className="mono" style={{ fontWeight: 700, color: '#a5b4fc' }}>
                    {o.orderNumber}
                  </span>
                  <span className={`badge ${STATUS_BADGE[o.status] || 'badge-muted'}`}>
                    {o.status}
                  </span>
                  <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                    {o.customerEmail}
                  </span>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                  <b style={{ fontSize: 16 }}>{Number(o.totalPrice).toFixed(2)} ₼</b>
                  {o.status !== 'CANCELLED' && (
                    <button
                      className="btn btn-danger btn-sm"
                      onClick={() => handleCancel(o.orderNumber)}
                    >
                      <XCircle size={14} /> Ləğv et
                    </button>
                  )}
                </div>
              </div>

              <div style={{ fontSize: 12.5, color: 'var(--text-muted)', marginTop: 6 }}>
                Ünvan: {o.shippingAddress} • Tarix:{' '}
                {o.createdAt ? new Date(o.createdAt).toLocaleString() : '—'}
              </div>

              {o.items && o.items.length > 0 && (
                <div className="table-wrap" style={{ marginTop: 10 }}>
                  <table>
                    <thead>
                      <tr>
                        <th>Məhsul</th>
                        <th>Vahid qiymət</th>
                        <th>Say</th>
                        <th>Cəmi</th>
                      </tr>
                    </thead>
                    <tbody>
                      {o.items.map((item) => (
                        <tr key={item.id}>
                          <td>{item.productName}</td>
                          <td>{Number(item.unitPrice).toFixed(2)} ₼</td>
                          <td>{item.quantity}</td>
                          <td>{(Number(item.unitPrice) * item.quantity).toFixed(2)} ₼</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
