package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ChiTietDonMua")
public class ChiTietDonMua {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTDonMua")
    private Integer maCTDonMua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonMua", nullable = false)
    private DonMua donMua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaHang", nullable = false)
    private HangHoa hangHoa;

    @Column(name = "SoLuongDat", nullable = false)
    private Integer soLuongDat;

    @Column(name = "SoLuongDaNhan", nullable = false)
    private Integer soLuongDaNhan = 0;

    @Column(name = "DonGia", precision = 18, scale = 2, nullable = false)
    private BigDecimal donGia;

    public ChiTietDonMua() {
    }

    public Integer getMaCTDonMua() {
        return maCTDonMua;
    }

    public void setMaCTDonMua(Integer maCTDonMua) {
        this.maCTDonMua = maCTDonMua;
    }

    public DonMua getDonMua() {
        return donMua;
    }

    public void setDonMua(DonMua donMua) {
        this.donMua = donMua;
    }

    public HangHoa getHangHoa() {
        return hangHoa;
    }

    public void setHangHoa(HangHoa hangHoa) {
        this.hangHoa = hangHoa;
    }

    public Integer getSoLuongDat() {
        return soLuongDat;
    }

    public void setSoLuongDat(Integer soLuongDat) {
        this.soLuongDat = soLuongDat;
    }

    public Integer getSoLuongDaNhan() {
        return soLuongDaNhan;
    }

    public void setSoLuongDaNhan(Integer soLuongDaNhan) {
        this.soLuongDaNhan = soLuongDaNhan;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }
}
