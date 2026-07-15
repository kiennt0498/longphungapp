import axiosClient from "../redux/axiosClient";
import { API_CV } from "./constans";

export default class CongViecService {
  scanQR = async (maDH) => {
    return await axiosClient.get(API_CV + "/qr/" + maDH);
  };

  getJobs = async (page, size, congDoanId) => {
    const params = {
      page: page - 1,
      size,
    };

    if (congDoanId != null) {
      params.congDoanId = congDoanId;
    }

    return axiosClient.get(`${API_CV}/jobs`, {
      params,
    });
  };



  
}
