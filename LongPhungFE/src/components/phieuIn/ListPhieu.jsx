import { Badge, Tabs } from "antd";
import React, {
  use,
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import PhieuCanIn from "./PhieuCanIn";
import PhieuDaIn from "./PhieuDaIn";
import { API_SOCKET } from "../../services/constans";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";


export default function ListPhieu() {
  const [listPhieuMK, setListPhieuMK] = useState([]);
  const [listPhieuUV, setListPhieuUV] = useState([]);
  const [listPhieuLazer, setListPhieuLazer] = useState([]);
  const [phieuHT, setPhieuHT] = useState([]);
  const [phieuNhan, setPhieuNhan] = useState([]);
  const [countPhieuMK, setCountPhieuMK] = useState(0);
  const [countPhieuUV, setCountPhieuUV] = useState(0);
  const [countPhieuLaze, setCountPhieuLaze] = useState(0);
  const [countPhieuNhan, setCountPhieuNhan] = useState(0);
  const [countPhieuHT, setCountPhieuHT] = useState(0);

  const maNV = localStorage.getItem("maNV");
  
  const stompClient = useRef(null);
  const navigate = useNavigate();

  const updateList = useCallback((msg, setList, setCount) => {
    try {
      const newData = JSON.parse(msg.body);
      setList(newData);
      setCount(newData.length);
    } catch (err) {
      console.error("Lỗi cập nhật dữ liệu:", err);
    }
  }, []);

  const getBackgroundColor = (createdAt) => {
    const totalMs = 24 * 60 * 60 * 1000; // 24h
    const elapsed = Date.now() - new Date(createdAt).getTime();
    const ratio = Math.min(elapsed / totalMs, 1); // 0 -> 1

    if (ratio < 0.5) return "#ffffff"; // trắng
    if (ratio < 0.8) return "#ffe5b4"; // cam nhạt
    return "#ffb4b4"; // đỏ nhạt
  };

  useEffect(() => {
    const socket = new SockJS(API_SOCKET);
    stompClient.current = new Client({
      webSocketFactory: () => socket,
      onConnect: () => {
        const subs = [
          [`/topic/phieu-in-mk/`, setListPhieuMK, setCountPhieuMK],
          [`/topic/phieu-in-uv/`, setListPhieuUV, setCountPhieuUV],
          [`/topic/phieu-in-laze/`, setListPhieuLazer, setCountPhieuLaze],
          [`/topic/phieu-in-ht/${maNV}`, setPhieuHT, setCountPhieuHT],
          [`/topic/phieu-in-nhan/${maNV}`, setPhieuNhan, setCountPhieuNhan],
        ];

        subs.forEach(([topic, setList, setCount]) => {
          stompClient.current.subscribe(topic, (msg) =>
            updateList(msg, setList, setCount)
          );
        });

        ["getListPhieuMK", "getListPhieuUV", "getListPhieuLaze", "getListPhieuHT", "getListPhieuDaNhan",].forEach((dest) => {
          stompClient.current.publish({
            destination: `/app/${dest}`,
            body: maNV,
          });
        });
      },
      onWebSocketError: (error) => {
        console.error("WebSocket error:", error);
        if (error?.message?.includes("403")) {
          navigate("/login");
        }
      },
      onStompError: (frame) => {
        console.error("STOMP error:", frame);
        navigate("/login");
      },
    });

    stompClient.current.activate();
    return () => stompClient.current?.deactivate();
  }, [maNV, updateList]);

  const handleXacNhan = (item) => {
    console.log(item);
    
    const payload = JSON.stringify({ id: item.id, maNV });
    try {
      stompClient.current.publish({
      destination: "/app/setDaIn",
      body:payload,
    });
    toast.success("Xác nhận in phiếu");
    } catch (error) {
      console.log("error", error);
    }
  };

   const handleNhan = (item) => {
    console.log(item);
    
    const payload = JSON.stringify({ id: item.id, maNV });
    try {
      stompClient.current.publish({
      destination: "/app/setPhieuNhan",
      body:payload,
    });
    toast.success("Xác nhận phiếu thành công");
    } catch (error) {
      console.log("error", error);
    }
  };

  const handleHuy = (item) => {
  }


  console.log("phieuHt", phieuHT);
  

  const tabLabels = useMemo(
    () => ({
      dsmk: (
        <span>
          Phiếu móc khóa cần in {" "}
          {listPhieuMK.length > 0 && (
            <Badge count={listPhieuMK.length} overflowCount={99} />
          )}
        </span>
      ),
      dsuv: (
        <span>
          Phiếu UV cần in {" "}
          {listPhieuUV.length > 0 && (
            <Badge count={listPhieuUV.length} overflowCount={99} />
          )}
        </span>
      ),
      dslaze: (
        <span>
          Phiếu lazer cần in {" "}
          {listPhieuLazer.length > 0 && (
            <Badge count={listPhieuLazer.length} overflowCount={99} />
          )}
        </span>
      ),
      dn: (
        <span>
          Phiếu đã nhận{" "}
          {phieuNhan.length > 0 && (
            <Badge count={phieuNhan.length} overflowCount={99} />
          )}
        </span>
      ),
      ht: (
        <span>
          Phiếu đã in{" "}
          {phieuHT.length > 0 && (
            <Badge count={phieuHT.length} overflowCount={99} />
          )}
        </span>
      ),
    }),
    [listPhieuMK.length, listPhieuUV.length, listPhieuLazer.length, phieuNhan.length, phieuHT.length]
  );

  const tabsItems = useMemo(
    () => [
      {
        key: "1",
        label: tabLabels.dsmk,
        children: (
          <PhieuCanIn
            listPhieu={listPhieuMK}
            nhan={true}
            handleNhan={handleNhan}
            setListPhieu={setListPhieuMK}
            setCountPhieu={setCountPhieuMK}
            handleXacNhan={handleXacNhan}
            bgColor={getBackgroundColor}
          />
        ),
      },
      {
        key: "2",
        label: tabLabels.dsuv,
        children: (
          <PhieuCanIn
            listPhieu={listPhieuUV}
            nhan={true}
            handleNhan={handleNhan}
            setListPhieu={setListPhieuUV}
            setCountPhieu={setCountPhieuUV}
            handleXacNhan={handleXacNhan}
            bgColor={getBackgroundColor}
          />
        ),
      },
      {
        key: "3",
        label: tabLabels.dslaze,
        children: (
          <PhieuCanIn
            listPhieu={listPhieuLazer}
            nhan={true}
            handleNhan={handleNhan}
            setListPhieu={setListPhieuLazer}
            setCountPhieu={setCountPhieuLaze}
            handleXacNhan={handleXacNhan}
            bgColor={getBackgroundColor}
          />
        ),
      },
      {
        key: "4",
        label: tabLabels.dn,
        children: (
          <PhieuCanIn
            listPhieu={phieuNhan}
            nhan={false}
            handleNhan={handleNhan}
            setListPhieu={setListPhieuLazer}
            setCountPhieu={setCountPhieuLaze}
            handleXacNhan={handleXacNhan}
            bgColor={getBackgroundColor}
          />
        ),
      },
      {
        key: "5",
        label: tabLabels.ht,
        children: (
          <PhieuDaIn
            phieuHT={phieuHT}
            setPhieuHT={setPhieuHT}
            setCountPhieuHT={setCountPhieuHT}
            bgColor={getBackgroundColor}
          />
        ),
      },
    ],
    [listPhieuMK, listPhieuUV, listPhieuLazer, phieuNhan, phieuHT]
  );

  return <Tabs type="card" defaultActiveKey="1" items={tabsItems} />;
}
