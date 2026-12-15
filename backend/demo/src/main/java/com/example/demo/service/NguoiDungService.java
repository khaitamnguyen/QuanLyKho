package com.example.demo.service;

import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.entity.NguoiDung;
import com.example.demo.repository.NguoiDungRepository;
import com.example.demo.repository.VaiTroRepository;

@Service
public class NguoiDungService {
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public NguoiDungService(NguoiDungRepository nguoiDungRepository, VaiTroRepository vaiTroRepository) {
        this.nguoiDungRepository = nguoiDungRepository; this.vaiTroRepository = vaiTroRepository;
    }
    public List<NguoiDung> getAll() { return nguoiDungRepository.findAll(); }
    public NguoiDung findById(String maNguoiDung) { return nguoiDungRepository.findById(maNguoiDung).orElse(null); }
    @Transactional public NguoiDung save(NguoiDung nguoiDung) {
        if (nguoiDung.getVaiTro() == null || nguoiDung.getVaiTro().getMaVaiTro() == null) throw new RuntimeException("Vui lòng chọn vai trò!");
        String maVaiTro = nguoiDung.getVaiTro().getMaVaiTro();
        nguoiDung.setVaiTro(vaiTroRepository.findById(maVaiTro).orElseThrow(() -> new RuntimeException("Không tìm thấy vai trò!")));
        NguoiDung old = nguoiDung.getMaNguoiDung() == null ? null : nguoiDungRepository.findById(nguoiDung.getMaNguoiDung()).orElse(null);
        String raw = nguoiDung.getMatKhauMaHoa();
        if ((raw == null || raw.isBlank()) && old != null) nguoiDung.setMatKhauMaHoa(old.getMatKhauMaHoa());
        else if (raw == null || raw.isBlank()) throw new RuntimeException("Mật khẩu không được để trống!");
        else if (!raw.startsWith("$2a$") && !raw.startsWith("$2b$") && !raw.startsWith("$2y$")) nguoiDung.setMatKhauMaHoa(passwordEncoder.encode(raw));
        if (nguoiDung.getBiKhoa() == null) nguoiDung.setBiKhoa(false);
        return nguoiDungRepository.save(nguoiDung);
    }
    public void delete(String maNguoiDung) { nguoiDungRepository.deleteById(maNguoiDung); }
}
