package com.example.demo.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.entity.TonKho;
import com.example.demo.entity.HangHoa;
import com.example.demo.entity.Kho;

import com.example.demo.repository.TonKhoRepository;
import com.example.demo.repository.HangHoaRepository;
import com.example.demo.repository.KhoRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class TonKhoService {

    private final TonKhoRepository tonKhoRepository;
    private final HangHoaRepository hangHoaRepository;
    private final KhoRepository khoRepository;

    public TonKhoService(TonKhoRepository tonKhoRepository, HangHoaRepository hangHoaRepository,
            KhoRepository khoRepository) {
        this.tonKhoRepository = tonKhoRepository;
        this.hangHoaRepository = hangHoaRepository;
        this.khoRepository = khoRepository;
    }

    @Transactional
    public void nhapKho(String maHang, String maKho, int soLuong) {
        if (soLuong <= 0) {
            throw new RuntimeException("Số lượng nhập phải lớn hơn 0");
        }
        Optional<TonKho> ketQua = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(maHang, maKho);
        if (ketQua.isPresent()) {
            TonKho tonKho = ketQua.get();
            tonKho.setSoLuongTon(tonKho.getSoLuongTon() + soLuong);
            tonKhoRepository.save(tonKho);
        } else {
            TonKho tonKho = new TonKho();
            HangHoa hangHoa = hangHoaRepository.getReferenceById(maHang);
            Kho kho = khoRepository.getReferenceById(maKho);
            tonKho.setHangHoa(hangHoa);
            tonKho.setKho(kho);
            tonKho.setSoLuongTon(soLuong);
            tonKho.setSoLuongGiuCho(0);
            tonKhoRepository.save(tonKho);
        }
    }

    @Transactional
    public void xuatKho(String maHang, String maKho, int soLuong) {
        if (soLuong <= 0) {
            throw new RuntimeException("Số lượng xuất phải lớn hơn 0");
        }
        Optional<TonKho> ketQua = tonKhoRepository.findByHangHoa_MaHangAndKho_MaKho(maHang, maKho);
        if (!ketQua.isPresent()) {
            throw new RuntimeException("Không tìm thấy thông tin tồn kho");
        }
        TonKho tonKho = ketQua.get();
        if (tonKho.getSoLuongGiuCho() < soLuong) {
            throw new RuntimeException("Số lượng giữ chỗ không đủ");
        }
        if (tonKho.getSoLuongTon() < soLuong) {
            throw new RuntimeException("Số lượng tồn kho không đủ");
        }
        tonKho.setSoLuongTon(tonKho.getSoLuongTon() - soLuong);
        tonKho.setSoLuongGiuCho(tonKho.getSoLuongGiuCho() - soLuong);
        tonKhoRepository.save(tonKho);
    }
}