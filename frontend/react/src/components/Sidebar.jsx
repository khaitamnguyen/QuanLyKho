import React from 'react';
import { X, LogOut } from 'lucide-react';

export default function Sidebar({ page, menu, onNavigate, mobile, setMobile, user, onLogout }) {
  return (
    <aside className={'sidebar ' + (mobile ? 'open' : '')}>
      <div className="brand">
        <b className="mark">KTW</b>
        <div><strong>KT WAREHOUSE</strong><small>Quản lý kho hàng</small></div>
        <button className="close" onClick={() => setMobile(false)}><X /></button>
      </div>
      <label className="navlabel">CHỨC NĂNG</label>
      {menu.map(([name, Icon]) => (
        <button key={name} className={'nav ' + (page === name ? 'active' : '')} onClick={() => onNavigate(name)}>
          <Icon size={18} />{name}
        </button>
      ))}
      <div className="account">
        <b>{user.name.slice(0, 1)}</b>
        <span><strong>{user.name}</strong><small>{user.role}</small></span>
      </div>
    </aside>
  );
}
