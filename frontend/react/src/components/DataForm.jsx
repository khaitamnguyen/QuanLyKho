import React, { useEffect, useMemo, useState } from 'react';

const dropdownFields = {
  'Hàng hóa': { 0: 'Loại hàng', 5: 'Tình trạng' },
  'Kho hàng': { 3: 'Tình trạng' },
  'Nhà cung cấp': { 3: 'Tình trạng' },
  'Khách hàng': { 3: 'Tình trạng' },
  'Người dùng': { 3: 'Vai trò', 4: 'Trạng thái' },
  'Đơn mua hàng': { 2: 'Nhà cung cấp', 3: 'Kho hàng' },
  'Phiếu nhập kho': { 2: 'Đơn mua hàng' },
  'Đơn bán hàng': { 2: 'Khách hàng', 3: 'Kho hàng' },
  'Phiếu xuất kho': { 2: 'Đơn bán hàng' },
  'Kiểm kê': { 2: 'Kho hàng' }
};
const staticOptions = {
  'Tình trạng': ['Còn hoạt động', 'Ngừng hoạt động'],
  'Trạng thái': ['Hoạt động', 'Đã khóa'],
};

function optionsFor(kind, data) {
  if (staticOptions[kind]) return staticOptions[kind];
  const rows = {
    'Loại hàng': (data['__loaiHang'] || []).map(row => ({ value: row.maLoai, label: row.tenLoai })),
    'Vai trò': data.__vaiTro || [],
    'Nhà cung cấp': (data['Nhà cung cấp'] || []).filter(row => row[3] !== 'Ngừng hoạt động').map(row => ({ value: row[1], label: row[1] })),
    'Khách hàng': (data['Khách hàng'] || []).filter(row => row[3] !== 'Ngừng hoạt động').map(row => ({ value: row[1], label: row[1] })),
    'Kho hàng': (data['Kho hàng'] || []).filter(row => row[3] !== 'Ngừng hoạt động').map(row => ({ value: row[1], label: row[1] })),
    'Đơn mua hàng': (data['Đơn mua hàng'] || []).filter(row => row[6] === 'Đã duyệt' || row[6] === 'Đang nhập').filter(row => !(data['Phiếu nhập kho'] || []).some(slip => slip[2] === row[0] && slip[5] === 'Chờ duyệt')).map(row => ({ value: row[0], label: row[0] })),
    'Đơn bán hàng': (data['Đơn bán hàng'] || []).filter(row => row[6] === 'Đã duyệt').filter(row => !(data['Phiếu xuất kho'] || []).some(slip => slip[2] === row[0])).map(row => ({ value: row[0], label: row[0] }))
  };
  return rows[kind] || [];
}

const orderPages = ['Đơn mua hàng', 'Đơn bán hàng'];
const slipPages = ['Phiếu nhập kho', 'Phiếu xuất kho'];

