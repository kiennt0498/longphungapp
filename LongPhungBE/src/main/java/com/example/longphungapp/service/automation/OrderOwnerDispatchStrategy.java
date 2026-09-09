package com.example.longphungapp.service.automation;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.DispatchStrategy;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderOwnerDispatchStrategy implements DispatchStrategy {

    private final AssignJobService assignJobService;
    private final NhanVienRepository nhanVienRepository;
    private final JobPriorityEngine jobPriorityEngine;


    @Override
    public LoaiCongDoan getType() {
        return LoaiCongDoan.CHI_DINH;
    }

    @Override
    public void dispatch(CongViecCT job) {
        var nv = job.getDonHangCT().getDonHang().getNhanVien();
        assignJobService.assign(job, nv);

    }

    @Override
    public void dispatchForEmployee(String maNV) {
        var nv = filterBoPhan(maNV);
        if(nv == null){
            return;
        }

        var jobs = jobPriorityEngine.getCongViecChiDinhByNhanVien(maNV);
        if(jobs == null){
            return;
        }
        jobs.forEach(job -> {
            assignJobService.assign(job, nv);
        });
    }
    public NhanVien filterBoPhan(String maNV){
        var nv = nhanVienRepository.findById(maNV).orElseThrow(()-> new BadReqException("NhanVien not found"));
        if(nv.getBoPhan().getId() == 1){
            return null;
        }
        return nv;
    }
}
