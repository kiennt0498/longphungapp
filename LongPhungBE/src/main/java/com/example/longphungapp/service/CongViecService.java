package com.example.longphungapp.service;


import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.MapperInterface;
import com.example.longphungapp.component.DateTimeUtils;
import com.example.longphungapp.component.SessionUtils;

import com.example.longphungapp.dto.*;
import com.example.longphungapp.entity.*;
import com.example.longphungapp.fileEnum.TacVu;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.*;
import com.example.longphungapp.service.automation.DispatchBlacklistService;
import com.example.longphungapp.service.automation.DispatchCoordinator;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CongViecService {

    private final CongViecCTRepository congViecCTRepo;
    private final DonHangRepository donHangRepo;
    private final LichSuCVRepository lichSuCVRepo;
    private final DonHangCTRepository donHangCTRepository;
    private final NhanVienRepository nhanVienRepository;
    private final PhanPhoiDonHangRepository phanPhoiDonHangRepository;
    private final ChamCongRepository chamCongRepository;
    private final QuyTrinhRepository quyTrinhRepository;
    private final TraCuuService traCuuService;
    private final KpiXuatKhoDongGoiRepository xuatKhoDongGoiRepository;
    private final N8nService n8nService;
    private final WebSocketService webSocketService;
    private final SimpMessagingTemplate messagingTemplate;
    private final CongDoanSkipsRepository congDoanSkipsRepo;
    private final DispatchCoordinator coordinator;
    private final DispatchBlacklistService blacklistService;


    private Double kichThuocMica = 2880000.0;
    private Double tiLeKeo = 0.0014;
    private String dongGoi = "NHÂN VIÊN ĐÓNG GÓI";
    private String xuatKho = "NHÂN VIÊN XUẤT KHO";
    private String kiemHang = "NHÂN VIÊN KIỂM HÀNG";
    private BigDecimal kpiXuong = BigDecimal.valueOf(0.02);
    private BigDecimal kpiKhu = BigDecimal.valueOf(0.03);


    public List<CongViecCT> findAll() {
        return congViecCTRepo.findAll();
    }

    public JobPageResponse findJobPage(
            Integer pageNo,
            Integer pageSize,
            Integer congDoanId
    ) {

        PageRequest pageable = PageRequest.of(pageNo, pageSize);

        Page<CongViecCT> page;

        if (congDoanId == null) {
            page = congViecCTRepo.findByTrangThaiAndTacVuOrderByNgayTaoAsc(
                    TrangThai.CHO_NHAN_DON,
                    TacVu.SAN_XUAT,
                    pageable
            );
        } else {
            page = congViecCTRepo.findByTrangThaiAndCongDoan_IdAndTacVuOrderByNgayTaoAsc(
                    TrangThai.CHO_NHAN_DON,
                    congDoanId,
                    TacVu.SAN_XUAT,
                    pageable
            );
        }

        var listDto = page.getContent()
                .stream()
                .map(i -> toDto(i, i.getTrangThai()))
                .toList();

        return new JobPageResponse(
                listDto,
                page.getTotalElements(),
                page.getTotalPages()
        );
    }




    public List<CongViecCTDto> findByTrangThai(TrangThai trangThai) {

        var list = congViecCTRepo.findByTrangThai(trangThai);

        return list.stream()
                .map(item -> toDto(item, trangThai))
                .toList();
    }



    public List<CongViecCTDto> findByNhanVien_IdAndTrangThai(String id, TrangThai trangThai) {

        var list = congViecCTRepo.findByNhanVien_IdLikeAndTrangThai(id, trangThai);

        return list.stream()
                .map(item -> toDto(item, trangThai))
                .toList();
    }

    public List<CongViecCT> findCongViecHoanThanh(String nhanVienId) {
        var lichSuList = lichSuCVRepo.findByNhanVien_Id(nhanVienId);
        var congViecList = lichSuList.stream().map(LichSuCV::getCongViecCT).toList();
        return removeNestedData(congViecList);
    }

    public String getNhanVienTK(Long id, Boolean isViec) {
        CongViecCT congViec;
        if (isViec) {
            congViec = congViecCTRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy công việc"));
        }else{
            var list = congViecCTRepo.findByDonHangCT_Id(id);
            if(list == null){
                throw new BadReqException("Không tìm thấy công việc");
            }
            congViec = list.stream().filter(i-> i.getTrangThai() == TrangThai.DA_GIAO)
                    .findFirst().orElseThrow(()-> new BadReqException("Không tìm thấy công việc"));
        }
        return congViec.getNhanVien().getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void setViec(Long id, String maNV,
                        TrangThai trangThai,
                        Boolean isViec) {

        CongViecCT congViec;

        if (isViec) {

            congViec = congViecCTRepo.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy công việc"));

            TrangThai oldStatus = congViec.getTrangThai();

            if (oldStatus == trangThai) {
                return;
            }

        } else {

            var list = congViecCTRepo.findByDonHangCT_Id(id);

            if (list.isEmpty()) {
                throw new BadReqException("Không tìm thấy công việc");
            }

            congViec = list.stream()
                    .filter(i -> i.getTrangThai() != TrangThai.DA_GIAO)
                    .findFirst()
                    .orElseThrow(() ->
                            new BadReqException("Không tìm thấy công việc"));
        }

        var now = LocalDateTime.now();

        congViec.setTrangThai(trangThai);
        congViec.setNgayNhan(now);

        var dhct = donHangCTRepository.findById(congViec.getDonHangCT().getId()).get();
        dhct.setTrangThai(TrangThai.DANG_SAN_XUAT);
        donHangCTRepository.save(dhct);
        if (maNV != null) {
            NhanVien nhanVien = nhanVienRepository.findById(maNV)
                    .orElseThrow(() ->
                            new BadReqException("Không tìm thấy nhân viên: " + maNV));

            congViec.setNhanVien(nhanVien);
        }

        congViecCTRepo.save(congViec);

        if (trangThai == TrangThai.DA_GIAO) {
            handleDaGiao(congViec, congViec.getNhanVien());
        }
    }


    private void handleDaGiao(CongViecCT congViec, NhanVien nhanVien) {
        congViec.setNgayGiao(LocalDateTime.now());
        saveLichSu(congViec, nhanVien, congViec.getSoLuongConLai());

    }

    private void saveLichSu(CongViecCT congViec, NhanVien nhanVien, Integer soLuong) {
        LichSuCV lichSu = new LichSuCV();
        lichSu.setCongViecCT(congViec);
        lichSu.setNhanVien(nhanVien);
        lichSu.setTrangThai(TrangThai.DA_GIAO);

        BigDecimal kpi = congViec.getKpi();
        lichSu.setKpi(kpi);

        var newLSCV = lichSuCVRepo.save(lichSu);
        setKPIQL(congViec,newLSCV);

    }

    public void setKPIQL(CongViecCT congViec, LichSuCV ls) {
        var donHangCT = congViec.getDonHangCT();
        var donHang = donHangCT.getDonHang();
        var phanPhoi = phanPhoiDonHangRepository.findByDonHang_Id(donHang.getId());

        if (phanPhoi == null) return;

        var xuong = phanPhoi.getXuong();
        var khu = phanPhoi.getKhu();

        var qlXuong = nhanVienRepository.findByChucVu_IdAndXuong_Id(2, xuong.getId());
        var qlKhu = khu != null
                ? nhanVienRepository.findByChucVu_IdAndXuong_IdAndKhu_Id(3, xuong.getId(), khu.getId())
                : null;

        if (qlXuong != null) {
            saveChamCong(qlXuong, ls, congViec.getKpi().multiply(kpiXuong));
        }

        if (qlKhu != null) {
            saveChamCong(qlKhu, ls, congViec.getKpi().multiply(kpiKhu));
        }
    }

    private void saveChamCong(NhanVien nv, LichSuCV ls, BigDecimal kpi) {
        ChamCong cc = new ChamCong();
        cc.setNhanVien(nv);
        cc.setLichSuCV(ls);
        cc.setKpi(kpi);
        chamCongRepository.save(cc);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setDonHangCT(Long id, TrangThai trangThai, Boolean isViec) {
        DonHangCT donHangCT;
        try {
            if(isViec){
                donHangCT= congViecCTRepo.findById(id)
                        .orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng")).getDonHangCT();
            }else{
                donHangCT = donHangCTRepository.findById(id)
                        .orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
            }

            System.out.println("id don hang"+donHangCT.getId());
            donHangCT.setTrangThai(trangThai);
            var dhct = donHangCTRepository.save(donHangCT);

            System.out.println("da set thanh cong: " +dhct.getId()+" "+ dhct.getTrangThai().toString());

            var listDonCT = donHangCTRepository.findByDonHang_MaDonHang(donHangCT.getDonHang().getMaDonHang());
            var donHangCTChuaGiao = listDonCT.stream().filter(ct -> ct.getTrangThai() != TrangThai.DA_GIAO).toList();

            if (donHangCTChuaGiao.isEmpty()) {
                var donHang = donHangRepo.findByMaDonHang(donHangCT.getDonHang().getMaDonHang());
                donHang.setTrangThai(TrangThai.CHO_DUYET);
                donHangRepo.save(donHang);
                webSocketService.reloadListDonHang();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createCVCT(Long id) {

        CongViecCT congViec = congViecCTRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy công việc"));

        DonHangCT donHangCT = congViec.getDonHangCT();

        CongViecCT newCV = new CongViecCT();

        BeanUtils.copyProperties(congViec, newCV,
                "id",
                "soLuongDaLam",
                "soLuongConLai",
                "trangThai",
                "ngayNhan",
                "ngayGiao");

        newCV.setId(null);
        newCV.setSoLuong(congViec.getSoLuong());
        newCV.setSoLuongDaLam(0);
        newCV.setSoLuongConLai(congViec.getSoLuong());
        newCV.setCapToc(congViec.getCapToc());
        newCV.setNhanVien(null);
        newCV.setTrangThai(TrangThai.CHO_NHAN_DON);
        var diem = tinhDiem(donHangCT);
        newCV.setDiemUuTien(diem);

        String maDonHang = donHangCT.getDonHang().getMaDonHang();

        // Danh sách công đoạn bỏ qua
        Set<Integer> skipIds = congDoanSkipsRepo.findByDonHangCT_Id(donHangCT.getId())
                .stream()
                .map(item -> item.getCongDoan().getId())
                .collect(Collectors.toSet());

        // Danh sách công đoạn theo thứ tự
        List<QuyTrinhCongDoan> listCD = donHangCT.getQuyTrinh()
                .getQuyTrinhCongDoans()
                .stream()
                .sorted(Comparator.comparing(QuyTrinhCongDoan::getThuTu))
                .toList();

        int currentIndex = -1;

        for (int i = 0; i < listCD.size(); i++) {
            if (listCD.get(i).getCongDoan().getId().equals(congViec.getCongDoan().getId())) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) {
            throw new RuntimeException("Không tìm thấy công đoạn hiện tại trong quy trình");
        }

        QuyTrinhCongDoan nextCongDoan = null;

        for (int i = currentIndex + 1; i < listCD.size(); i++) {

            QuyTrinhCongDoan item = listCD.get(i);

            if (!skipIds.contains(item.getCongDoan().getId())) {
                nextCongDoan = item;
                break;
            }
        }

        if (nextCongDoan != null) {

            checkCongDoan(nextCongDoan.getCongDoan(), donHangCT);

            newCV.setCongDoan(nextCongDoan.getCongDoan());

            newCV.setKpi(
                    calculateKpi(nextCongDoan.getCongDoan(), donHangCT)
            );

            newCV = congViecCTRepo.save(newCV);

        } else {

            updateTrangThaiDonHang(maDonHang);

            donHangCT.setTrangThai(TrangThai.CHO_VAN_CHUYEN);

            donHangCTRepository.save(donHangCT);
        }

        updateTraCuu(maDonHang);



        return newCV.getId();
    }

    private void checkCongDoan(CongDoan cd, DonHangCT donHangCT) {
        if(cd.getTenCongDoan().equalsIgnoreCase(kiemHang)){
            var dh = donHangRepo.findById(donHangCT.getDonHang().getId()).orElseThrow(()-> new BadReqException("không tìm thấy đơn hàng"));
            dh.setTrangThai(TrangThai.CHO_DUYET);

            var sendData = new DonHangSheetDto();
            if(dh.getNhanVien() != null){
                sendData.setNvTD(dh.getNhanVien().getMaCC());
                sendData.setMaDonHang(dh.getMaDonHang());
                n8nService.thongBaoDuyetDon(sendData);
            }
            try{
                donHangRepo.save(dh);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }



    @Transactional(rollbackFor = Exception.class)
    public Long createFistJobs(Long id){
        System.out.println("id don tao cv: "+ id);
        var found = donHangCTRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));

            var heSo = found.getSanPham().getHeSoS();
            System.out.println("heSo: "+ heSo);

            var quyTrinh = quyTrinhRepository.findById(found.getQuyTrinh().getId()).orElseThrow(()->new BadReqException("không tìm thấy quy trình"));

            var cdOpt = quyTrinh.getQuyTrinhCongDoans()
                    .stream()
                    .filter(j -> j.getThuTu() != null && j.getThuTu() == 1)
                    .findFirst();

            if (cdOpt.isEmpty()) {
                throw new BadReqException("Không có công đoạn bắt đầu cho sản phẩm");
            }



            var cv = new CongViecCT();
            var kpi = calculateKpi(cdOpt.get().getCongDoan(),found);
            var sl = found.getSoLuong();
            cv.setDonHangCT(found);
            cv.setCongDoan(cdOpt.get().getCongDoan());
            cv.setKpi(kpi);
            cv.setTrangThai(TrangThai.CHO_NHAN_DON);
            cv.setTacVu(TacVu.SAN_XUAT);
            cv.setSoLuong(sl);
            cv.setNhanVien(null);
            cv.setSoLuongConLai(sl);
            cv.setSoLuongDaLam(0);
            cv.setCapToc(found.getCapToc());
            var diem = tinhDiem(found);
            cv.setDiemUuTien(diem);

            var newCVCT = congViecCTRepo.save(cv);



            var donHang = found.getDonHang();
            donHang.setTrangThai(TrangThai.DANG_SAN_XUAT);

            donHangRepo.save(donHang);
            webSocketService.reloadListDonHang();

            return newCVCT.getId();


    };

    @Transactional(rollbackFor = Exception.class)
    public void hoanDon(Long congViecId, Integer soLuongNhap) {

        var cv = congViecCTRepo.findById(congViecId)
                .orElseThrow(() -> new BadReqException("Không tìm thấy công việc"));

        blacklistService.add(cv,cv.getNhanVien());
        var maDonHang = cv.getDonHangCT().getDonHang().getMaDonHang();

        if (soLuongNhap < 0) {
            throw new BadReqException("Số lượng không hợp lệ");
        }

        int conLai = cv.getSoLuong() - cv.getSoLuongDaLam();

        if (soLuongNhap > conLai) {
            throw new BadReqException("Vượt quá số lượng còn lại");
        }

        // update số lượng
        cv.setSoLuongDaLam(cv.getSoLuongDaLam() + soLuongNhap);
        cv.setSoLuongConLai(cv.getSoLuong() - cv.getSoLuongDaLam());

        // lưu lịch sử + KPI
//        saveLichSu(cv, cv.getNhanVien(), soLuongNhap);

        // nếu hoàn thành hết
//        if (cv.getSoLuongDaLam().equals(cv.getSoLuong())) {
//            cv.setTrangThai(TrangThai.DA_GIAO);
//            createCVCT(cv.getId()); // sang công đoạn tiếp
//        }
        cv.setNhanVien(null);
        cv.setTrangThai(TrangThai.CHO_NHAN_DON);
        cv.setNgayNhan(null);

        var dhct = donHangCTRepository.findById(cv.getDonHangCT().getId()).get();
        dhct.setTrangThai(TrangThai.CHO_NHAN_DON);
        donHangCTRepository.save(dhct);
        congViecCTRepo.save(cv);
    }

//    public void capNhatTonKho(CongViecCT congViec, boolean haiMat, boolean isCongLai) {
//        DonHangCT dh = congViec.getDonHangCT();
//        double dienTich = dh.getChieuDai() * dh.getChieuRong();
//        int soLuong = dh.getSoLuong();
//
//        for (VatTu vatTu : dh.getSanPham().getNguyenVatLieus()) {
//            TonKho tonKho = tonKhoRepo.findByVatTu_Id(vatTu.getId());
//            long donViId = vatTu.getDoViTinh().getId();
//
//            double deltaKichThuoc = 0;
//            long deltaSoLuong = 0;
//
//            if (donViId == 4) { // mica theo diện tích
//                deltaKichThuoc = dienTich * soLuong;
//                deltaSoLuong = (long) (deltaKichThuoc / kichThuocMica);
//            } else if (donViId == 5) { // keo theo diện tích và tỉ lệ
//                double soMat = haiMat ? 2 : 1;
//                deltaKichThuoc = dienTich * soLuong * tiLeKeo * soMat;
//                deltaSoLuong = (long) (deltaKichThuoc / 800);
//            } else { // các vật tư còn lại
//                deltaSoLuong = soLuong;
//            }
//
//            if (isCongLai) {
//                tonKho.setKichThuoc(tonKho.getKichThuoc() + deltaKichThuoc);
//                tonKho.setSoLuong(tonKho.getSoLuong() + deltaSoLuong);
//            } else {
//                if (donViId == 4 || donViId == 5) {
//                    tonKho.setKichThuoc(tonKho.getKichThuoc() - deltaKichThuoc);
//                }
//                tonKho.setSoLuong(tonKho.getSoLuong() - deltaSoLuong);
//            }
//
//            tonKhoRepo.save(tonKho);
//        }
//    }

    public String getMaNVTao(Long id){
        var congViec = congViecCTRepo.findById(id).orElseThrow(()-> new BadReqException("Không tìm thấy công việc"));
        return congViec.getDonHangCT().getDonHang().getNhanVien().getId();
    }

    // --- PRIVATE METHODS ---


    private void updateTrangThaiDonHang(String maDonHang) {
        var listDonCT = donHangCTRepository.findByDonHang_MaDonHang(maDonHang);
        boolean allChuaGiao = listDonCT.stream().allMatch(ct -> ct.getTrangThai() != TrangThai.DA_GIAO);
        if (allChuaGiao) {

            var donHang = donHangRepo.findByMaDonHang(maDonHang);


            donHang.setTrangThai(TrangThai.CHO_VAN_CHUYEN);
            donHangRepo.save(donHang);
        }
    }

    private List<CongViecCT> removeNestedData(List<CongViecCT> list) {
        if (list.isEmpty()) {
            return list;
        }

        System.out.println("list size: " + list.size());

        return list.stream()
                .filter(Objects::nonNull)
                .peek(cv -> {
                    var donHangCT = cv.getDonHangCT();
                    if (donHangCT != null) {

                        // 🔥 FIX CHÍNH Ở ĐÂY
                        var quyTrinh = donHangCT.getQuyTrinh();
                        if (quyTrinh != null) {
                            quyTrinh.setQuyTrinhCongDoans(null);
                        }

                        var sanPham = donHangCT.getSanPham();
                        if (sanPham != null) {
                            if (sanPham.getQuyTrinh() != null) {
                                sanPham.getQuyTrinh().setQuyTrinhCongDoans(null);
                            }
//                            sanPham.setNguyenVatLieus(null);
                        }
                    }
                })
                .toList();
    }

    private void updateTraCuu(String maDon) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                var data = traCuuService.getTraCuuDto(maDon);
                messagingTemplate.convertAndSend("/topic/tra-cuu/" + maDon, data);
            }
        });
    }

    private BigDecimal calculateKpi(CongDoan congDoan, DonHangCT donHang) {

        if(congDoan.getTenCongDoan().equalsIgnoreCase(dongGoi)){
            var dataKpi = xuatKhoDongGoiRepository.findBySanPham_Id(donHang.getSanPham().getId());

            if(dataKpi != null){
                var kpi = (dataKpi.getKpiDongGoi() * donHang.getSoLuong()) + 1000;
                return BigDecimal.valueOf(kpi);
            }

            return BigDecimal.ONE;
        }

        if(congDoan.getTenCongDoan().equalsIgnoreCase(xuatKho)){
            var dataKpi = xuatKhoDongGoiRepository.findBySanPham_Id(donHang.getSanPham().getId());

            if(dataKpi != null){
                var kpi = (dataKpi.getKpiXuatKho() * donHang.getSoLuong()) + 1000;
                return BigDecimal.valueOf(kpi);
            }

            return BigDecimal.ONE;
        }

        BigDecimal T = congDoan.getCongNV();
        BigDecimal H = safe(congDoan.getHeSoTienCong());
        BigDecimal sl = safe(donHang.getSoLuong());
        BigDecimal d = safe(donHang.getChieuDai());
        BigDecimal r = safe(donHang.getChieuRong());
        BigDecimal S = donHang.getSanPham().getHeSoS() != null
                ? BigDecimal.valueOf(donHang.getSanPham().getHeSoS())
                : BigDecimal.ZERO;


        var baseKpi =  (T.add(H.multiply(d.add(S)).multiply(r.add(S))));

        log.info(
                "CongDoan={}, T={}, H={}, SL={}, D={}, R={}, S={}, DungSL={}",
                congDoan.getTenCongDoan(),
                T,
                H,
                sl,
                d,
                r,
                S,
                congDoan.getDungSL()
        );

        log.info("baseKpi={}", baseKpi);

        if(congDoan.getDungSL()){
            return baseKpi.multiply(sl);
        }
        return baseKpi;
    }



    @Transactional(rollbackFor = Exception.class)
    public Long hoanThanhCV(Long id, String maNV){

        var current = congViecCTRepo.findById(id)
                .orElseThrow(() ->
                        new BadReqException("Không tìm thấy công việc"));


        // chống spam/double click
        if(current.getTrangThai() == TrangThai.DA_GIAO){
            log.warn("Cong viec da hoan thanh id={}", id);
            return null;
        }

        setViec(id,null,TrangThai.DA_GIAO,true);

        var dhct = donHangCTRepository.findById(current.getDonHangCT().getId()).get();
        dhct.setTrangThai(TrangThai.CHO_NHAN_DON);
        donHangCTRepository.save(dhct);

        var nv = nhanVienRepository.findById(maNV).orElseThrow(()->new BadReqException("khong tim thay nhan vien"));
        nv.setTrangThai(TrangThai.CHO_NHAN_DON);
        nhanVienRepository.save(nv);

        var idCV = createCVCT(id);

        return idCV;

    }

    private CongViecCTDto toDto(CongViecCT item, TrangThai trangThai) {

        var dto = new CongViecCTDto();
        BeanUtils.copyProperties(item, dto);
        DonHangCTDto donHangCTDto = new DonHangCTDto();
        DonHangDto donHangDto = new DonHangDto();
        SanPhamDto sanPhamDto = new SanPhamDto();

        var nhanVienDto = MapperInterface.MAPPER.toDto(item.getNhanVien());
        sanPhamDto.setId(item.getDonHangCT().getSanPham().getId());
        sanPhamDto.setTenSP(item.getDonHangCT().getSanPham().getTenSP());
        donHangDto.setId(item.getDonHangCT().getDonHang().getId());
        donHangDto.setMaDonHang(item.getDonHangCT().getDonHang().getMaDonHang());
        donHangCTDto.setDonHang(donHangDto);
        donHangCTDto.setSanPham(sanPhamDto);
        donHangCTDto.setId(item.getDonHangCT().getId());
        CongDoanDto congDoanDto = MapperInterface.MAPPER.toDto(item.getCongDoan());
        dto.setDonHangCT(donHangCTDto);
        dto.setCongDoan(congDoanDto);
        dto.setNgayTao(DateTimeUtils.toVietnam(item.getNgayTao()));
        dto.setNgayNhan(DateTimeUtils.toVietnam(item.getNgayNhan()));
        dto.setNgayGiao(DateTimeUtils.toVietnam(item.getNgayGiao()));
        dto.setSoLuongConLai(item.getSoLuongConLai());
        dto.setNhanVien(nhanVienDto);

        if (TrangThai.CHO_NHAN_DON.equals(trangThai) || TrangThai.DANG_SAN_XUAT.equals(trangThai) || TrangThai.CHO_XAC_NHAN.equals(trangThai)) {

            var listLS = congViecCTRepo.findByDonHangCT_IdAndIdLessThanOrderByIdDesc(item.getDonHangCT().getId(), item.getId());

            if (listLS.size() > 0) {

                var foundCV = listLS.get(0);

                if(foundCV.getNhanVien() == null){
                    dto.setNhanVienHT("N/A");
                    dto.setCongDoanHT(foundCV.getCongDoan().getTenCongDoan());
                }else{
                    dto.setNhanVienHT(foundCV.getNhanVien().getHoTen());
                    dto.setCongDoanHT(foundCV.getCongDoan().getTenCongDoan());
                }


            }
        }

        return dto;
    }

    private BigDecimal safe(Number value) {
        return value == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(value.doubleValue());
    }

    public QrScanResponse findCVByQR(String maDonHang) {

        var cv = congViecCTRepo.findByMaDonHangQR(maDonHang);

        var activeJobs = cv.stream()
                .filter(i -> i.getTrangThai() != TrangThai.DA_GIAO)
                .toList();

        // Hoàn thành
        if (activeJobs.isEmpty()) {

            boolean completed = cv.stream()
                    .allMatch(i -> i.getTrangThai() == TrangThai.DA_GIAO);

            if (completed) {
                return QrScanResponse.builder()
                        .status("COMPLETED")
                        .message("Đơn hàng đã hoàn thành")
                        .MaDonHang(maDonHang)
                        .build();
            }

            return QrScanResponse.builder()
                    .status("DATA_ERROR")
                    .message("Không tìm thấy công việc. Vui lòng báo IT.")
                    .MaDonHang(maDonHang)
                    .build();
        }

        // Bình thường
        if (activeJobs.size() == 1) {

            var entity = activeJobs.getFirst();

            return QrScanResponse.builder()
                    .status("OK")
                    .data(toDto(entity, entity.getTrangThai()))
                    .build();
        }

        // Nhiều công việc active
        return QrScanResponse.builder()
                .status("DATA_ERROR")
                .message("Phát hiện trùng công việc. Vui lòng báo IT.")
                .build();
    }

    public void updateKpiCV(DonHangCT entity) {
        var listCV = congViecCTRepo.findByDonHangCT_Id(entity.getId());
        if (listCV.size() > 0) {
            listCV.stream().forEach(i -> {
                i.setSoLuong(entity.getSoLuong());
                i.setSoLuongConLai(entity.getSoLuong());
                i.setKpi(calculateKpi(i.getCongDoan(),entity));
                congViecCTRepo.save(i);
            });
        }
    }

    public Long tinhDiem(DonHangCT found) {
        Long diem = 0L;


        if (Boolean.TRUE.equals(found.getCapToc())) {
            diem += 10000;
        }


        if (found.getDonHang().getNgayGiaoHang() != null) {
            LocalDate today = LocalDate.now();
            LocalDate ngayGiao = found.getDonHang().getNgayGiaoHang().toLocalDate();

            long soNgay = ChronoUnit.DAYS.between(today, ngayGiao);

            // Nếu đã quá hạn thì coi như 0 ngày (ưu tiên cao nhất)
            if (soNgay < 0) {
                soNgay = 0;
            }

            switch ((int) soNgay) {
                case 0 -> diem += 7000;
                case 1 -> diem += 4000;
                case 2 -> diem += 3000;
                case 3 -> diem += 2000;
                case 4 -> diem += 1000;
                case 5 -> diem += 500;
                case 6 -> diem += 400;
                case 7 -> diem += 300;
                default -> {
                    diem += 0;
                }
            }
        }
        return diem;
    }


}
