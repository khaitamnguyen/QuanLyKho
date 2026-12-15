import React, { useState } from 'react';
import { Boxes, LockKeyhole, UserRound } from 'lucide-react';

export default function Login({ onLogin, error, loading }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');

  const submit = event => {
    event.preventDefault();
    onLogin(username.trim(), password);
  };

  return (
    <div className="login-screen">
      <form className="login-card" onSubmit={submit}>
        <h1>KT WAREHOUSE</h1>
        <p className="login-subtitle">Hệ thống quản lý kho hàng</p>
        <label>Tên đăng nhập</label>
        <div className="login-input"><UserRound size={17} /><input value={username} onChange={e => setUsername(e.target.value)} placeholder="Nhập tên đăng nhập" autoComplete="username" required /></div>
        <label>Mật khẩu</label>
        <div className="login-input"><LockKeyhole size={17} /><input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Nhập mật khẩu" autoComplete="current-password" required /></div>
        {error && <div className="login-error">{error}</div>}
        <button className="login-submit" disabled={loading}>{loading ? 'Đang đăng nhập...' : 'Đăng nhập'}</button>
      </form>
    </div>
  );
}
