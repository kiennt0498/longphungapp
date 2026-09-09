package com.example.longphungapp.service;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.entity.CongDoan;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.PhieuCVN;
import com.example.longphungapp.fileEnum.TacVu;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongDoanRepository;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.repository.PhieuCVNRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class PhieuCVNService {
    private final PhieuCVNRepository phieuCVNRepository;
    private final NhanVienRepository nhanVienRepository;
    private final CongViecCTRepository congViecCTRepository;
    private final CongDoanRepository congDoanRepository;

    public List<PhieuCVN> getList(Integer page, Integer limit) {
        PageRequest pageRequest = PageRequest.of(
                page,
                limit,
                Sort.by(Sort.Direction.DESC, "ngayTao")
        );

        Page<PhieuCVN> phieuCVNPage =
                phieuCVNRepository.findAll(pageRequest);

        return phieuCVNPage.getContent();
    }

    public PhieuCVN update(String maPhieu, String maNV) {
        LocalDateTime now = LocalDateTime.now();
        Integer thang = now.getMonthValue();
        Integer nam = now.getYear();
        var found = phieuCVNRepository.findByMaPhieuAndThangAndNam(maPhieu, thang, nam);
        if (found == null) {
            throw new BadReqException("khong tim thay phieu");
        }
        var nhanVien = nhanVienRepository.findById(maNV).orElseThrow(()->new BadReqException("khong tim thay nhan Vien"));
        found.setNguoiDung(nhanVien);
        found.setNgayDung(now);

        var entity = phieuCVNRepository.save(found);
        return entity;
    }

    public void create(List<String> listMaPhieu){

        CongDoan congDoan =  congDoanRepository.findById(147).orElseThrow(()->new BadReqException("khong tim thay CD"));

        LocalDateTime now = LocalDateTime.now();
        Integer thang = now.getMonthValue();
        Integer nam = now.getYear();
        var ListPhieu = listMaPhieu.stream().map(i->{

            var sl = getSoLuong(i);

            var congViec = new CongViecCT();
            congViec.setTrangThai(TrangThai.CHO_NHAN_DON);
            congViec.setSoLuong(sl);
            BigDecimal kpi = BigDecimal.valueOf(sl)
                    .multiply(congDoan.getCongNV());
            congViec.setKpi(kpi);
            congViec.setSoLuongConLai(sl);
            congViec.setTacVu(TacVu.BILL);
            congViec.setDiemUuTien(0L);
            congViec.setNgayTao(LocalDateTime.now());
            congViec.setCapToc(false);
            congViec.setCongDoan(congDoan);

            var cv = congViecCTRepository.save(congViec);

            var phieuCVN = new PhieuCVN();
            phieuCVN.setMaPhieu(i);
            phieuCVN.setThang(thang);
            phieuCVN.setNam(nam);
            phieuCVN.setCongViecCT(cv);
            return phieuCVN;
        }).toList();
        phieuCVNRepository.saveAll(ListPhieu);
    }

    private Integer getSoLuong(String maPhieu) {
        Pattern pattern = Pattern.compile("^CVNX(\\d+)K\\d+$");
        Matcher matcher = pattern.matcher(maPhieu);

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Mã phiếu không đúng định dạng: " + maPhieu
            );
        }

        return Integer.valueOf(matcher.group(1));
    }
}
