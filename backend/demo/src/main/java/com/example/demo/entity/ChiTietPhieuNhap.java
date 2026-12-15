package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ChiTietPhieuNhap")
public class ChiTietPhieuNhap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTPhieuNhap")
    private Integer maCTPhieuNhap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhieuNhap", nullable = false)
    private PhieuNhap phieuNhap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaCTDonMua", nullable = false)
    private ChiTietDonMua chiTietDonMua;

    @Column(name = "SoLuongThucNhan", nullable = false)
    private Integer soLuongThucNhan;

    @Column(name = "GhiChuTinhTrang", length = 200)
    private String ghiChuTinhTrang;

    public ChiTietPhieuNhap() {
    }

    public Integer getMaCTPhieuNhap() {
        return maCTPhieuNhap;
    }

    public void setMaCTPhieuNhap(Integer maCTPhieuNhap) {
        this.maCTPhieuNhap = maCTPhieuNhap;
    }

    public PhieuNhap getPhieuNhap() {
        return phieuNhap;
    }

    public void setPhieuNhap(PhieuNhap phieuNhap) {
        this.phieuNhap = phieuNhap;
    }

    public ChiTietDonMua getChiTietDonMua() {
        return chiTietDonMua;
    }

    public void setChiTietDonMua(ChiTietDonMua chiTietDonMua) {
        this.chiTietDonMua = chiTietDonMua;
    }

    public Integer getSoLuongThucNhan() {
        return soLuongThucNhan;
    }

    public void setSoLuongThucNhan(Integer soLuongThucNhan) {
        this.soLuongThucNhan = soLuongThucNhan;
    }

    public String getGhiChuTinhTrang() {
        return ghiChuTinhTrang;
    }

    public void setGhiChuTinhTrang(String ghiChuTinhTrang) {
        this.ghiChuTinhTrang = ghiChuTinhTrang;
    }
}
