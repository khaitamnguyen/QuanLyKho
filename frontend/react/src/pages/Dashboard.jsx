import React from 'react';

export default function Dashboard({ data, onNavigate, menu }) {
  const items = data['Hàng hóa'] || [];
  const warehouses = data['Kho hàng'] || [];
  const purchases = data['Đơn mua hàng'] || [];
  const stock = data['Tồn kho'] || [];
  const totalOnHand = stock.reduce((sum, row) => sum + Number(row[4] || 0), 0);
  const totalAvailable = stock.reduce((sum, row) => sum + Number(row[6] || 0), 0);
  const stats = [
    ['Mặt hàng', items.length, 'Hàng hóa'],
    ['Nhóm hàng', new Set(items.map(row => row[0])).size, 'Hàng hóa'],
    ['Kho hàng', warehouses.length, 'Kho hàng'],
    ['Đơn mua hàng', purchases.length, 'Đơn mua hàng']
  ];
  return <>
    <div className="heading"><div><h1>Tổng quan</h1><p>Tình hình hoạt động kho hàng</p></div></div>
    <div className="stats">{stats.map(([label, value, target]) => <button className="stat" key={label} onClick={() => onNavigate(target)}><small>{label}</small><b>{value}</b><span>Xem chi tiết →</span></button>)}</div>
    <section className="panel"><h3>Chức năng hệ thống</h3><div className="quick">{menu.filter(([name]) => name !== 'Tổng quan').map(([name, Icon]) => <button key={name} onClick={() => onNavigate(name)}><Icon size={18} />{name}</button>)}</div></section>
    <section className="panel"><h3>Tình trạng tồn kho</h3><div className="stock-summary"><b>Tồn thực tế: {totalOnHand.toLocaleString('vi-VN')}</b><b>Khả dụng: {totalAvailable.toLocaleString('vi-VN')}</b></div>
      {stock.map(row => <div className="stock" key={`${row[0]}-${row[2]}`}><span>{row[0]} · {row[1]}<small>{row[3]} · Tồn {row[4]} · Giữ chỗ {row[5]}</small></span><b>{Number(row[6]) > 0 ? `Khả dụng ${row[6]}` : 'Hết hàng'}</b></div>)}
      {!stock.length && <p className="empty">Chưa có dữ liệu tồn kho.</p>}
    </section>
  </>;
}
