package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "PhieuNhap")
public class PhieuNhap {

    @Id
    @Column(name = "MaPhieuNhap", length = 20)
    private String maPhieuNhap;

    @CreationTimestamp
    @Column(name = "NgayLap", nullable = false, updatable = false)
    private LocalDateTime ngayLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonMua", nullable = false)
    private DonMua donMua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiLap", nullable = false)
    private NguoiDung nguoiLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiDuyet")
    private NguoiDung nguoiDuyet;

    @Column(name = "TrangThai", length = 30, nullable = false)
    private String trangThai = TrangThai.CHO_DUYET;

    public PhieuNhap() {
    }

    public String getMaPhieuNhap() {
        return maPhieuNhap;
    }

    public void setMaPhieuNhap(String maPhieuNhap) {
        this.maPhieuNhap = maPhieuNhap;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public DonMua getDonMua() {
        return donMua;
    }

    public void setDonMua(DonMua donMua) {
        this.donMua = donMua;
    }

    public NguoiDung getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(NguoiDung nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public NguoiDung getNguoiDuyet() {
        return nguoiDuyet;
    }

    public void setNguoiDuyet(NguoiDung nguoiDuyet) {
        this.nguoiDuyet = nguoiDuyet;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
