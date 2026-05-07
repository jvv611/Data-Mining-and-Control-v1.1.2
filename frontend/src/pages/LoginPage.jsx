import { useState } from 'react';

const API = '/api/auth';

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [msg, setMsg] = useState('');

  async function onSubmit(e) {
    e.preventDefault();
    setMsg('');
    try {
      const res = await fetch(`${API}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const data = await res.json();
      if (!res.ok) {
        setMsg(data.error || '登录失败');
        return;
      }
      setMsg('登录成功，Token 已返回（可写入 localStorage）');
      if (data.token) {
        localStorage.setItem('token', data.token);
      }
    } catch (err) {
      setMsg('网络错误：请确认网关(8080)与 auth-service(8081)已启动');
    }
  }

  return (
    <main style={{ maxWidth: 360, margin: '48px auto', fontFamily: 'system-ui' }}>
      <h2>账号登录</h2>
      <p style={{ color: '#666', fontSize: 14 }}>对接独立 auth-service 的 /api/auth/login</p>
      <form onSubmit={onSubmit}>
        <div style={{ marginBottom: 12 }}>
          <label>用户名</label>
          <input value={username} onChange={(e) => setUsername(e.target.value)} style={{ width: '100%' }} />
        </div>
        <div style={{ marginBottom: 12 }}>
          <label>密码</label>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} style={{ width: '100%' }} />
        </div>
        <button type="submit">登录</button>
      </form>
      {msg && <p style={{ marginTop: 16 }}>{msg}</p>}
    </main>
  );
}
