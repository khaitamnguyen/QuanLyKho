package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "NhaCungCap")
public class NhaCungCap {

    @Id
    @Column(name = "MaNCC", length = 20)
    private String maNCC;

    @Column(name = "TenNCC", length = 150, nullable = false)
    private String tenNCC;

    @Column(name = "SoDienThoai", length = 20)
    private String soDienThoai;

    @Column(name = "TinhTrang", nullable = false)
    private Boolean tinhTrang = true;

    public NhaCungCap() {
    }

    public String getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(String maNCC) {
        this.maNCC = maNCC;
    }

    public String getTenNCC() {
        return tenNCC;
    }

    public void setTenNCC(String tenNCC) {
        this.tenNCC = tenNCC;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public Boolean getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(Boolean tinhTrang) {
        this.tinhTrang = tinhTrang;
    }
}
