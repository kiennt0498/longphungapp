import React, {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import { useNavigate } from "react-router-dom";
import { API_SOCKET } from "../../services/constans";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { toast } from "react-toastify";
import { Badge, Tabs } from "antd";
import XacNhanPhieu from "./XacNhanPhieu";
import QuyTrinhSX from "./QuyTrinhSX";
import QuyTrinhHT from "./QuyTrinhHT";

function QuyTrinhList() {
  const [listPhieuXN, setListPhieuXN] = useState([]);
  const [phieuHT, setPhieuHT] = useState([]);
  const [listPhieuSX, setListPhieuSX] = useState([]);
  const [countPhieuSX, setCountPhieuSX] = useState(0);
  const [countPhieuXN, setCountPhieuXN] = useState(0);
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

  useEffect(() => {
    const socket = new SockJS(API_SOCKET);
    stompClient.current = new Client({
      webSocketFactory: () => socket,
      onConnect: () => {
        const subs = [
          [`/topic/phieu-in/${maNV}`, setListPhieuXN, setCountPhieuXN],
          [`/topic/phieu-in-ht/${maNV}`, setPhieuHT, setCountPhieuHT],
        ];

        subs.forEach(([topic, setList, setCount]) => {
          stompClient.current.subscribe(topic, (msg) =>
            updateList(msg, setList, setCount)
          );
        });

        ["getListPhieu", "getListPhieuHT"].forEach((dest) => {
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

    const payload = JSON.stringify({ id: item.maDonHang, maNV });
    try {
      stompClient.current.publish({
        destination: "/app/setDaIn",
        body: payload,
      });
      toast.success("Xác nhận phiếu thành công");
    } catch (error) {
      console.log("error", error);
    }
  };

  const handleHuy = (item) => {};

  const tabLabels = useMemo(
    () => ({
      ds: (
        <span>
          Phiếu cần XN{" "}
          {listPhieuXN.length > 0 && (
            <Badge count={listPhieuXN.length} overflowCount={99} />
          )}
        </span>
      ),
      sx: (
        <span>
          Phiếu SX{" "}
          {phieuHT.length > 0 && (
            <Badge count={phieuHT.length} overflowCount={99} />
          )}
        </span>
      ),
      ht: (
        <span>
          Phiếu HT{" "}
          {phieuHT.length > 0 && (
            <Badge count={phieuHT.length} overflowCount={99} />
          )}
        </span>
      ),
    }),
    [listPhieuXN.length, phieuHT.length]
  );

  const tabsItems = useMemo(
    () => [
      {
        key: "1",
        label: tabLabels.ds,
        children: <XacNhanPhieu />,
      },
      {
        key: "2",
        label: tabLabels.sx,
        children: <QuyTrinhSX />,
      },
      {
        key: "3",
        label: tabLabels.ht,
        children: <QuyTrinhHT />,
      },
    ],
    [listPhieuXN, phieuHT]
  );

  return <Tabs type="card" defaultActiveKey="1" items={tabsItems} />;
}

export default QuyTrinhList;
