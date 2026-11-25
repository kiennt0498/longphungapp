import React, { useEffect, useMemo, useRef, useState } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { useNavigate } from "react-router-dom";

import { API_SOCKET } from "../../services/constans";

// UI
import NhanViecHeader from "./componen-mini/NhanViecHeader";
import NhanViecTabs from "./componen-mini/NhanViecTabs";
import ModalQR from "./QR/ModalQR";
import JobFocusOverlay from "./QR/JobFocusOverlay";

// Hooks
import { useNhanViec } from "./componen-mini/useNhanViec";
import { useJobSearch } from "./componen-mini/useJobSearch";
import { useJobFocus } from "./QR/useJobFocus";
import { useJobController } from "./QR/useJobController";
import CongViecService from "../../services/CongViecService";
import CongDoanService from "../../services/CongDoanService";

const NhanViecForm = () => {
  const stompClient = useRef(null);
  const navigate = useNavigate();
  const service = new CongViecService();
  const serviceCD = new CongDoanService();
  const maNV = localStorage.getItem("maNV");

  // ================= STATE =================
  const [page, setPage] = useState(1);
  const [total, setTotal] = useState(0);
  const pageRef = useRef(1);

  const [displayListNhan, setDisplayListNhan] = useState([]);
  const [selectedCongDoan, setSelectedCongDoan] = useState();

  const pageCache = useRef({});
  const [listNhan, setListNhan] = useState([]);
  const [listDaNhan, setListDaNhan] = useState([]);
  const [listDuyet, setListDuyet] = useState([]);
  const [listHoanThanh, setListHoanThanh] = useState([]);
  const currentDataPageRef = useRef(null);
  const [listCongDoan, setListCongDoan] = useState([]);

  const [activeTab, setActiveTab] = useState("1");

  const [allJobs, setAllJobs] = useState([]);
  const { handleScan, focusJobs, focusMode, scannedMa, closeFocus } =
    useJobController(allJobs);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [fileUp, setFileUp] = useState({});
  const [idDon, setIdDon] = useState();

  const [newTask, setNewTask] = useState(0);
  const [newTaskNhan, setNewTaskNhan] = useState(0);
  const [newTaskDuyet, setNewTaskDuyet] = useState(0);
  const [newTaskCompleted, setNewTaskCompleted] = useState(0);

  const currentList = useMemo(() => {
    switch (activeTab) {
      case "1":
        return listNhan;
      case "2":
        return listDaNhan;
      case "3":
        return listDuyet;
      case "4":
        return listHoanThanh;
      default:
        return [];
    }
  }, [activeTab, listNhan, listDaNhan, listDuyet, listHoanThanh]);

  console.log("found jobs", focusJobs);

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
  congDoanId = null
) => {
  const res = await service.getJobs(
    pageNo,
    50,
    congDoanId
  );

  const data = res.data;

  setPage(data.number + 1);
  setTotal(data.totalElements);

  setListNhan((prev) => {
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

  useEffect(() => {
    loadJobs(1);
    loadCongDoan();
  }, []);

const handlePageChange = (newPage) => {
  pageRef.current = newPage;
  setPage(newPage);

  loadJobs(newPage, selectedCongDoan ?? null);
};

const selectedCongDoanRef = useRef(null);

useEffect(() => {
  selectedCongDoanRef.current =
    selectedCongDoan;
}, [selectedCongDoan]);

  const handleJobsNhanUpdateRef = useRef(null);
  const handleJobsHoanThanhUpdateRef = useRef(null);
  const handleServerErrorRef = useRef(null);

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

        client.subscribe("/topic/jobs", () => {
          loadJobs(
            pageRef.current,
            selectedCongDoanRef.current ?? null
          );
        });

        client.subscribe(`/topic/jobsNhan/${maNV}`, (message) => {
          const data = JSON.parse(message.body);
          setListDaNhan(data);
          handleJobsNhanUpdateRef.current?.(data);
          console.count("socket jobs");
          setNewTaskNhan(data.length);
        });

        client.subscribe(`/topic/jobsduyet/${maNV}`, (message) => {
          const data = JSON.parse(message.body);
          console.log("data side: ", data.length);

          setListDuyet(data);
          setNewTaskDuyet(data.length);
        });

        client.subscribe(`/topic/jobshoanthanhtk/${maNV}`, (message) => {
          const data = JSON.parse(message.body);
          setListHoanThanh(data);
          handleJobsHoanThanhUpdateRef.current?.(data);
          setNewTaskCompleted(data.length);
        });

        client.subscribe(`/topic/jobsError/${maNV}`, (message) => {
          const errorMsg = typeof message.body === "string" ? message.body : JSON.stringify(message.body);
          handleServerErrorRef.current?.(errorMsg);
        });

        sendTacVuData();
      },

      onDisconnect: () => {
        console.log("STOMP Disconnected");
      },

      onWebSocketClose: (event) => {
        console.log("WebSocket Closed:", event);
      },

      onWebSocketError: (event) => {
        console.error("WebSocket Error:", event);
        handleServerErrorRef.current?.("Lỗi kết nối WebSocket");
      },

      onStompError: (frame) => {
        console.error("Broker Error:", frame);
        handleServerErrorRef.current?.(frame?.headers?.message || "Lỗi giao tiếp máy chủ");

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
  }, [maNV, navigate]);

  // ================= MERGE JOBS =================
  useEffect(() => {
    const merged = [...listNhan, ...listDaNhan].reduce((acc, job) => {
      if (!acc.find((j) => j.id === job.id)) acc.push(job);
      return acc;
    }, []);

    setAllJobs(merged);
  }, [listNhan, listDaNhan]);

  // ================= HOOKS =================
  const {
    handleNhanViec,
    handleNopViec,
    handHoanDon,
    loadingNhanId,
    loadingNopId,
    handleJobsNhanUpdate,
    handleJobsHoanThanhUpdate,
    handleServerError,
  } = useNhanViec(
    stompClient,
    maNV,
    {
      fileUp,
      setFileUp,
      idDon,
      setIdDon,
      setIsModalOpen,
    },
  );

  handleJobsNhanUpdateRef.current = handleJobsNhanUpdate;
  handleJobsHoanThanhUpdateRef.current = handleJobsHoanThanhUpdate;
  handleServerErrorRef.current = handleServerError;

  // ================= ACTIONS =================
  const sendTacVuData = () => {
    if (stompClient.current?.connected) {
      stompClient.current.publish({ destination: "/app/getJobs" });
      stompClient.current.publish({
        destination: "/app/getJobsNhan",
        body: maNV,
      });
      stompClient.current.publish({
        destination: "/app/getJobsDuyet",
        body: maNV,
      });
      stompClient.current.publish({
        destination: "/app/getJobsTKHoanThanh",
        body: maNV,
      });
    }
  };

  const handleScanQR = (value) => {
    handleScan(value, currentList);
    setIsModalOpen(false);
  };

  const handleTabClick = (key) => {
    setActiveTab(key);
    if (key === "4") setNewTaskCompleted(0);
  };

const handleFilterCongDoan = () => {
  loadJobs(1, selectedCongDoan ?? null);
};

  // ================= RENDER =================
  return (
    <>
      <NhanViecHeader
        onScanClick={() => setIsModalOpen(true)}
        listCongDoan={listCongDoan}
        selectedCongDoan={selectedCongDoan}
        setSelectedCongDoan={setSelectedCongDoan}
        onFilter={handleFilterCongDoan}
      />

      <NhanViecTabs
        listNhan={listNhan}
        listDaNhan={listDaNhan}
        listDuyet={listDuyet}
        listHoanThanh={listHoanThanh}
        newTask={newTask}
        page={page}
        total={total}
        setNewTask={setNewTask}
        newTaskNhan={newTaskNhan}
        newTaskDuyet={newTaskDuyet}
        newTaskCompleted={newTaskCompleted}
        onNhanViec={handleNhanViec}
        onNopViec={handleNopViec}
        onHoanDon={handHoanDon}
        handleChangePage={handlePageChange}
        onTabClick={handleTabClick}
        setFileUp={setFileUp}
        loadingNhanId={loadingNhanId}
        loadingNopId={loadingNopId}
      />

      <JobFocusOverlay
        visible={focusMode}
        jobs={focusJobs}
        scannedMa={scannedMa}
        onClose={closeFocus}
        handleNopViec={handleNopViec}
        handleNhanViec={handleNhanViec}
        handHoanDon={handHoanDon}
        loadingNhanId={loadingNhanId}
        loadingNopId={loadingNopId}
      />

      <ModalQR
        isModalOpen={isModalOpen}
        handleCancel={() => setIsModalOpen(false)}
        onScan={handleScanQR}
      />
    </>
  );
};

export default NhanViecForm;
