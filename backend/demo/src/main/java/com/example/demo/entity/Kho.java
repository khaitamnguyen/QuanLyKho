package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Kho")
public class Kho {

    @Id
    @Column(name = "MaKho", length = 20)
    private String maKho;

    @Column(name = "TenKho", length = 100, nullable = false)
    private String tenKho;

    @Column(name = "DiaChi", length = 200)
    private String diaChi;

    @Column(name = "TinhTrang", nullable = false)
    private Boolean tinhTrang = true;

    public Kho() {
    }

    public String getMaKho() {
        return maKho;
    }

    public void setMaKho(String maKho) {
        this.maKho = maKho;
    }

    public String getTenKho() {
        return tenKho;
    }

    public void setTenKho(String tenKho) {
        this.tenKho = tenKho;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public Boolean getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(Boolean tinhTrang) {
        this.tinhTrang = tinhTrang;
    }
}
