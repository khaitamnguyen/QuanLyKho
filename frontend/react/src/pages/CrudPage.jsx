import React, { useMemo, useState } from 'react';
import { Plus, Search, Download, Eye } from 'lucide-react';
import DataForm from '../components/DataForm';
import DataTable from '../components/DataTable';

const approvalConfig = { 'Đơn mua hàng': {status:6, author:4, approver:5, lines:8}, 'Đơn bán hàng': {status:6, author:4, approver:5, lines:8}, 'Phiếu nhập kho': {status:5, author:3, approver:4, lines:6}, 'Phiếu xuất kho': {status:5, author:3, approver:4, lines:6}, 'Kiểm kê': {status:5, author:3, approver:4, lines:7} };
function Details({page,row,columns,onClose,data,onSaveStocktake,onSubmitStocktake}){
 const cfg=approvalConfig[page]; let lines=[]; if(cfg)try{lines=JSON.parse(row[cfg.lines]||'[]')}catch{}
 const author=cfg?(data['Người dùng']||[]).find(u=>u[0]===row[cfg.author]):null;
 const approver=cfg?(data['Người dùng']||[]).find(u=>u[0]===row[cfg.approver]):null;
 const total=lines.reduce((sum,line)=>sum+Number(line.qty||0)*Number(line.price||0),0);
 const [actual,setActual]=useState(()=>Object.fromEntries(lines.map(line=>[line.lineId,String(line.actualQty??'')])));
 const isStocktake=page==='Kiểm kê';
 const saveStocktake=async()=>{
   for(const line of lines){
     const value=actual[line.lineId];
     if(value==='' || value===undefined || Number(value)<0){window.alert('Vui lòng nhập số lượng thực tế cho tất cả hàng hóa.');return;}
   }
   try{for(const line of lines)await onSaveStocktake(line.lineId,Number(actual[line.lineId]));window.alert('Đã lưu số lượng kiểm kê.');return true;}
   catch(error){window.alert(error.message);return false;}
 };
 const submitStocktake=async()=>{
   try{const saved=await saveStocktake();if(!saved)return;await onSubmitStocktake(row[0]);onClose();}
   catch(error){window.alert(error.message);}
 };
 return <div className="modal-backdrop" onClick={onClose}><section className="details-modal" onClick={e=>e.stopPropagation()}><div className="modal-title"><h2>Chi tiết {page.toLowerCase()}</h2><button className="light" onClick={onClose}>Đóng</button></div>
 <div className="detail-grid">{columns.map((column,index)=>{if(cfg&&[cfg.author,cfg.approver,cfg.status,cfg.lines].includes(index))return null;return <div key={column}><small>{column}</small><b>{row[index]||'—'}</b></div>})}
 {cfg&&<><div><small>Mã người lập</small><b>{row[cfg.author]||'—'}</b></div><div><small>Tên người lập</small><b>{author?.[2]||'—'}</b></div><div><small>Mã người duyệt</small><b>{row[cfg.approver]||'—'}</b></div><div><small>Tên người duyệt</small><b>{approver?.[2]||'—'}</b></div><div><small>Trạng thái</small><b>{row[cfg.status]||'—'}</b></div></>}
 </div>
 {isStocktake && <div className="details-lines"><h3>Chi tiết kiểm kê</h3><div className="tablebox"><table><thead><tr><th>Mã hàng</th><th>Tên hàng</th><th>Số lượng hệ thống</th><th>Số lượng thực tế</th><th>Chênh lệch</th></tr></thead><tbody>
 {lines.map(line=><tr key={line.lineId}><td>{line.product}</td><td>{line.name}</td><td>{line.systemQty}</td><td>{row[5]==='Đang kiểm'?<input type="number" min="0" value={actual[line.lineId]??''} onChange={event=>setActual(old=>({...old,[line.lineId]:event.target.value}))}/>:line.actualQty??'—'}</td><td>{line.delta??'—'}</td></tr>)}
 </tbody></table></div>
 {row[5]==='Đang kiểm' && <div className="form-actions"><button className="light" onClick={saveStocktake}>Lưu số lượng</button><button className="primary" onClick={submitStocktake}>Gửi duyệt</button></div>}
 </div>}
 {!isStocktake && cfg&&<div className="details-lines"><h3>Chi tiết hàng hóa</h3>{lines.length?<table><thead><tr><th>Mã hàng</th><th>Tên hàng</th><th>ĐVT</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead><tbody>{lines.map((line,i)=>{const prod=(data['Hàng hóa']||[]).find(x=>x[2]===line.product);return <tr key={i}><td>{line.product}</td><td>{prod?.[3]||line.name||'—'}</td><td>{prod?.[4]||line.unit||'—'}</td><td>{line.qty}</td><td>{Number(line.price||0).toLocaleString('vi-VN')}</td><td>{(Number(line.qty||0)*Number(line.price||0)).toLocaleString('vi-VN')}</td></tr>})}</tbody></table>:<p className="empty">Chứng từ chưa có dữ liệu dòng hàng.</p>}<div className="detail-total">Tổng tiền: {total.toLocaleString('vi-VN')} đ</div></div>}
 </section></div>;
}
export default function CrudPage({ page,data,columns,description,query,setQuery,adding,setAdding,form,setForm,onAdd,onDelete,onEdit,canEdit,canAdd=canEdit,editing,user,onApprove,onSaveStocktake,onSubmitStocktake }){
 const [detail,setDetail]=useState(null);const rows=data[page]||[];const filtered=useMemo(()=>rows.filter(row=>row.join(' ').toLowerCase().includes(query.toLowerCase())),[rows,query]);
 const exportCsv=()=>{const csv=[columns,...filtered].map(row=>row.map(v=>'"'+String(v??'').replaceAll('"','""')+'"').join(',')).join('\n');const link=document.createElement('a');link.href=URL.createObjectURL(new Blob(['\ufeff'+csv],{type:'text/csv;charset=utf-8'}));link.download=`${page.toLowerCase().replaceAll(' ','-')}.csv`;link.click();URL.revokeObjectURL(link.href)};
 const approval=approvalConfig[page];const roleCode=String(user?.roleCode||'').toLowerCase();const canApprove=approval&&(user?.role==='Quản lý kho'||user?.role==='Quản trị viên'||roleCode==='m'||roleCode==='a'||roleCode==='admin');
 const detailButton=(row)=><button className="light small" onClick={()=>setDetail(row)}><Eye size={14}/> Xem chi tiết</button>;
 return <>
 <div className="heading"><div><h1>{page}</h1><p>{description}</p></div>{canAdd&&<button className="primary" onClick={()=>setAdding(!adding)}><Plus size={16}/> Thêm mới</button>}</div>
 {adding&&<DataForm page={page} columns={columns} form={form} setForm={setForm} onSubmit={onAdd} onCancel={()=>setAdding(false)} data={data} editing={editing} user={user}/>}
 <div className="tools"><div className="search"><Search size={16}/><input placeholder="Tìm kiếm..." value={query} onChange={e=>setQuery(e.target.value)}/></div><button className="light" onClick={exportCsv}><Download size={16}/> Xuất </button></div>
 {canApprove?<div className="table-wrap"><table><thead><tr>{columns.map(col=><th key={col}>{col}</th>)}<th>Chi tiết</th><th>Thao tác duyệt</th></tr></thead><tbody>{filtered.map(row=><tr key={row[0]}>{columns.map((col,i)=><td key={i}>{row[i]||'—'}</td>)}<td>{detailButton(row)}</td><td>{row[approval.status]==='Chờ duyệt'?<div className="row-actions"><button className="primary small" onClick={()=>onApprove(page,row[0],'approve')}>Duyệt</button><button className="danger small" onClick={()=>onApprove(page,row[0],'reject')}>Từ chối</button></div>:<span className="muted">Đã xử lý</span>}</td></tr>)}{!filtered.length&&<tr><td colSpan={columns.length+2} className="empty">Không có dữ liệu</td></tr>}</tbody></table></div>:<DataTable page={page} columns={columns} rows={filtered} onDelete={onDelete} onEdit={onEdit} onDetail={setDetail} canEdit={canEdit && !['Phiếu nhập kho','Phiếu xuất kho','Kiểm kê'].includes(page)} canDelete={canEdit && ['Phiếu nhập kho','Phiếu xuất kho','Kiểm kê'].includes(page) ? true : canEdit}/>}<p className="count">Hiển thị {filtered.length}/{rows.length} bản ghi</p>
 {detail&&<Details page={page} row={detail} columns={columns} onClose={()=>setDetail(null)} data={data} onSaveStocktake={onSaveStocktake} onSubmitStocktake={onSubmitStocktake}/>}
 </>;
}
