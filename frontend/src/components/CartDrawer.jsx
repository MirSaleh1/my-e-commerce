import React, { useState } from 'react';
import { X, Plus, Minus, Trash2, CheckCircle2 } from 'lucide-react';
import { api } from '../api/client';

export default function CartDrawer({
  open,
  onClose,
  cart,
  onUpdateQty,
  onRemove,
  onClear,
  user,
  notify,
  onOrderCreated,
}) {
  const [shippingAddress, setShippingAddress] = useState('Bakı, Nizami küçəsi 42');
  const [loading, setLoading] = useState(false);

  if (!open) return null;

  const total = cart.reduce((sum, item) => sum + Number(item.product.price) * item.quantity, 0);

  async function handleCheckout(e) {
    e.preventDefault();
    if (cart.length === 0) return;
    setLoading(true);
    try {
      const payload = {
        shippingAddress,
        items: cart.map((c) => ({
          productId: c.product.id,
          quantity: c.quantity,
        })),
      };
      const order = await api.createOrder(payload);
      notify('success', `Sifariş yaradıldı! #${order.orderNumber}`);
      onClear();
      onClose();
      onOrderCreated();
    } catch (err) {
      notify('error', `Sifariş xətası: ${err.message}`);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="drawer-backdrop" onClick={onClose}>
      <div className="drawer" onClick={(e) => e.stopPropagation()}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h3 style={{ fontSize: 17 }}>Səbət ({cart.length})</h3>
          <button className="btn btn-secondary btn-sm" onClick={onClose}>
            <X size={16} />
          </button>
        </div>

        <div className="drawer-items">
          {cart.length === 0 ? (
            <div className="empty-state">Səbətin boşdur.</div>
          ) : (
            cart.map(({ product, quantity }) => (
              <div className="cart-item" key={product.id}>
                <div style={{ flex: 1 }}>
                  <div style={{ fontWeight: 600, fontSize: 14 }}>{product.name}</div>
                  <div style={{ fontSize: 12.5, color: 'var(--text-muted)' }}>
                    {Number(product.price).toFixed(2)} ₼ × {quantity} ={' '}
                    <b>{(Number(product.price) * quantity).toFixed(2)} ₼</b>
                  </div>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 5 }}>
                  <button
                    className="btn btn-secondary btn-sm"
                    onClick={() => onUpdateQty(product.id, quantity - 1)}
                  >
                    <Minus size={13} />
                  </button>
                  <span style={{ minWidth: 22, textAlign: 'center', fontSize: 13 }}>{quantity}</span>
                  <button
                    className="btn btn-secondary btn-sm"
                    onClick={() => onUpdateQty(product.id, quantity + 1)}
                  >
                    <Plus size={13} />
                  </button>
                  <button
                    className="btn btn-danger btn-sm"
                    onClick={() => onRemove(product.id)}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              </div>
            ))
          )}
        </div>

        <form onSubmit={handleCheckout} style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }}>
          <div className="form-group">
            <label>Çatdırılma ünvanı</label>
            <input
              required
              value={shippingAddress}
              onChange={(e) => setShippingAddress(e.target.value)}
              placeholder="Ünvanı yaz..."
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12, fontSize: 15 }}>
            <span>Cəmi məbləğ:</span>
            <b style={{ color: '#a5b4fc', fontSize: 18 }}>{total.toFixed(2)} ₼</b>
          </div>

          {!user && (
            <div style={{ fontSize: 12, color: '#fcd34d', marginBottom: 10 }}>
              ⚠️ Giriş etməmisən — düyməyə bassan Gateway <b>401 Unauthorized</b> qaytaracaq (bunu da test edə bilərsən!).
            </div>
          )}

          <button
            className="btn btn-primary"
            type="submit"
            disabled={loading || cart.length === 0}
            style={{ width: '100%' }}
          >
            <CheckCircle2 size={16} />
            {loading ? 'Göndərilir...' : 'Sifarişi Təsdiqlə (POST /api/orders)'}
          </button>
        </form>
      </div>
    </div>
  );
}
