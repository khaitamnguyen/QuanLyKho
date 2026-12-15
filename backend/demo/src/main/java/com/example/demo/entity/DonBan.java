package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "DonBan")
public class DonBan {

    @Id
    @Column(name = "MaDonBan", length = 20)
    private String maDonBan;

    @CreationTimestamp
    @Column(name = "NgayLap", nullable = false, updatable = false)
    private LocalDateTime ngayLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKho", nullable = false)
    private Kho kho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiLap", nullable = false)
    private NguoiDung nguoiLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiDuyet")
    private NguoiDung nguoiDuyet;

    @Column(name = "TrangThai", length = 30, nullable = false)
    private String trangThai = TrangThai.CHO_DUYET;

    @Column(name = "LyDo", length = 500)
    private String lyDo;

    public DonBan() {
    }

    public String getMaDonBan() {
        return maDonBan;
    }

    public void setMaDonBan(String maDonBan) {
        this.maDonBan = maDonBan;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public Kho getKho() {
        return kho;
    }

    public void setKho(Kho kho) {
        this.kho = kho;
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

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }
}
