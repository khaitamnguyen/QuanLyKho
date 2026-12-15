import React, { useMemo, useState } from 'react';
import { Download, Package, PackagePlus, PackageMinus, Warehouse, Users, AlertTriangle, ClipboardList } from 'lucide-react';

const n = value => Number(value || 0);
const matchesPeriod = (text, period) => {
  if (period === 'all' || !text) return true;
  const parts = String(text).split('/');
  if (parts.length !== 3) return true;
  const now = new Date(); const month = Number(parts[1]); const year = Number(parts[2]);
  return period === 'month' ? month === now.getMonth() + 1 && year === now.getFullYear() : year === now.getFullYear();
};

export default function BaoCao({ data }) {
  const [period, setPeriod] = useState('month');
  const [reportTab, setReportTab] = useState('overview');
  const stock = data['Tồn kho'] || []; const items = data['Hàng hóa'] || [];
  const warehouses = data['Kho hàng'] || []; const suppliers = data['Nhà cung cấp'] || []; const customers = data['Khách hàng'] || [];
  const purchases = (data['Đơn mua hàng'] || []).filter(row => matchesPeriod(row[1], period));
  const sales = (data['Đơn bán hàng'] || []).filter(row => matchesPeriod(row[1], period));
  const receipts = (data['Phiếu nhập kho'] || []).filter(row => matchesPeriod(row[1], period));
  const issues = (data['Phiếu xuất kho'] || []).filter(row => matchesPeriod(row[1], period));
  const stocktakes = (data['Kiểm kê'] || []).filter(row => matchesPeriod(row[1], period));
  const totalOnHand = stock.reduce((sum, row) => sum + n(row[4]), 0);
  const totalReserved = stock.reduce((sum, row) => sum + n(row[5]), 0);
  const totalAvailable = stock.reduce((sum, row) => sum + n(row[6]), 0);
  const activeSuppliers = suppliers.filter(row => row[3] === 'Còn hoạt động').length;
  const activeCustomers = customers.filter(row => row[3] === 'Còn hoạt động').length;
  const warehouseSummary = useMemo(() => warehouses.map(warehouse => {
    const rows = stock.filter(row => row[2] === warehouse[0]);
    return { id: warehouse[0], name: warehouse[1], itemCount: rows.length, onHand: rows.reduce((sum,row)=>sum+n(row[4]),0), reserved: rows.reduce((sum,row)=>sum+n(row[5]),0), available: rows.reduce((sum,row)=>sum+n(row[6]),0) };
  }), [warehouses, stock]);
  const lowStock = stock.filter(row => n(row[6]) <= 10);
  const statusCount = rows => ({ pending: rows.filter(row => /chờ|đang/i.test(String(row[6] || row[5] || ''))).length, approved: rows.filter(row => /duyệt|hoàn thành|đã nhập|đã xuất/i.test(String(row[6] || row[5] || ''))).length });
  const purchaseStatus = statusCount(purchases); const salesStatus = statusCount(sales);
  const exportReport = () => {
    const lines = [['BÁO CÁO TỒN KHO'], ['Phạm vi', period === 'month' ? 'Tháng hiện tại' : period === 'year' ? 'Năm hiện tại' : 'Toàn bộ dữ liệu'], ['Tổng mặt hàng', items.length], ['Tổng số lượng tồn', totalOnHand], ['Số lượng giữ chỗ', totalReserved], ['Số lượng khả dụng', totalAvailable], [], ['Mã kho','Tên kho','Số mặt hàng','Tồn kho','Giữ chỗ','Khả dụng'], ...warehouseSummary.map(row => [row.id,row.name,row.itemCount,row.onHand,row.reserved,row.available])];
    const csv=lines.map(row=>row.map(value=>'"'+String(value??'').replaceAll('"','""')+'"').join(',')).join('\n');
    const link=document.createElement('a'); link.href=URL.createObjectURL(new Blob(['\ufeff'+csv],{type:'text/csv;charset=utf-8'})); link.download='bao-cao-ton-kho.csv'; link.click(); URL.revokeObjectURL(link.href);
  };
  const maxStock=Math.max(1,...warehouseSummary.map(row=>row.onHand));
  const tab=(key,label)=><button className={'report-tab '+(reportTab===key?'selected':'')} onClick={()=>setReportTab(key)}>{label}</button>;
  return <div className="report-page">
    <div className="heading report-heading"><div><h1>Báo cáo, thống kê</h1></div><div className="report-actions"><select value={period} onChange={event=>setPeriod(event.target.value)}><option value="month">Tháng hiện tại</option><option value="year">Năm hiện tại</option><option value="all">Toàn bộ</option></select><button className="primary" onClick={exportReport}><Download size={16}/> Xuất CSV</button></div></div>
    <div className="report-kpis">
      <div className="report-kpi"><span><Package size={18}/></span><small>Tổng mặt hàng</small><strong>{items.length}</strong></div>
      <div className="report-kpi"><span><Warehouse size={18}/></span><small>Tổng lượng tồn</small><strong>{totalOnHand.toLocaleString('vi-VN')}</strong></div>
      <div className="report-kpi"><span><PackagePlus size={18}/></span><small>Phiếu nhập</small><strong>{receipts.length}</strong><em>{purchases.length} đơn mua</em></div>
      <div className="report-kpi"><span><PackageMinus size={18}/></span><small>Phiếu xuất</small><strong>{issues.length}</strong><em>{sales.length} đơn bán</em></div>
    </div>
    <div className="report-tabs">{tab('overview','Tổng quan')}{tab('inventory','Tồn kho theo kho')}{tab('transactions','Nhập - xuất')}</div>
    {reportTab==='overview' && <><div className="report-grid"><section className="report-panel"><div className="report-panel-title"><div><h3>Tình hình tồn kho</h3><p>Tồn, giữ chỗ và khả dụng</p></div><Warehouse size={19}/></div><div className="inventory-summary"><div><span>Tồn thực tế</span><b>{totalOnHand.toLocaleString('vi-VN')}</b></div><div><span>Giữ chỗ</span><b>{totalReserved.toLocaleString('vi-VN')}</b></div><div><span>Khả dụng</span><b>{totalAvailable.toLocaleString('vi-VN')}</b></div></div></section><section className="report-panel"><div className="report-panel-title"><div><h3>Đối tác</h3><p>Nhà cung cấp và khách hàng</p></div><Users size={19}/></div><div className="partner-stats"><div><small>Nhà cung cấp hoạt động</small><strong>{activeSuppliers}</strong><span>/ {suppliers.length}</span></div><div><small>Khách hàng hoạt động</small><strong>{activeCustomers}</strong><span>/ {customers.length}</span></div></div></section></div>
      <section className="report-panel"><div className="report-panel-title"><div><h3>Tồn kho theo kho</h3><p>Tổng số lượng mỗi kho</p></div><Warehouse size={19}/></div>{warehouseSummary.map(row=><div className="warehouse-bar" key={row.id}><div className="warehouse-bar-label"><b>{row.name}</b><strong>{row.onHand.toLocaleString('vi-VN')}</strong></div><div className="bar-track"><i style={{width:`${row.onHand/maxStock*100}%`}}/></div><small>{row.itemCount} mặt hàng · Khả dụng {row.available.toLocaleString('vi-VN')}</small></div>)}{!warehouseSummary.length&&<p className="empty">Chưa có dữ liệu kho.</p>}</section>
      <section className="report-panel"><div className="report-panel-title"><div><h3>Cảnh báo tồn thấp</h3><p>Khả dụng không quá 10</p></div><AlertTriangle size={19}/></div>{lowStock.length?<div className="tablebox"><table><thead><tr><th>Mã hàng</th><th>Tên hàng</th><th>Kho</th><th>Tồn</th><th>Giữ chỗ</th><th>Khả dụng</th></tr></thead><tbody>{lowStock.map((row,index)=><tr key={`${row[0]}-${row[2]}-${index}`}>{[row[0],row[1],row[3],row[4],row[5],row[6]].map((value,i)=><td key={i}>{value}</td>)}</tr>)}</tbody></table></div>:<p className="report-empty">Không có mặt hàng nào đạt ngưỡng cảnh báo.</p>}</section></>}
    {reportTab==='inventory' && <section className="report-panel"><div className="report-panel-title"><div><h3>Chi tiết tồn kho</h3><p>Tồn kho theo mặt hàng và kho</p></div><ClipboardList size={19}/></div><div className="tablebox"><table><thead><tr><th>Mã hàng</th><th>Tên hàng</th><th>Mã kho</th><th>Tên kho</th><th>Tồn</th><th>Giữ chỗ</th><th>Khả dụng</th></tr></thead><tbody>{stock.map((row,index)=><tr key={`${row[0]}-${row[2]}-${index}`}>{row.map(value=><td key={`${row[0]}-${row[2]}-${String(value)}`}>{value}</td>)}</tr>)}</tbody></table></div><div className="report-total">Tổng cộng: <b>{totalOnHand}</b> tồn · <b>{totalReserved}</b> giữ chỗ · <b>{totalAvailable}</b> khả dụng</div></section>}
    {reportTab==='transactions' && <div className="report-grid"><section className="report-panel"><div className="report-panel-title"><div><h3>Mua hàng</h3><p>Trong phạm vi đã chọn</p></div><PackagePlus size={19}/></div><div className="transaction-number">{purchases.length}<small>đơn mua</small></div><div className="transaction-line"><span>Chờ xử lý / đang thực hiện</span><b>{purchaseStatus.pending}</b></div><div className="transaction-line"><span>Đã duyệt / hoàn tất</span><b>{purchaseStatus.approved}</b></div><div className="transaction-line"><span>Phiếu nhập kho</span><b>{receipts.length}</b></div></section><section className="report-panel"><div className="report-panel-title"><div><h3>Bán hàng</h3><p>Trong phạm vi đã chọn</p></div><PackageMinus size={19}/></div><div className="transaction-number">{sales.length}<small>đơn bán</small></div><div className="transaction-line"><span>Chờ xử lý / đang thực hiện</span><b>{salesStatus.pending}</b></div><div className="transaction-line"><span>Đã duyệt / hoàn tất</span><b>{salesStatus.approved}</b></div><div className="transaction-line"><span>Phiếu xuất kho</span><b>{issues.length}</b></div></section><section className="report-panel"><div className="report-panel-title"><div><h3>Kiểm kê</h3><p>Phiếu trong phạm vi</p></div><ClipboardList size={19}/></div><div className="transaction-number">{stocktakes.length}<small>phiếu kiểm kê</small></div><div className="transaction-line"><span>Đang kiểm / chờ duyệt</span><b>{stocktakes.filter(row=>/đang|chờ/i.test(String(row[5]))).length}</b></div></section></div>}
  </div>;
}
