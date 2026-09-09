package com.example.longphungapp.service.automation;

import com.example.longphungapp.dto.CongViecCTDto;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.service.CongViecService;
import com.example.longphungapp.service.ThongBaoDonHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignJobService {
    private final CongViecCTRepository congViecCTRepository;
    private final NhanVienRepository nhanVienRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public void assign(CongViecCT job, NhanVien employee) {

        job.setNhanVien(employee);
        job.setTrangThai(TrangThai.DANG_SAN_XUAT);
        job.setNgayNhan(LocalDateTime.now());
        congViecCTRepository.save(job);

        employee.setTrangThai(TrangThai.DANG_SAN_XUAT);
        nhanVienRepository.save(employee);

        publisher.publishEvent(new JobAssignedEvent(employee.getId()));
    }
}
