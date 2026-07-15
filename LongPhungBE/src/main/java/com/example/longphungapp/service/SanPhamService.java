package com.example.longphungapp.service;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.MapperInterface;
import com.example.longphungapp.dto.EnumDto;

import com.example.longphungapp.dto.LoiNhuanDto;
import com.example.longphungapp.dto.SanPhamDto;
import com.example.longphungapp.entity.*;
import com.example.longphungapp.fileEnum.KieuMau;
import com.example.longphungapp.repository.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SanPhamService {

    @Autowired
    SanPhamRepository dao;

    @Autowired
    DoViTinhRepository DVDao;
    @Autowired
    LoaiSpRepository loaiDao;

    @Autowired
    ChatLieuRepository chatLieuDao;
    @Autowired
    HinhDangRepository hinhDangDao;
    @Autowired
    QuyTrinhRepository qtDao;
    @Autowired
    QuyTrinhService quyTrinhService;
    @Autowired
    private SanPhamRepository sanPhamRepository;


    public List<SanPham> findAll() {
        return dao.findAll();
    }

    public void delete(Long id) {
        var entity = dao.findById(id).orElseThrow(() -> new BadReqException("Không tìm thấy"));
        dao.delete(entity);
    }

    public Map<String, Object> getTruong() {

        var listLoai = loaiDao.findAll();
        var listVL = chatLieuDao.findAll();
        var listHinh = hinhDangDao.findAll();
        var listKieu = Arrays.stream(KieuMau.values()).map(i -> {
            var dto = new EnumDto();
            dto.setName(i.name());
            dto.setDescription(i.getDescription());
            return dto;
        }).toList();


        Map<String, Object> list = new HashMap<>();
        list.put("theLoaiSP", listLoai);
        list.put("chatLieuSP", listVL);
        list.put("hinhDangSP", listHinh);
        list.put("kieuMau", listKieu);


        return list;
    }

    ;


    public List<DoViTinh> getAllDV() {
        return DVDao.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public SanPhamDto save(SanPhamDto dto) {
        var entity = MapperInterface.MAPPER.toEntity(dto);

//        var listNL = dto.getNguyenVatLieus().stream().map(i -> {
//            var nl = new VatTu();
//            nl.setId(i.getId());
//            return nl;
//        }).toList();
//
//        entity.setNguyenVatLieus(listNL);
        entity.setHeSoThuMua(dto.getHeSoThuMua());

        System.out.println("list dto");
//        listNL.stream().forEach(i -> System.out.println(i.getId()));

        var qtDto = quyTrinhService.saveOrUpdateQuyTrinh(dto.getQuyTrinh());
        var qt = new QuyTrinh();
        qt.setId(qtDto.getId());

        entity.setQuyTrinh(qt);
//        var loai = loaiDao.findById(dto.getLoaiSp().getId()).get();
//        entity.setLoaiSp(loai);
        var newEntity = dao.save(entity);

//        newEntity.getNguyenVatLieus().stream().forEach(i -> System.out.println(i.getId()));
        dto.setId(newEntity.getId());
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public SanPhamDto update(SanPhamDto dto) {
//        System.out.println(dto.getLoaiSp().getId());
        var found = dao.findById(dto.getId()).orElseThrow(() -> new BadReqException("Không tìm thấy"));
        var entity = MapperInterface.MAPPER.toEntity(dto);

//        var listNL = dto.getNguyenVatLieus().stream().map(i -> {
//            var nl = new VatTu();
//            BeanUtils.copyProperties(i, nl);
//            return nl;
//        }).toList();
//        entity.setNguyenVatLieus(listNL);

        var qtDto = quyTrinhService.saveOrUpdateQuyTrinh(dto.getQuyTrinh());
        var qt = new QuyTrinh();
        qt.setId(qtDto.getId());


        entity.setQuyTrinh(qt);
//        var loai = loaiDao.findById(dto.getLoaiSp().getId()).get();
//        entity.setLoaiSp(loai);
        var newEntity = dao.save(entity);
        return dto;
    }

    public List<LoiNhuanDto> getLoiNhuan(Long id) {
        var found = dao.findById(id).orElseThrow(() -> new BadReqException("Không tìm thấy"));
        var list = found.getLoiNhuan().stream().map(i -> {
            var dto = new LoiNhuanDto();
            BeanUtils.copyProperties(i, dto);
            return dto;
        }).toList();
        return list;
    }

    @Transactional
    public void importSanPhamFromSheet(List<SanPhamDto> listDto) {
        for (SanPhamDto dto : listDto) {
            SanPham entity = dao.findByTenSP(dto.getTenSP());

            if (entity == null) {
                entity = new SanPham();
            }

            mapSanPham(dto, entity);

            sanPhamRepository.save(entity);
        }
    }

    private void mapSanPham(SanPhamDto dto, SanPham entity) {
        entity.setTenSP(dto.getTenSP());
        entity.setHeSoThuMua(dto.getHeSoThuMua());
        entity.setGia(dto.getGia());
        entity.setHeSoS(dto.getHeSoS());
        entity.setLoiNhuan(mapLoiNhuan(dto.getLoiNhuan()));
    }

    private List<LoiNhuan> mapLoiNhuan(List<LoiNhuanDto> listDto) {
        if (listDto == null || listDto.isEmpty()) {
            return new ArrayList<>();
        }

        return listDto.stream()
                .map(dto -> MapperInterface.MAPPER.toEntity(dto))
                .collect(Collectors.toList());
    }

//    public List<LoaiSp> getAllLoaiSP(){
//        return loaiDao.findAll();
//    }
//    public List<SanPham> getSanPhamById(Integer id){
//        return dao.findByLoaiSp_Id(id);
//    }

//    @Transactional(rollbackFor = Exception.class)
//    public void createOrUpdateSPBySheet(List<SanPhamDto> list) {
//        list.stream().forEach(i -> {
//
//        });
//    }

}
