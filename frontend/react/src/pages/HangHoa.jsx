import React, { useState } from 'react';
import CrudPage from './CrudPage';

export default function HangHoa(props) {
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState(false);
  const [maLoai, setMaLoai] = useState('');
  const [tenLoai, setTenLoai] = useState('');
  const categories = props.data?.__loaiHang || [];

  const openForm = (row = null) => {
    setEditing(Boolean(row));
    setMaLoai(row?.maLoai || '');
    setTenLoai(row?.tenLoai || '');
    setShowForm(true);
  };
  const save = async event => {
    event.preventDefault();
    if (!maLoai.trim() || !tenLoai.trim()) return;
    try {
      await props.onSaveCategory({ maLoai: maLoai.trim(), tenLoai: tenLoai.trim() }, editing);
      setShowForm(false); setMaLoai(''); setTenLoai('');
    } catch (error) { window.alert(error.message); }
  };

  return <>
    <section className="category-manager">
      <div className="category-heading"><div><h2>Loại hàng</h2></div>
        {props.canAdd && <button className="light small" onClick={() => openForm()}>+ Thêm loại hàng</button>}
      </div>
      {showForm && <form className="category-form" onSubmit={save}>
        <label>Mã loại<input value={maLoai} disabled={editing} onChange={e => setMaLoai(e.target.value)} required /></label>
        <label>Tên loại<input value={tenLoai} onChange={e => setTenLoai(e.target.value)} required /></label>
        <div className="category-actions"><button type="button" className="light small" onClick={() => setShowForm(false)}>Hủy</button><button className="primary small">Lưu loại hàng</button></div>
      </form>}
      <div className="tablebox"><table><thead><tr><th>Mã loại</th><th>Tên loại</th>{props.canEdit && <th>Thao tác</th>}</tr></thead>
        <tbody>{categories.map(row => <tr key={row.maLoai}><td>{row.maLoai}</td><td>{row.tenLoai}</td>{props.canEdit && <td className="row-actions"><button className="edit" onClick={() => openForm(row)}>Sửa</button><button className="delete" onClick={() => props.onDeleteCategory(row.maLoai)}>Xóa</button></td>}</tr>)}
          {!categories.length && <tr><td colSpan={props.canEdit ? 3 : 2} className="empty">Chưa có loại hàng.</td></tr>}</tbody>
      </table></div>
    </section>
    <CrudPage {...props} page="Hàng hóa" />
  </>;
}