export default function DataForm({ page, columns, form, setForm, onSubmit, onCancel, data, editing, user }) {
  const [lines, setLines] = useState([{ product: '', qty: '', price: '' }]);
  const [slipLines, setSlipLines] = useState([]);
  const lineMode = orderPages.includes(page);
  const slipMode = slipPages.includes(page);
  const categoryRows = data.__loaiHang || [];

  useEffect(() => {
    if (lineMode && editing) {
      try { const current = JSON.parse(form[8] || '[]'); setLines(current.length ? current : [{ product: '', qty: '', price: '' }]); }
      catch { setLines([{ product: '', qty: '', price: '' }]); }
    } else if (lineMode) setLines([{ product: '', qty: '', price: '' }]);
  }, [editing, form[0], page]);

  const selectedSource = useMemo(() => {
    const sourcePage = page === 'Phiếu nhập kho' ? 'Đơn mua hàng' : 'Đơn bán hàng';
    return (data[sourcePage] || []).find(row => row[0] === form[2]);
  }, [page, form[2], data]);

  useEffect(() => {
    if (!slipMode || !selectedSource) { setSlipLines([]); return; }
    try {
      const parsed = JSON.parse(selectedSource[8] || '[]');
      setSlipLines(parsed.map(line => ({ ...line, qty: page === 'Phiếu nhập kho' ? line.qty : line.qty, note: line.note || '' })));
    } catch { setSlipLines([]); }
  }, [slipMode, selectedSource, page]);

  const productOptions = (data['Hàng hóa'] || []).filter(row => row[5] !== 'Ngừng hoạt động');
  const updateLine = (index, key, value) => setLines(old => old.map((line, i) => i === index ? { ...line, [key]: value } : line));
  const updateSlipLine = (index, key, value) => setSlipLines(old => old.map((line, i) => i === index ? { ...line, [key]: value } : line));
  const submit = event => {
    if (lineMode && !lines.some(line => line.product && Number(line.qty) > 0 && Number(line.price) > 0)) {
      event.preventDefault(); window.alert('Đơn mua/bán cần ít nhất một dòng hàng có số lượng và đơn giá hợp lệ.'); return;
    }
    if (slipMode && (!selectedSource || !slipLines.length)) {
      event.preventDefault(); window.alert('Vui lòng chọn đơn nguồn có chi tiết hàng hóa.'); return;
    }
    if (slipMode && slipLines.some(line => !line.lineId || Number(line.qty) <= 0)) {
      event.preventDefault(); window.alert('Chi tiết phiếu phải có mã dòng nguồn và số lượng lớn hơn 0.'); return;
    }
    onSubmit(event, lineMode ? lines.filter(line => line.product && Number(line.qty) > 0) : (slipMode ? slipLines : undefined));
  };

  const creatorIndex = ({ 'Đơn mua hàng': 4, 'Đơn bán hàng': 4, 'Phiếu nhập kho': 3, 'Phiếu xuất kho': 3, 'Kiểm kê': 3 })[page];
  const managedFields = page === 'Đơn mua hàng' || page === 'Đơn bán hàng' ? [5, 6] : slipMode ? [3, 4, 5] : page === 'Kiểm kê' ? [3, 4, 5, 6] : [];
  const dateField = column => /Ngày lập|Thời điểm/.test(column);

  return <form className="form form-wide" onSubmit={submit}>
    <div className="form-grid">
      {columns.map((column, index) => {
        if (managedFields.includes(index)) return null;
        const isCreator = index === creatorIndex;
        const kind = dropdownFields[page]?.[index];
        const options = kind ? optionsFor(kind, data || {}) : [];
        const isKey = page === 'Hàng hóa' ? index === 2 : index === 0;
        const isSystemDate = dateField(column);
        const optional = isSystemDate || (page === 'Kho hàng' && index === 2) || ((page === 'Nhà cung cấp' || page === 'Khách hàng') && index === 2) || ((orderPages.includes(page)) && index === 7);
        const value = form[index] ?? '';
        if (isSystemDate) return <label key={column}>{column}<input readOnly value={value || 'Tự động tạo khi lưu'} /></label>;
        if (isCreator) return <label key={column}>{column}<input readOnly className="readonly-field" value={`${user?.userId || ''} - ${user?.name || ''}`} /></label>;
        if (page === 'Hàng hóa' && index === 1) {
          const category = categoryRows.find(row => row.maLoai === form[0]);
          return <label key={column}>{column}<input readOnly value={category?.tenLoai || value || ''} /></label>;
        }
        if (kind) return <label key={column}>{column}
          <select required={!optional && !(page === 'Người dùng' && index === 4) && !isKey} disabled={isKey && editing} value={value} onChange={event => {
            const next = event.target.value;
            setForm(current => ({ ...current, [index]: next, ...(page === 'Hàng hóa' && index === 0 ? { 1: categoryRows.find(row => row.maLoai === next)?.tenLoai || '' } : {}) }));
          }}>
            <option value="">-- Chọn {column.toLowerCase()} --</option>
            {options.map(option => typeof option === 'string'
              ? <option key={option} value={option}>{option}</option>
              : <option key={option.value} value={option.value}>{option.label}</option>)}
          </select>
        </label>;
        return <label key={column}>{column}
          <input required={!optional} readOnly={isKey && editing} type={/Số lượng|Đơn giá|Chênh lệch/.test(column) ? 'number' : 'text'} step={/Đơn giá/.test(column) ? '0.01' : undefined} min={/Số lượng/.test(column) ? '0' : /Đơn giá/.test(column) ? '0.01' : undefined} value={value} onChange={event => setForm(current => ({ ...current, [index]: event.target.value }))} placeholder={`Nhập ${column.toLowerCase()}`} />
        </label>;
      })}
      {page === 'Người dùng' && <label>Mật khẩu {editing ? '(để trống nếu không đổi)' : ''}<input type="password" value={form[5] || ''} required={!editing} autoComplete="new-password" onChange={event => setForm(current => ({ ...current, 5: event.target.value }))} placeholder={editing ? 'Nhập mật khẩu mới nếu cần' : 'Tạo mật khẩu đăng nhập'} /></label>}
    </div>

    {lineMode && <section className="lines-editor"><h3>Chi tiết hàng hóa trong đơn</h3>
      {lines.map((line, index) => <div className="line-grid" key={index}>
        <label>Mã hàng - Tên hàng<select required value={line.product} onChange={event => updateLine(index, 'product', event.target.value)}><option value="">-- Chọn hàng hóa --</option>{productOptions.map(row => <option key={row[2]} value={row[2]}>{row[2]} - {row[3]} ({row[4]})</option>)}</select></label>
        <label>Số lượng<input required type="number" min="1" value={line.qty} onChange={event => updateLine(index, 'qty', event.target.value)} /></label>
        <label>Đơn giá<input required type="number" min="0.01" step="0.01" value={line.price} onChange={event => updateLine(index, 'price', event.target.value)} /></label>
        <button type="button" className="danger small" onClick={() => setLines(old => old.filter((_, i) => i !== index))} disabled={lines.length === 1}>Xóa dòng</button>
      </div>)}
      <button type="button" className="light small" onClick={() => setLines(old => [...old, { product: '', qty: '', price: '' }])}>+ Thêm dòng hàng</button>
      <p className="line-total">Tổng tiền: {lines.reduce((sum, line) => sum + Number(line.qty || 0) * Number(line.price || 0), 0).toLocaleString('vi-VN')} đ</p>
    </section>}

    {slipMode && <section className="lines-editor">
      {!selectedSource && <p>Chọn đơn nguồn để tải các dòng hàng còn phải nhận hoặc phải xuất.</p>}
      {slipLines.map((line, index) => <div className="line-grid" key={line.lineId || index}>
        <label>Hàng hóa<input readOnly value={`${line.product || ''} - ${line.name || ''}`} /></label>
        <label>Số lượng {page === 'Phiếu nhập kho' ? 'thực nhận' : 'thực xuất'}<input type="number" min="1" max={line.qty} value={line.qty} onChange={event => updateSlipLine(index, 'qty', event.target.value)} /></label>
        {page === 'Phiếu nhập kho' && <label>Ghi chú tình trạng<input value={line.note || ''} onChange={event => updateSlipLine(index, 'note', event.target.value)} /></label>}
      </div>)}
      {slipLines.length === 0 && selectedSource && <p>Đơn nguồn chưa có chi tiết phù hợp.</p>}
    </section>}

    <div className="form-actions"><button type="button" className="light" onClick={onCancel}>Hủy</button><button className="primary">{editing ? 'Lưu thay đổi' : 'Lưu'}</button></div>
    
  </form>;
}
