import axiosClient from "../redux/axiosClient";
import { API_HOA_DON } from "./constans";

const maNV = localStorage.getItem("maNV");

export default class DonHangService {
  getListBill = async () => {
    return await axiosClient.get(API_HOA_DON);
  };
  insterBill = async (data) => {
    return await axiosClient.post(API_HOA_DON + "/create", data);
  };
  chotBill = async (id) => {
    return await axiosClient.put(
      API_HOA_DON + "/chotdon/" + id + "?maNV=" + maNV,
    );
  };
  deleteBill = async (id) => {
    return await axiosClient.delete(API_HOA_DON + "/delete/" + id);
  };
  getDonHangCT = async (id) => {
    return await axiosClient.get(API_HOA_DON + "/donct/" + id);
  };
    searchDonHangCT = async (id) => {
    return await axiosClient.get(API_HOA_DON + "/donct/search/" + id);
  };
  updateDonCT = async (id, data) => {
    return await axiosClient.put(API_HOA_DON + "/updateCT/" + id, data);
  };
  huyDonHang = async (data) => {
    return await axiosClient.put(API_HOA_DON + "/huydon?maNV=" + maNV, data);
  };
  getDonHuy = async (id) => {
    return await axiosClient.get(API_HOA_DON + "/donhuy/" + id);
  };
  createDonAo = async (data) => {
    return await axiosClient.post(API_HOA_DON + "/createDonAo", data);
  };
  setPhanPhoi = async (data) => {
    return await axiosClient.post(API_HOA_DON + "/setPhanPhoi", data);
  };
  getDonPhieu = async (id) => {
    return await axiosClient.get(API_HOA_DON + "/getDonGuiPhieu/" + id);
  };

  getDonHangQL = async (data, page, size) => {
    return axiosClient.post(
      API_HOA_DON + "/listDHQL?page=" + page + "&size=" + size,
      data,
    );
  };

  getDonHangNV = async (data, page, size) => {
    return axiosClient.post(
      API_HOA_DON + "/listDHNV?page=" + page + "&size=" + size,
      data,
    );
  };

    getAllJobs = async (page, size, congDoanId, maNV, trangThai) => {

      console.log("maNV: ", maNV);
      
    const params = {
      page: page - 1,
      size,
    };

    if (congDoanId != null) {
      params.congDoanId = congDoanId;
    }

    if (maNV != null) {
      params.maNV = maNV;
    }

    if (trangThai != null) {
      params.trangThai = trangThai
    }

    console.log('param data: ', params);
    

    return axiosClient.get(`${API_HOA_DON}/alljobs`, {
      params,
    });
  };
  updateDHCT = async ( data) => {
    return await axiosClient.put(API_HOA_DON + "/updateDHCT", data);
  }
}
