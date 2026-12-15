package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ChiTietPhieuXuat")
public class ChiTietPhieuXuat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTPhieuXuat")
    private Integer maCTPhieuXuat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhieuXuat", nullable = false)
    private PhieuXuat phieuXuat;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaCTDonBan", nullable = false, unique = true)
    private ChiTietDonBan chiTietDonBan;

    @Column(name = "SoLuongThucXuat", nullable = false)
    private Integer soLuongThucXuat;

    public ChiTietPhieuXuat() {
    }

    public Integer getMaCTPhieuXuat() {
        return maCTPhieuXuat;
    }

    public void setMaCTPhieuXuat(Integer maCTPhieuXuat) {
        this.maCTPhieuXuat = maCTPhieuXuat;
    }

    public PhieuXuat getPhieuXuat() {
        return phieuXuat;
    }

    public void setPhieuXuat(PhieuXuat phieuXuat) {
        this.phieuXuat = phieuXuat;
    }

    public ChiTietDonBan getChiTietDonBan() {
        return chiTietDonBan;
    }

    public void setChiTietDonBan(ChiTietDonBan chiTietDonBan) {
        this.chiTietDonBan = chiTietDonBan;
    }

    public Integer getSoLuongThucXuat() {
        return soLuongThucXuat;
    }

    public void setSoLuongThucXuat(Integer soLuongThucXuat) {
        this.soLuongThucXuat = soLuongThucXuat;
    }
}
