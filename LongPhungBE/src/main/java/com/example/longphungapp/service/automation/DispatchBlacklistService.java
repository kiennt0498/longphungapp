package com.example.longphungapp.service.automation;

import com.example.longphungapp.entity.CongViecCT;

import com.example.longphungapp.entity.DispatchBlackList;
import com.example.longphungapp.entity.NhanVien;

import com.example.longphungapp.repository.DispatchBlackListRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DispatchBlacklistService {
    private final DispatchBlackListRepository dao;



    public Set<String> getListMaNVBlackList(Long idCV){
        return dao.findByCongViecCT_Id(idCV).stream().map(i-> i.getNhanVien().getId()).collect(Collectors.toSet());
    }

    public Set<Long> getListCVBlackList(String maNV){
        return dao.findByNhanVien_Id(maNV).stream().map(i->i.getCongViecCT().getId()).collect(Collectors.toSet());
    }

    public void add(CongViecCT job, NhanVien nv){

        if(dao.existsByCongViecCT_IdAndNhanVien_Id(
                job.getId(),
                nv.getId())){
            return;
        }

        var entity = new DispatchBlackList();
        entity.setCongViecCT(job);
        entity.setNhanVien(nv);
        entity.setNgayTao(LocalDateTime.now());

        dao.save(entity);

    }

    public boolean isBlacklisted(Long jobId,String maNV){

        return dao.existsByCongViecCT_IdAndNhanVien_Id(jobId,maNV);
    }

    public void clear(CongViecCT cv){
        dao.deleteByCongViecCT(cv);
    }

}
