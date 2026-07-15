// src/utils/axiosClient.js
import axios from "axios";
import { toast } from "react-toastify";

const API_BASE = process.env.REACT_APP_API_BASE_URL || "http://localhost:8080";

const axiosClient = axios.create({
  baseURL: API_BASE,
  headers: {
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      if (window.location.pathname !== "/login") {
        toast.error("Phiên đăng nhập đã hết. Vui lòng đăng nhập lại.");
        sessionStorage.clear();
        localStorage.clear();
        window.location.href = "/login"; // chỉ khi không phải trang login
      }
    }
    return Promise.reject(err);
  }
);
export default axiosClient;