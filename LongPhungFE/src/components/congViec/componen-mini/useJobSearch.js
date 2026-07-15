import { toast } from "react-toastify";

export const useJobSearch = (setSearchKeyword) => {
 const handleFindJobs = (input) => {
  if (!input) {
    setSearchKeyword("");
    return;
  }

  let keyword = input;

  try {
    const parsed = JSON.parse(input);
    if (parsed.type === "DON_HANG") {
      keyword = parsed.maDonHang;
    }
  } catch {}

  setSearchKeyword(keyword);
};

  return { handleFindJobs };
};