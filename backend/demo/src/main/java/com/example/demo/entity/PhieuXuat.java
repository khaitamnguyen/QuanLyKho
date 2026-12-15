package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "PhieuXuat")
public class PhieuXuat {

    @Id
    @Column(name = "MaPhieuXuat", length = 20)
    private String maPhieuXuat;

    @CreationTimestamp
    @Column(name = "NgayLap", nullable = false, updatable = false)
    private LocalDateTime ngayLap;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonBan", nullable = false, unique = true)
    private DonBan donBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiLap", nullable = false)
    private NguoiDung nguoiLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiDuyet")
    private NguoiDung nguoiDuyet;

    @Column(name = "TrangThai", length = 30, nullable = false)
    private String trangThai = TrangThai.CHO_DUYET;

    public PhieuXuat() {
    }

    public String getMaPhieuXuat() {
        return maPhieuXuat;
    }

    public void setMaPhieuXuat(String maPhieuXuat) {
        this.maPhieuXuat = maPhieuXuat;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public DonBan getDonBan() {
        return donBan;
    }

    public void setDonBan(DonBan donBan) {
        this.donBan = donBan;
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
