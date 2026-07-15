import { useState, useMemo } from "react";
import { toast } from "react-toastify";
import CongViecService from "../../../services/CongViecService";

export const useJobController = (allJobs) => {
  const [searchKeyword, setSearchKeyword] = useState("");
  const [focusJobs, setFocusJobs] = useState({});
  const [focusMode, setFocusMode] = useState(false);
  const [scannedMa, setScannedMa] = useState(null);
  const server = new CongViecService();

  // ================= PARSE INPUT =================
  const parseInput = (input) => {
    let keyword = input;

    try {
      const parsed = JSON.parse(input);
      if (parsed.type === "DON_HANG") {
        keyword = parsed.maDonHang;
      }
    } catch {}

    return keyword?.trim().toLowerCase();
  };

  // ================= SEARCH CORE =================
  const findJobs = async (keyword) => {
    console.log("Tìm kiếm công việc với keyword:", keyword);
    try {
      const res = await server.scanQR(keyword);
      console.log("res data ", res.data);

      return res.data || [];
    } catch (error) {
      toast.error("Lỗi khi tìm kiếm công việc");
      return [];
    }
  };

  // ================= HANDLE SEARCH =================

  // ================= HANDLE SCAN =================
  const handleScan = async (input, currentList) => {
    if (!allJobs?.length) {
      toast.error("Danh sách chưa sẵn sàng");
      return;
    }

    const keyword = parseInput(input);

    const found = await findJobs(keyword);
    console.log("found scan", found);

    setFocusJobs(found);
    setFocusMode(true);
    setScannedMa(keyword);
    setSearchKeyword(""); // clear search
    return;
  };

  const closeFocus = () => {
    setFocusMode(false);
    setFocusJobs([]);
    setScannedMa(null);
  };

  return {
    searchKeyword,
    setSearchKeyword,

    handleScan,
    focusJobs,
    focusMode,
    scannedMa,
    closeFocus,
  };
};
