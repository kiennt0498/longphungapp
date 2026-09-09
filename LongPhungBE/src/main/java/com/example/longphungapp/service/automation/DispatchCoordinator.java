package com.example.longphungapp.service.automation;


import com.example.longphungapp.Interface.DispatchStrategy;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import com.example.longphungapp.fileEnum.TrangThai;
import com.example.longphungapp.repository.CongViecCTRepository;
import com.example.longphungapp.repository.NhanVienRepository;
import com.example.longphungapp.service.ThongBaoDonHangService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchCoordinator {

    private final CongViecCTRepository congViecCTRepository;
    private final NhanVienRepository nhanVienRepository;
    private final DispatchStrategyFactory strategyFactory;


    /**
     * Có Job mới
     */
    public void dispatchForJob(Long jobId) {

        log.info("dispatchForJob run");

        CongViecCT job = congViecCTRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy công việc"));

        LoaiCongDoan type = job.getCongDoan().getLoaiCongDoan();

        DispatchStrategy strategy =
                strategyFactory.getStrategy(type);

        strategy.dispatch(job);


    }

    /**
     * Nhân viên vừa online
     */
    public void dispatchForEmployee(String maNV, List<LoaiCongDoan> list) {

        log.info("Dispatch employee {}", maNV);

        list.forEach(i -> {
            strategyFactory
                    .getStrategy(i)
                    .dispatchForEmployee(maNV);
        });

    }

    /**
     * Nhân viên vừa hoàn thành công việc
     */
    public void dispatchNextJob(String maNV) {

        log.info("Dispatch next job {}", maNV);



        strategyFactory
                .getStrategy(LoaiCongDoan.AUTO)
                .dispatchNextJob(maNV);

    }

    public void dispatchNextAfterComplete(
            Long newJobId,
            String maNV
    ) {

        // 1. Nếu có job mới được tạo
        if (newJobId != null) {

            CongViecCT job = congViecCTRepository.findById(newJobId)
                    .orElse(null);

            if (job != null) {

                LoaiCongDoan loai =
                        job.getCongDoan().getLoaiCongDoan();

                // AUTO:
                // Không dispatch riêng.
                // Để dispatchNextJob(maNV) chọn.
                if (loai == LoaiCongDoan.AUTO) {

                    dispatchNextJob(maNV);
                    return;
                }

                // CHI_DINH / CO_DINH:
                // Dispatch ngay theo rule của công đoạn.
                dispatchForJob(job.getId());

                // Kiểm tra lại nhân viên vừa hoàn thành
                // còn rảnh hay đã được dispatchForJob lấy mất.
                NhanVien nv = nhanVienRepository.findById(maNV)
                        .orElse(null);

                if (nv == null) {
                    return;
                }

                if (nv.getTrangThai() != TrangThai.CHO_NHAN_DON) {
                    return;
                }
            }
        }

        // Không có job mới hoặc NV vẫn còn rảnh
        dispatchNextJob(maNV);
    }


}
