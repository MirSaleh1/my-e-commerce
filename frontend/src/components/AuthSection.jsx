import React, { useState } from 'react';
import { KeyRound, UserPlus, Mail, RefreshCw, LogOut, ShieldCheck, Copy } from 'lucide-react';
import { api, getTokens } from '../api/client';

export default function AuthSection({ user, onAuthSuccess, onLogout, notify }) {
  const [mode, setMode] = useState('login'); // login | register | forgot | reset
  const [loading, setLoading] = useState(false);

  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [regForm, setRegForm] = useState({ name: '', email: '', password: '' });
  const [forgotEmail, setForgotEmail] = useState('');
  const [resetForm, setResetForm] = useState({ email: '', code: '', password: '' });

  const tokens = getTokens();

  async function handleLogin(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await api.login(loginForm);
      onAuthSuccess(res);
      notify('success', 'Uğurla daxil oldun!');
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleRegister(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await api.register(regForm);
      onAuthSuccess(res);
      notify('success', 'Qeydiyyat tamamlandı və giriş edildi!');
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleForgot(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await api.forgotPassword(forgotEmail);
      notify('success', '6 rəqəmli kod Kafka → notification-service vasitəsilə göndərildi!');
      setResetForm((prev) => ({ ...prev, email: forgotEmail }));
      setMode('reset');
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleReset(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await api.resetPassword(resetForm);
      notify('success', 'Şifrə yeniləndi! İndi yeni şifrə ilə daxil ola bilərsən.');
      setLoginForm({ email: resetForm.email, password: '' });
      setMode('login');
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleRefresh() {
    if (!tokens.refreshToken) return notify('error', 'Refresh token tapılmadı');
    setLoading(true);
    try {
      const res = await api.refresh(tokens.refreshToken);
      onAuthSuccess(res);
      notify('success', 'Access & Refresh tokenlər uğurla yeniləndi!');
    } catch (err) {
      notify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  function copyToken(val, label) {
    navigator.clipboard.writeText(val);
    notify('info', `${label} kopyalandı`);
  }

  return (
    <div className="grid-2">
      <div className="card">
        <div className="nav-tabs" style={{ marginBottom: 18 }}>
          <button
            className={`nav-tab ${mode === 'login' ? 'active' : ''}`}
            onClick={() => setMode('login')}
          >
            Giriş
          </button>
          <button
            className={`nav-tab ${mode === 'register' ? 'active' : ''}`}
            onClick={() => setMode('register')}
          >
            Qeydiyyat
          </button>
          <button
            className={`nav-tab ${mode === 'forgot' ? 'active' : ''}`}
            onClick={() => setMode('forgot')}
          >
            Şifrəni Unutdum
          </button>
          <button
            className={`nav-tab ${mode === 'reset' ? 'active' : ''}`}
            onClick={() => setMode('reset')}
          >
            Kodu Təsdiqlə
          </button>
        </div>

        {mode === 'login' && (
          <form onSubmit={handleLogin}>
            <div className="card-title">
              <KeyRound size={18} /> Hesaba Giriş (`POST /api/v1/auth/login`)
            </div>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                required
                placeholder="user@example.com"
                value={loginForm.email}
                onChange={(e) => setLoginForm({ ...loginForm, email: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Şifrə</label>
              <input
                type="password"
                required
                placeholder="••••••"
                value={loginForm.password}
                onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
              />
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
              {loading ? 'Yoxlanılır...' : 'Daxil ol'}
            </button>
          </form>
        )}

        {mode === 'register' && (
          <form onSubmit={handleRegister}>
            <div className="card-title">
              <UserPlus size={18} /> Yeni Hesab (`POST /api/v1/auth/register`)
            </div>
            <div className="form-group">
              <label>Ad Soyad</label>
              <input
                required
                placeholder="Mirsaleh"
                value={regForm.name}
                onChange={(e) => setRegForm({ ...regForm, name: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                required
                placeholder="user@example.com"
                value={regForm.email}
                onChange={(e) => setRegForm({ ...regForm, email: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Şifrə (minimum 6 simvol)</label>
              <input
                type="password"
                required
                minLength={6}
                placeholder="••••••"
                value={regForm.password}
                onChange={(e) => setRegForm({ ...regForm, password: e.target.value })}
              />
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
              {loading ? 'Yaradılır...' : 'Qeydiyyatdan keç'}
            </button>
          </form>
        )}

        {mode === 'forgot' && (
          <form onSubmit={handleForgot}>
            <div className="card-title">
              <Mail size={18} /> Şifrə Bərpa Kodu (`POST /api/v1/auth/forgot-password`)
            </div>
            <p style={{ fontSize: 13, color: 'var(--text-muted)', marginBottom: 14 }}>
              Email yazanda <b>user-service</b> 6 rəqəmli kod yaradıb Kafka <code>user-password-reset-requested</code> topic-inə atır, <b>notification-service</b> isə email göndərir.
            </p>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                required
                placeholder="user@example.com"
                value={forgotEmail}
                onChange={(e) => setForgotEmail(e.target.value)}
              />
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
              {loading ? 'Göndərilir...' : 'Bərpa kodu göndər'}
            </button>
          </form>
        )}

        {mode === 'reset' && (
          <form onSubmit={handleReset}>
            <div className="card-title">
              <KeyRound size={18} /> Yeni Şifrə (`POST /api/v1/auth/reset-password`)
            </div>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                required
                value={resetForm.email}
                onChange={(e) => setResetForm({ ...resetForm, email: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Email-ə gələn 6 rəqəmli kod</label>
              <input
                required
                placeholder="123456"
                value={resetForm.code}
                onChange={(e) => setResetForm({ ...resetForm, code: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Yeni şifrə (min 6 simvol)</label>
              <input
                type="password"
                required
                minLength={6}
                value={resetForm.password}
                onChange={(e) => setResetForm({ ...resetForm, password: e.target.value })}
              />
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
              {loading ? 'Yenilənir...' : 'Şifrəni yenilə'}
            </button>
          </form>
        )}
      </div>

      {/* JWT Inspector Card */}
      <div className="card">
        <div className="card-title">
          <ShieldCheck size={18} /> Aktiv Sessiya & JWT Payload
        </div>

        {!user ? (
          <div className="empty-state">
            <p>Hazırda giriş edilməyib.</p>
            <p style={{ fontSize: 12.5, marginTop: 6 }}>
              Sol tərəfdən qeydiyyatdan keç və ya daxil ol. Tokenin içindəki <code>userId</code>, <code>sub</code> və <code>role</code> claim-lərini burada canlı görəcəksən.
            </p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <div className="table-wrap">
              <table>
                <tbody>
                  <tr>
                    <th>Email (sub)</th>
                    <td className="mono">{user.sub}</td>
                  </tr>
                  <tr>
                    <th>User ID (claim)</th>
                    <td className="mono">{user.userId}</td>
                  </tr>
                  <tr>
                    <th>Role (claim)</th>
                    <td>
                      <span
                        className={`badge ${
                          user.role === 'ROLE_ADMIN' ? 'badge-warning' : 'badge-success'
                        }`}
                      >
                        {user.role}
                      </span>
                    </td>
                  </tr>
                  <tr>
                    <th>Token Type</th>
                    <td className="mono">{user.token_type || 'ACCESS'}</td>
                  </tr>
                  <tr>
                    <th>Bitmə vaxtı (exp)</th>
                    <td className="mono">
                      {user.exp ? new Date(user.exp * 1000).toLocaleString() : '—'}
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 6 }}>
              <button className="btn btn-secondary btn-sm" onClick={handleRefresh} disabled={loading}>
                <RefreshCw size={14} /> Tokeni Yenilə (Refresh)
              </button>
              <button
                className="btn btn-secondary btn-sm"
                onClick={() => copyToken(tokens.accessToken, 'Access Token')}
              >
                <Copy size={14} /> Access JWT
              </button>
              <button className="btn btn-danger btn-sm" onClick={onLogout}>
                <LogOut size={14} /> Çıxış (Revoke)
              </button>
            </div>

            <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 6 }}>
              💡 Admin əməliyyatlarını (məhsul/kateqoriya yaratmaq) test etmək üçün DB-də istifadəçinin rolunu <code>ROLE_ADMIN</code> edib yenidən login ola bilərsən, ya da <code>ROLE_USER</code> ilə <b>403 Forbidden</b> cavabını yoxlaya bilərsən.
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
