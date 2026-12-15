import React from 'react';
import { Menu, LogOut } from 'lucide-react';

export default function Header({ page, user, onOpenMenu, onLogout }) {
  return (
    <header>
      <button className="hamb" onClick={onOpenMenu}><Menu /></button>
      <span>Hệ thống　/　{page}</span>
      <span className="user">{user.name} · {user.role} <button className="header-logout" onClick={onLogout}><LogOut size={15}/> Đăng xuất</button></span>
    </header>
  );
}
