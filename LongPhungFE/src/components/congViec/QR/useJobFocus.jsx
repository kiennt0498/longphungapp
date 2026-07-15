import { useState } from "react";
import { toast } from "react-toastify";

export const useJobFocus = (jobs) => {
  const [focusJobs, setFocusJobs] = useState([]);
  const [focusMode, setFocusMode] = useState(false);
  const [scannedMa, setScannedMa] = useState(null);

  console.log(jobs);

  const handleScan = (data) => {
    if (!jobs?.length) {
      toast.error("Danh sách chưa sẵn sàng");
      return;
    }

    let maDonHang = data;

    try {
      const parsed = JSON.parse(data);
      if (parsed.type === "DON_HANG") {
        maDonHang = parsed.maDonHang;
      }
    } catch {}

    const found = jobs.filter((job) => {
      const ma = job.donHangCT?.donHang?.maDonHang ?? "";

      // Nếu mã scan tồn tại chính xác trong danh sách
      const hasExactMatch = jobs.some(
        (j) => j.donHangCT?.donHang?.maDonHang === maDonHang,
      );

      // Ưu tiên match tuyệt đối
      if (hasExactMatch) {
        return ma === maDonHang;
      }

      // Nếu không có mã chính xác thì tìm theo prefix
      return ma.startsWith(maDonHang);
    });

    if (!found.length) {
      toast.error("Không tìm thấy công việc");
      return;
    }

    setScannedMa(maDonHang);
    setFocusJobs(found);
    setFocusMode(true);
  };

  const closeFocus = () => {
    setFocusMode(false);
    setFocusJobs([]);
    setScannedMa(null);
  };

  return {
    focusJobs,
    focusMode,
    scannedMa,
    handleScan,
    closeFocus,
    setFocusJobs,
    setFocusMode,
  };
};
