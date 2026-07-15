import React, { useEffect, useRef, useState } from "react";
import QLHeard from "./QLHeard";
import NhanCV from "../congViec/NhanCV";
import { useNavigate } from "react-router-dom";
import CongViecService from "../../services/CongViecService";
import CongDoanService from "../../services/CongDoanService";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { API_SOCKET } from "../../services/constans";
import { Divider } from "antd";
import DonHangService from "../../services/DonHangService";
import NhanVienService from "../../services/NhanVienService";
import DHQL from "./DHQL";
import { toast } from "react-toastify";

export default function useQLCV() {
  const stompClient = useRef(null);
  const subscriptionRef = useRef(null);
  const navigate = useNavigate();
  const service = new DonHangService();
  const serviceCD = new CongDoanService();
  const serviceNV = new NhanVienService();
  const maNV = localStorage.getItem("maNV");

  // ================= STATE =================
  const [page, setPage] = useState(1);
  const [total, setTotal] = useState(0);
  const pageRef = useRef(1);

  const [displayListNhan, setDisplayListNhan] = useState([]);
  const [selectedCongDoan, setSelectedCongDoan] = useState();
  const [selectedNhanVien, setSelectedNhanVien] = useState();
  const [selectedTrangThai, setSelectedTrangThai] = useState();


  const pageCache = useRef({});
  const [listNhan, setListNhan] = useState([]);
  const [listNhanVien, setListNhanVien] = useState([])

  const currentDataPageRef = useRef(null);
  const [listCongDoan, setListCongDoan] = useState([]);



  const [idDon, setIdDon] = useState();
  const [dataCT, setDataCT] = useState();
  const [loading, setLoading] = useState(false);
  const [newTask, setNewTask] = useState(0);


  const isSameData = (oldData, newData) => {
    if (!oldData || oldData.length !== newData.length) return false;

    return oldData.every(
      (item, index) =>
        item.id === newData[index]?.id &&
        item.trangThai === newData[index]?.trangThai &&
        item.soLuongConLai === newData[index]?.soLuongConLai,
    );
  };

  const loadJobs = async (
  pageNo = 1,
  congDoanId = null,
  idNV = null,
  trangThai,
  key
) => {
  let data;


    const res = await service.getAllJobs(pageNo, 50, congDoanId, idNV,trangThai);
    data = res.data;

    console.log("Backend content:", res.data);
    

  setPage(data.number + 1);
  setTotal(data.totalElements);

  setListNhan((prev) => {
    console.log("Set state:", data.content);
    const samePage = currentDataPageRef.current === pageNo;

    if (samePage && isSameData(prev, data.content)) {
      return prev;
    }

    currentDataPageRef.current = pageNo;
    return data.content;
  });
};
  const loadCongDoan = async () => {
    const resCD = await serviceCD.getListCD();
    console.log("resCD: ", resCD.data);
    setListCongDoan(resCD.data);
  };

    const loadNhanVien = async () => {
    const resNV = await serviceNV.getListEmpSX();
    setListNhanVien(resNV.data);
  };

  useEffect(() => {
    loadJobs(1);
    loadCongDoan();
    loadNhanVien();
  }, []);

  const handlePageChange = (newPage) => {
    pageRef.current = newPage;
    setPage(newPage);

    loadJobs(newPage, selectedCongDoan ?? null);
  };

  const selectedCongDoanRef = useRef(null);

  useEffect(() => {
    selectedCongDoanRef.current = selectedCongDoan;
  }, [selectedCongDoan]);

  // ================= SOCKET =================
  useEffect(() => {
    const token = localStorage.getItem("token");

    const client = new Client({
      // Luôn tạo socket mới
      webSocketFactory: () => {
        const socket = new SockJS(API_SOCKET);

        socket.onclose = (e) => {
          console.log("Socket closed:", e);

          // Chỉ logout khi thực sự bị từ chối quyền
          if (e?.status === 403) {
            navigate("/login");
          }
        };

        return socket;
      },

      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },

      // Tự reconnect sau 5 giây
      reconnectDelay: 5000,

      // Heartbeat
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      onConnect: () => {
        console.log("STOMP Connected");

        client.subscribe("/topic/jobs/all", () => {
         loadJobs(1, selectedCongDoan ?? null, selectedNhanVien ?? null, selectedTrangThai ?? null);
        });

        if (idDon) {
          subscribeTraCuu(idDon, true);
        }
        
      },
     
      onDisconnect: () => {
        console.log("STOMP Disconnected");
      },

      onWebSocketClose: (event) => {
        console.log("WebSocket Closed:", event);
      },

      onWebSocketError: (event) => {
        console.error("WebSocket Error:", event);
      },

      onStompError: (frame) => {
        console.error("Broker Error:", frame);

        // Chỉ logout nếu backend báo Unauthorized
        if (
          frame?.headers?.message?.includes("401") ||
          frame?.headers?.message?.includes("403")
        ) {
          navigate("/login");
        }
      },
    });

    stompClient.current = client;
    client.activate();

    return () => {
      client.deactivate();
    };
  }, [maNV, idDon, navigate]);

  const handleFilterCongDoan = () => { 
    loadJobs(1, selectedCongDoan ?? null, selectedNhanVien ?? null, selectedTrangThai ?? null);
  };

  // tra cuu

   const subscribeTraCuu = (value, isReconnect = false) => {
      if (!stompClient.current?.connected) return;
  
      // ❌ unsubscribe cũ
      if (subscriptionRef.current) {
        subscriptionRef.current.unsubscribe();
      }
  
      setLoading(true);
  
      // ✅ subscribe mới
      subscriptionRef.current = stompClient.current.subscribe(
        `/topic/tra-cuu/${value}`,
        (message) => {
          const res = JSON.parse(message.body);
  
          if (res.success) {
            setDataCT(res.data);
          } else {
            toast.warning(res.message || "Không tìm thấy đơn hàng");
          }
  
          
        },
      );
  
      // ❗ chỉ publish khi không phải reconnect
      if (!isReconnect) {
        stompClient.current.publish({
          destination: "/app/tra-cuu",
          body: value,
        });
      }
      setLoading(false);
    };

   const onSearch = (value) => {
    if (!value) return;

    setIdDon(value);

    if (!stompClient.current?.connected) {
      console.warn("Socket chưa connect");
      return;
    }

    subscribeTraCuu(value);
  };


  
  return (
    <>
    <h2 style={{ textAlign: "center" }}>
  Danh sách đơn hàng
</h2>
      <QLHeard
        listCongDoan={listCongDoan}
        listNhanVien={listNhanVien}
        selectedCongDoan={selectedCongDoan}
        setSelectedCongDoan={setSelectedCongDoan}
        selectedNhanVien={selectedNhanVien}
        setSelectedNhanVien={setSelectedNhanVien}
        selectedTrangThai={selectedTrangThai}
        setSelectedTrangThai={setSelectedTrangThai}
        onFilter={handleFilterCongDoan}
      />
      <Divider/>
      <DHQL
        page={page}
        total={total}
        handleChangePage={handlePageChange}
        listNhan={listNhan}
        setNewTask={setNewTask}
        newTask={newTask}
        loading={loading}
        dataCT={dataCT}
        onSearch={onSearch}
      />
    </>
  );
}
