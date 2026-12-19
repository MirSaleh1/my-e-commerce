import React, { useState } from 'react';
import { Terminal, ChevronUp, ChevronDown, Trash2 } from 'lucide-react';

export default function ApiLogBar({ logs, onClear }) {
  const [open, setOpen] = useState(false);
  const last = logs[0];

  return (
    <div className="api-log-bar">
      <div className="api-log-header" onClick={() => setOpen((o) => !o)}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <Terminal size={15} color="#a5b4fc" />
          <b>Canlı API Inspector</b>
          <span className="badge badge-muted">{logs.length} sorğu</span>
          {last && (
            <span className="mono" style={{ color: 'var(--text-muted)' }}>
              Son: <b style={{ color: last.ok ? '#6ee7b7' : '#fca5a5' }}>{last.status}</b> {last.method}{' '}
              {last.path} ({last.duration}ms)
            </span>
          )}
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          {logs.length > 0 && (
            <button
              className="btn btn-secondary btn-sm"
              onClick={(e) => {
                e.stopPropagation();
                onClear();
              }}
            >
              <Trash2 size={12} /> Təmizlə
            </button>
          )}
          {open ? <ChevronDown size={16} /> : <ChevronUp size={16} />}
        </div>
      </div>

      {open && (
        <div className="api-log-body">
          {logs.length === 0 ? (
            <div style={{ fontSize: 12.5, color: 'var(--text-muted)' }}>Hələ API sorğusu göndərilməyib.</div>
          ) : (
            logs.map((log) => (
              <details className="api-log-row" key={log.id}>
                <summary>
                  <span style={{ color: 'var(--text-muted)' }}>[{log.time}]</span>
                  <span className={`badge ${log.ok ? 'badge-success' : 'badge-danger'}`}>
                    {log.status}
                  </span>
                  <b style={{ color: '#a5b4fc' }}>{log.method}</b>
                  <span>{log.baseUrl}{log.path}</span>
                  <span style={{ marginLeft: 'auto', color: 'var(--text-muted)' }}>
                    {log.duration}ms
                  </span>
                </summary>
                <pre>{JSON.stringify(log.response, null, 2)}</pre>
              </details>
            ))
          )}
        </div>
      )}
    </div>
  );
}
