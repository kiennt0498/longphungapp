package com.example.longphungapp.service.automation;

import com.example.longphungapp.Exception.BadReqException;
import com.example.longphungapp.Interface.DispatchStrategy;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AutoDispatchStrategy implements DispatchStrategy {

    private final EmployeeDispatchEngine dispatchEngine;
    private final JobPriorityEngine jobPriorityEngine;
    private final AssignJobService assignJobService;
    private final NhanVienRepository nhanVienRepository;
    private final CongViecCTRepository congViecCTRepository;
    private final KpiBalanceService kpiBalanceService;


    @Override
    public LoaiCongDoan getType() {
        return LoaiCongDoan.AUTO;
    }

    @Override
    public void dispatch(CongViecCT job) {
        log.info("dispatch auto run");
        var nv = dispatchEngine.getNhanVienByDispatch(job.getCongDoan().getId());
        if (nv == null) {
            return;
        }
        assignJobService.assign(job, nv);

    }

    @Override
    public void dispatchForEmployee(String maNV) {

        var nv = filterBoPhan(maNV);
        if(nv == null){
            return;
        }
        boolean check = congViecCTRepository.existsByTrangThaiAndNhanVien_Id(TrangThai.DANG_SAN_XUAT, maNV);
        if (check) {
            return;
        }
        var jobs = jobPriorityEngine.getCongViecByNhanVien(maNV);
        if(jobs == null){
            return;
        }
        assignJobService.assign(jobs, nv);
    }

    @Override
    public void dispatchNextJob(String maNV) {
        var nv = filterBoPhan(maNV);
        if(nv == null){
            return;
        }
        KpiBalanceService.KpiBalanceResult kpiBalance =
                kpiBalanceService.calculate(maNV);

        var job =
                jobPriorityEngine.getNextCongViecByNhanVien(
                        maNV,
                        kpiBalance
                );
        if(job == null){
            return;
        }
        assignJobService.assign(job, nv);
    }

    public NhanVien filterBoPhan(String maNV){
        var nv = nhanVienRepository.findById(maNV).orElseThrow(()-> new BadReqException("NhanVien not found"));
        if(nv.getBoPhan().getId() == 1){
            return null;
        }
        return nv;
    }


}
