package com.example.demo.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import com.example.demo.repository.*;

@RestController @RequestMapping("/api/bao-cao")
public class BaoCaoController {
    private final HangHoaRepository hangHoa; private final KhoRepository kho; private final TonKhoRepository tonKho;
    private final DonMuaRepository donMua; private final DonBanRepository donBan; private final PhieuNhapRepository phieuNhap; private final PhieuXuatRepository phieuXuat;
    public BaoCaoController(HangHoaRepository hangHoa, KhoRepository kho, TonKhoRepository tonKho, DonMuaRepository donMua, DonBanRepository donBan, PhieuNhapRepository phieuNhap, PhieuXuatRepository phieuXuat) {
        this.hangHoa=hangHoa; this.kho=kho; this.tonKho=tonKho; this.donMua=donMua; this.donBan=donBan; this.phieuNhap=phieuNhap; this.phieuXuat=phieuXuat;
    }
    @GetMapping("/tong-quan") public Map<String,Object> tongQuan() {
        var stock=tonKho.findAll(); int onHand=0, reserved=0, available=0;
        for (var row:stock) { onHand+=row.getSoLuongTon()==null?0:row.getSoLuongTon(); reserved+=row.getSoLuongGiuCho()==null?0:row.getSoLuongGiuCho(); available+=row.getSoLuongKhaDung(); }
        Map<String,Object> result=new LinkedHashMap<>(); result.put("tongHangHoa",hangHoa.count()); result.put("tongKho",kho.count()); result.put("soDongTonKho",stock.size()); result.put("tongSoLuongTon",onHand); result.put("tongGiuCho",reserved); result.put("tongKhaDung",available); result.put("tongDonMua",donMua.count()); result.put("tongDonBan",donBan.count()); result.put("tongPhieuNhap",phieuNhap.count()); result.put("tongPhieuXuat",phieuXuat.count()); return result;
    }
}
