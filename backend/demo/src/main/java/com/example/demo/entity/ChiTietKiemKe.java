package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ChiTietKiemKe")
public class ChiTietKiemKe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTKiemKe")
    private Integer maCTKiemKe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKiemKe", nullable = false)
    private KiemKe kiemKe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaHang", nullable = false)
    private HangHoa hangHoa;

    @Column(name = "SoLuongHeThong", nullable = false)
    private Integer soLuongHeThong;

    @Column(name = "SoLuongThucTe")
    private Integer soLuongThucTe;

    @Column(name = "ChenhLech", insertable = false, updatable = false)
    private Integer chenhLech;

    public ChiTietKiemKe() {
    }

    public Integer getMaCTKiemKe() {
        return maCTKiemKe;
    }

    public void setMaCTKiemKe(Integer maCTKiemKe) {
        this.maCTKiemKe = maCTKiemKe;
    }

    public KiemKe getKiemKe() {
        return kiemKe;
    }

    public void setKiemKe(KiemKe kiemKe) {
        this.kiemKe = kiemKe;
    }

    public HangHoa getHangHoa() {
        return hangHoa;
    }

    public void setHangHoa(HangHoa hangHoa) {
        this.hangHoa = hangHoa;
    }

    public Integer getSoLuongHeThong() {
        return soLuongHeThong;
    }

    public void setSoLuongHeThong(Integer soLuongHeThong) {
        this.soLuongHeThong = soLuongHeThong;
    }

    public Integer getSoLuongThucTe() {
        return soLuongThucTe;
    }

    public void setSoLuongThucTe(Integer soLuongThucTe) {
        this.soLuongThucTe = soLuongThucTe;
    }

    public Integer getChenhLech() {
        return chenhLech;
    }
}
