package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "HangHoa")
public class HangHoa {

    @Id
    @Column(name = "MaHang", length = 20)
    private String maHang;

    @Column(name = "TenHang", length = 200, nullable = false)
    private String tenHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaLoai", nullable = false)
    private LoaiHang loaiHang;

    @Column(name = "DonViTinh", length = 30, nullable = false)
    private String donViTinh;

    @Column(name = "TinhTrang", nullable = false)
    private Boolean tinhTrang = true;

    public HangHoa() {
    }

    public String getMaHang() {
        return maHang;
    }

    public void setMaHang(String maHang) {
        this.maHang = maHang;
    }

    public String getTenHang() {
        return tenHang;
    }

    public void setTenHang(String tenHang) {
        this.tenHang = tenHang;
    }

    public LoaiHang getLoaiHang() {
        return loaiHang;
    }

    public void setLoaiHang(LoaiHang loaiHang) {
        this.loaiHang = loaiHang;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public Boolean getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(Boolean tinhTrang) {
        this.tinhTrang = tinhTrang;
    }
}
