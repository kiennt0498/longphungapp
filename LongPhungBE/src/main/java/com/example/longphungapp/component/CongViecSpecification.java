package com.example.longphungapp.component;

import com.example.longphungapp.dto.JobFilter;
import com.example.longphungapp.entity.CongViecCT;
import com.example.longphungapp.entity.DonHang;
import com.example.longphungapp.entity.DonHangCT;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

public class CongViecSpecification {

    public static Specification<CongViecCT> filter(JobFilter filter) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getTrangThai() != null) {
                predicates.add(
                        cb.equal(
                                root.get("trangThai"),
                                filter.getTrangThai()
                        )
                );
            }

            if (filter.getCongDoanId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("congDoan").get("id"),
                                filter.getCongDoanId()
                        )
                );
            }

            if (StringUtils.hasText(filter.getMaNhanVien())) {
                predicates.add(
                        cb.equal(
                                root.get("nhanVien").get("id"),
                                filter.getMaNhanVien()
                        )
                );
            }

            if (StringUtils.hasText(filter.getMaDonHang())) {

                Join<CongViecCT, DonHangCT> dhct =
                        root.join("donHangCT");

                Join<DonHangCT, DonHang> dh =
                        dhct.join("donHang");

                predicates.add(
                        cb.like(
                                cb.lower(dh.get("maDonHang")),
                                "%" + filter.getMaDonHang().toLowerCase() + "%"
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
