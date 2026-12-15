package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "TonKho", uniqueConstraints = @UniqueConstraint(columnNames = { "MaHang", "MaKho" }))
public class TonKho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTonKho")
    private Integer maTonKho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaHang", nullable = false)
    private HangHoa hangHoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKho", nullable = false)
    private Kho kho;

    @Column(name = "SoLuongTon", nullable = false)
    private Integer soLuongTon = 0;

    @Column(name = "SoLuongGiuCho", nullable = false)
    private Integer soLuongGiuCho = 0;

    public TonKho() {
    }

    public Integer getMaTonKho() {
        return maTonKho;
    }

    public void setMaTonKho(Integer maTonKho) {
        this.maTonKho = maTonKho;
    }

    public HangHoa getHangHoa() {
        return hangHoa;
    }

    public void setHangHoa(HangHoa hangHoa) {
        this.hangHoa = hangHoa;
    }

    public Kho getKho() {
        return kho;
    }

    public void setKho(Kho kho) {
        this.kho = kho;
    }

    public Integer getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(Integer soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public Integer getSoLuongGiuCho() {
        return soLuongGiuCho;
    }

    public void setSoLuongGiuCho(Integer soLuongGiuCho) {
        this.soLuongGiuCho = soLuongGiuCho;
    }

    public int getSoLuongKhaDung() {
        return soLuongTon - soLuongGiuCho;
    }
}
