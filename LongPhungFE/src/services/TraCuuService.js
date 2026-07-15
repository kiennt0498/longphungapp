import React from "react";
import axiosClient from "../redux/axiosClient";
import { API_TRA_CUU } from "./constans";

export default class TraCuuService {
  getTraCuu = async (maDon) => {
    return await axiosClient.get(API_TRA_CUU, {
      params: {
        id: maDon,
      },
    });
  };
}
