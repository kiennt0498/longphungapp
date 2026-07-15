package com.example.longphungapp.controller;

import com.example.longphungapp.dto.DonHangDto;
import com.example.longphungapp.dto.DonHangSheetDto;
import com.example.longphungapp.dto.KpiTTNVDto;
import com.example.longphungapp.dto.SanPhamDto;
import com.example.longphungapp.service.DonHangService;
import com.example.longphungapp.service.NhanVienService;
import com.example.longphungapp.service.SanPhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sheet")
@CrossOrigin
@RequiredArgsConstructor
public class Sheetcontroller {
    private final DonHangService donHangService;
    private final SanPhamService sanPhamService;
    private final NhanVienService nhanVienService;


    @PostMapping("/createDH")
    public void createDonHang(@RequestBody List<DonHangSheetDto> list) {
        donHangService.createDonBySheet(list);
    }

    @PostMapping("/createSP")
    public void createSP(@RequestBody List<SanPhamDto> list) {
        sanPhamService.importSanPhamFromSheet(list);
        System.out.println("run");
    }

    @PostMapping("/getKpi")
    public void getKpi(@RequestBody List<KpiTTNVDto> list) {
        nhanVienService.getKpiBySheet(list);
    }
}
