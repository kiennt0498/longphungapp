package com.example.longphungapp.service;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.MapperInterface;
import com.example.longphungapp.controller.DonHangController;
import com.example.longphungapp.dto.PhieuResq;
import com.example.longphungapp.entity.*;
import com.example.longphungapp.dto.PhieuInDto;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhieuInService {
    private final PhieuInRepository phieuInRepository;
    private final DonHangRepository donHangRepository;
    private final DonHangCTRepository donHangCTRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NhanVienRepository nhanVienRepository;
    private final SanPhamRepository sanPhamRepository;
    private final CongDoanRepository congDoanRepository;
    private final CongDoanSkipsRepository congDoanSkipsRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public List<PhieuIn> findAll() {
        return phieuInRepository.findAll();
    }

    @Transactional
    public PhieuIn savePhieu(PhieuInDto dto) {

        var quyTrinh = new QuyTrinh();
        quyTrinh.setId(dto.getQuyTrinh());

        DonHangCT dhct = dto.getDhctID() != null
                ? updateDonHangCT(dto, quyTrinh)
                : createDonHangCT(dto, quyTrinh);

        var phieuIn = MapperInterface.MAPPER.toEntity(dto);
        phieuIn.setSanPham(dhct.getSanPham());
        phieuIn.setTrangThai(TrangThai.CHO_NHAN_DON);
        phieuIn.setDonHangCT(dhct);
        phieuIn.setQuyTrinh(quyTrinh);
        NhanVien nguoiGui = null;
        if (dto.getNguoiGui() != null) {
            nguoiGui = nhanVienRepository.findById(dto.getNguoiGui().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));
        }

        phieuIn.setNguoiGui(nguoiGui);

        if(dto.getOnDefaule()){
            var sp = sanPhamRepository.findById(dto.getSanPham().getId()).orElse(null);
            if(sp != null){
                sp.setQuyTrinh(quyTrinh);
                sanPhamRepository.save(sp);
            }
        }

        var newEntity = phieuInRepository.save(phieuIn);

        return newEntity;
    }

    private DonHangCT updateDonHangCT(PhieuInDto dto, QuyTrinh quyTrinh) {

        var dhct = donHangCTRepository.findById(dto.getDhctID())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng chi tiết"));

        if (!Objects.equals(dhct.getSanPham().getId(), dto.getSanPham().getId())) {
            var sanPham = new SanPham();
            sanPham.setId(dto.getSanPham().getId());
            dhct.setSanPham(sanPham);
        }

        fillDonHangCT(dhct,dto,quyTrinh);


        var entityCT = donHangCTRepository.save(dhct);

        if (!CollectionUtils.isEmpty(dto.getCongDoanSkip())) {

            List<CongDoanSkips> skips = dto.getCongDoanSkip().stream()
                    .map(id -> {
                        CongDoanSkips skip = new CongDoanSkips();

                        CongDoan cd = new CongDoan();
                        cd.setId(id);

                        skip.setDonHangCT(entityCT);
                        skip.setCongDoan(cd);

                        return skip;
                    })
                    .toList();

            congDoanSkipsRepository.saveAll(skips);
        }

        return entityCT;
    }

    private DonHangCT createDonHangCT(PhieuInDto dto, QuyTrinh quyTrinh) {

        if (donHangRepository.existsByMaDonHang(dto.getMaSanXuat())) {
            throw new RuntimeException(
                    "Mã đơn hàng '" + dto.getMaSanXuat() + "' đã tồn tại");
        }

        var sanPham = new SanPham();
        sanPham.setId(dto.getSanPham().getId());

        var donHang = new DonHang();
        donHang.setMaDonHang(dto.getMaSanXuat());
        donHang.setCapToc(dto.getCapToc());
        donHang.setNhanVien(getNhanVien(dto.getMaSanXuat()));
        donHang.setTrangThai(TrangThai.DANG_SAN_XUAT);

        donHang = donHangRepository.save(donHang);

        var dhct = new DonHangCT();
        dhct.setDonHang(donHang);
        dhct.setSanPham(sanPham);

        fillDonHangCT(dhct, dto, quyTrinh);

        var entityCT = donHangCTRepository.save(dhct);

        if (!CollectionUtils.isEmpty(dto.getCongDoanSkip())) {

            List<CongDoanSkips> skips = dto.getCongDoanSkip().stream()
                    .map(id -> {
                        CongDoanSkips skip = new CongDoanSkips();

                        CongDoan cd = new CongDoan();
                        cd.setId(id);

                        skip.setDonHangCT(entityCT);
                        skip.setCongDoan(cd);

                        return skip;
                    })
                    .toList();

            congDoanSkipsRepository.saveAll(skips);
        }

        return entityCT;
    }

    @Transactional
    public PhieuIn savePhieuSheet(PhieuInDto dto) {

        var dh = donHangRepository.findByMaDonHang(dto.getMaSanXuat());

        dh.setCapToc(dto.getCapToc());
        dh.setTrangThai(TrangThai.CHO_NHAN_DON);

        donHangRepository.save(dh);

        var qt = new QuyTrinh();
        qt.setId(dto.getQuyTrinh());

        var dhct = donHangCTRepository.findByDonHang_Id(dh.getId()).getFirst();
        dhct.setQuyTrinh(qt);
        dhct.setTrangThai(TrangThai.CHO_NHAN_DON);
        dhct.setCapToc(dto.getCapToc());

        var dhctSave = donHangCTRepository.save(dhct);

        var entity = MapperInterface.MAPPER.toEntity(dto);

        entity.setSanPham(dhct.getSanPham());
        entity.setTrangThai(TrangThai.CHO_NHAN_DON);
        entity.setDonHangCT(dhctSave);
        entity.setQuyTrinh(qt);

        return phieuInRepository.save(entity);
    }

    public void deletePhieu(Long id) {
        var found = phieuInRepository.findById(id)
                .orElseThrow(() -> new BadReqException("Phieu not found"));
        phieuInRepository.delete(found);
    }

    public Optional<PhieuIn> findById(Long id) {
        return phieuInRepository.findById(id);
    }

    // ================== Business ==================

    public List<PhieuIn> getListPhieuHT(String maNV) {
        System.out.println("maNV hoan thanh: "+maNV);
        var list =  phieuInRepository
                .findByNguoiIn_IdAndDaInPhieuTrue(maNV)
                .stream()
                .map(this::cleanPhieuIn)
                .toList();
        return list;
    }

    public List<PhieuIn> getListPhieuDaNhan(String maNV) {
        return phieuInRepository.findByNguoiIn_IdAndTrangThai(maNV, TrangThai.CHO_DUYET)
                .stream()
                .map(this::cleanPhieuIn)
                .toList();
    }

    @Transactional
    public void setPhieuDaNhan(PhieuResq dto) {
        updatePhieuStatus(dto, true);
    }

    @Transactional
    public void setPhieuNhan(PhieuResq dto) {
        var found = phieuInRepository.findById(dto.getId()).orElseThrow(() -> new BadReqException("Phieu not found"));
        NhanVien nv= new NhanVien();
        nv.setId(dto.getMaNV());
        found.setNguoiIn(nv);
        found.setTrangThai(TrangThai.CHO_DUYET);
        phieuInRepository.save(found);
    }

    @Transactional
    public void setPhieuHT(PhieuResq dto) {
        updatePhieuStatus(dto, false);
    }

    private void updatePhieuStatus(PhieuResq dto, boolean daNhan) {
        var found = phieuInRepository.findById(dto.getId()).orElseThrow(()-> new BadReqException("Không tìm thấy mã phiếu"));
        if(daNhan){
            found.setDaNhan(daNhan);
            found.setNgayNhan(LocalDateTime.now());
            NhanVien nv = new NhanVien();
            nv.setId(dto.getMaNV());
            found.setNguoiNhan(nv);
        }
        if(!daNhan){
            found.setDaInPhieu(true);
            found.setNgayInPhieu(LocalDateTime.now());
            NhanVien nv = new NhanVien();
            nv.setId(dto.getMaNV());
            found.setNguoiIn(nv);
            found.setTrangThai(TrangThai.DA_GUI_PHIEU);

            DonHang dh = new DonHang();
            dh.setTrangThai(TrangThai.CHO_NHAN_DON);
            dh.setMaDonHang(found.getMaSanXuat());
            dh.setNgayChotDon(found.getNgayNhan());
            dh.setNgayGiaoHang(found.getNgayInPhieu().plusDays(10));
            dh.setCapToc(found.getCapToc());
            var donHangSave =donHangRepository.save(dh);

            DonHangCT dhct = new DonHangCT();
            dhct.setDonHang(donHangSave);
            dhct.setSanPham(found.getSanPham());
            dhct.setTrangThai(TrangThai.CHO_NHAN_DON);
            dhct.setSoLuong(found.getSoLuong());
            dhct.setChieuDai(found.getChieuDai());
            dhct.setChieuRong(found.getChieuRong());
            dhct.setImages(found.getPhieu());

            donHangCTRepository.save(dhct);

            messagingTemplate.convertAndSend(
                    "/topic/donnhan",
                    donHangRepository.findByTrangThai(TrangThai.CHO_NHAN_DON));
        }
        phieuInRepository.save(found);



    }

    // ================== Helper ==================


    private PhieuIn cleanPhieuIn(PhieuIn phieu) {
        if (phieu == null) return null;
        var sp = phieu.getSanPham();
        if (sp != null) {

            sp.setQuyTrinh(null);
        }
        return phieu;
    }

    public static String getMaNV(String maSX) {

        if (maSX == null || maSX.isBlank()) {
            return null;
        }

        // tìm sau CHxxxxx.
        Pattern pattern = Pattern.compile("CH\\d+\\.([A-Z]{2})");

        Matcher matcher = pattern.matcher(maSX);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    public NhanVien getNhanVien(String msx) {
        String maCC = getMaNV(msx);
        log.info("maCC: " + maCC);
        NhanVien nv = nhanVienRepository.findByMaCC(maCC);
        return nv;
    }

    private void fillDonHangCT(DonHangCT dhct, PhieuInDto dto, QuyTrinh quyTrinh) {
        dhct.setSoLuong(dto.getSoLuong());
        dhct.setChieuDai(dto.getChieuDai());
        dhct.setChieuRong(dto.getChieuRong());
        dhct.setCapToc(dto.getCapToc());
        dhct.setQuyTrinh(quyTrinh);
        dhct.setTrangThai(TrangThai.CHO_NHAN_DON);
    }
}
