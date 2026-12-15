import React from 'react';
import { Pencil, Trash2, Eye } from 'lucide-react';
export default function DataTable({ page, columns, rows, onDelete, onEdit, onDetail, canEdit, canDelete = canEdit }) {
  const keyIndex = page === 'Hàng hóa' ? 2 : 0;
  return <div className="tablebox"><table>
    <thead><tr>{columns.map(column => <th key={column}>{column}</th>)}<th>Chi tiết</th>{(canEdit || canDelete) && <th>Thao tác</th>}</tr></thead>
    <tbody>{rows.map(row => <tr key={row[keyIndex]}>
      {columns.map((column,index) => <td key={index}>
        {column.includes('Trạng thái') || column.includes('Tình trạng') ? <span className={'status ' + (String(row[index]).includes('Chờ') || String(row[index]).includes('Đang kiểm') ? 'warn' : String(row[index]).includes('Khóa') || String(row[index]).includes('Từ chối') ? 'bad' : '')}>{row[index] || '—'}</span> : (row[index] || '—')}
      </td>)}
      <td><button className="light small" onClick={()=>onDetail(row)}><Eye size={14}/> Xem</button></td>
      {(canEdit || canDelete) && <td className="row-actions">{canEdit && <button className="edit" title="Sửa" onClick={()=>onEdit(row)}><Pencil size={15}/></button>}{canDelete && <button className="delete" title="Xóa" onClick={()=>onDelete(row[keyIndex])}><Trash2 size={15}/></button>}</td>}
    </tr>)}
    {!rows.length && <tr><td colSpan={columns.length+1+((canEdit || canDelete)?1:0)} className="empty">Không có dữ liệu</td></tr>}</tbody></table></div>;
}
