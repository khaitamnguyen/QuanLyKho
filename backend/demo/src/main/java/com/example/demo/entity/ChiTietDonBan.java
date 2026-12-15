package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ChiTietDonBan")
public class ChiTietDonBan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTDonBan")
    private Integer maCTDonBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonBan", nullable = false)
    private DonBan donBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaHang", nullable = false)
    private HangHoa hangHoa;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    @Column(name = "DonGia", precision = 18, scale = 2, nullable = false)
    private BigDecimal donGia;

    public ChiTietDonBan() {
    }

    public Integer getMaCTDonBan() {
        return maCTDonBan;
    }

    public void setMaCTDonBan(Integer maCTDonBan) {
        this.maCTDonBan = maCTDonBan;
    }

    public DonBan getDonBan() {
        return donBan;
    }

    public void setDonBan(DonBan donBan) {
        this.donBan = donBan;
    }

    public HangHoa getHangHoa() {
        return hangHoa;
    }

    public void setHangHoa(HangHoa hangHoa) {
        this.hangHoa = hangHoa;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }
}
