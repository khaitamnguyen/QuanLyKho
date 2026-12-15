package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "LoaiHang")
public class LoaiHang {

    @Id
    @Column(name = "MaLoai", length = 20)
    private String maLoai;

    @Column(name = "TenLoai", length = 100, nullable = false)
    private String tenLoai;

    public LoaiHang() {
    }

    public String getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(String maLoai) {
        this.maLoai = maLoai;
    }

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }
}
