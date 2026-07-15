import axios from "axios";
import axiosClient from "../redux/axiosClient";
import { API_AUTH } from "./constans";

export default class AuthService {
  login(data) {
    return axiosClient.post(API_AUTH+"/login", data);
  }

  me() {
    return axiosClient.get(API_AUTH + "/me");
  }

  logout() {
    return axiosClient.post(API_AUTH +"/logout");
  }
}
