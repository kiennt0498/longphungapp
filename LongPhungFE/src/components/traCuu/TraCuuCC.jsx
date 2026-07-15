import React, { useEffect, useRef, useState } from "react";
import { Row, Input, Divider, Col, Card, Spin, Table } from "antd";
import { FaSearch } from "react-icons/fa";
import ProductionTimeline from "./ProductionTimeline";
import SockJS from "sockjs-client";
import { API_SOCKET } from "../../services/constans";
import { Client } from "@stomp/stompjs";
import { toast } from "react-toastify";
import TraCuuService from "../../services/TraCuuService";
import { useLocation } from "react-router-dom";

const TraCuuCC = () => {
  const stompClient = useRef(null);
  const subscriptionRef = useRef(null);
  const traCuuService = new TraCuuService();

  const location = useLocation();
  const { value } = location.state || "";
  console.log(value);

  const [data, setData] = useState([]);
  const [maDon, setMaDon] = useState(null);
  const [loading, setLoading] = useState(false);
  const [tableData, setTableData] = useState([]);
  const columns = [
    {
      title: "Mã đơn hàng",
      dataIndex: "maDonHang",
      key: "maDonHang",
    },
  ];

  // 🔌 connect socket (1 lần duy nhất)
  useEffect(() => {
    const socket = new SockJS(API_SOCKET);
    const token = localStorage.getItem("token");

    stompClient.current = new Client({
      webSocketFactory: () => socket,

      reconnectDelay: 5000, // auto reconnect

      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },

      onConnect: () => {
        console.log("STOMP Connected");

        // 🔥 nếu đang tra cứu dở → subscribe lại
        if (maDon) {
          subscribeTraCuu(maDon, true);
        }
      },

      onStompError: (err) => console.log("STOMP Error", err),
      onWebSocketError: (err) => console.log("WS Error", err),
    });

    stompClient.current.activate();

    return () => {
      subscriptionRef.current?.unsubscribe();
      stompClient.current?.deactivate();
    };
  }, []);

  // 📡 subscribe logic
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
          setData(res.data);
        } else {
          toast.warning(res.message || "Không tìm thấy đơn hàng");
        }

        setLoading(false);
      },
    );

    // ❗ chỉ publish khi không phải reconnect
    if (!isReconnect) {
      stompClient.current.publish({
        destination: "/app/tra-cuu",
        body: value,
      });
    }
  };

  const handlSearch = async (value) => {
    if (!value) return;

    try {
      const res = await traCuuService.getTraCuu(value);
      const dataDH = res.data;

      if (dataDH) {
        const listMaDH = dataDH.map((i) => ({ maDonHang: i.maDonHang }));
        const rowData = listMaDH.map((item, index) => ({
          ...item,
          key: index,
        }));
        setTableData(rowData);
      } else {
        toast.warning(data.message || "Không tìm thấy đơn hàng");
        setTableData([]);
      }
    } catch (error) {
      console.log(error);
    }
  };

  // 🔍 search
  const onSearch = (value) => {
    if (!value) return;

    setMaDon(value);

    if (!stompClient.current?.connected) {
      console.warn("Socket chưa connect");
      return;
    }

    subscribeTraCuu(value);
  };

  return (
    <>
      <label
        style={{
          display: "block",
          textAlign: "center",
          fontSize: 18,
          fontWeight: 600,
          marginBottom: 16,
        }}
      >
        Tra cứu công đoạn
      </label>

      <Row>
        <Input.Search
          placeholder="Nhập mã đơn hàng..."
          enterButton={<FaSearch />}
          onSearch={handlSearch}
          allowClear
        />
      </Row>

      <Divider />

      <Row gutter={16}>
        <Col xs={24} lg={12}>
          <Table
            columns={columns}
            dataSource={tableData}
            onRow={(record) => ({
              onClick: () => {
                // gọi socket tra cứu
                onSearch(record.maDonHang);
              },
            })}
          />
        </Col>

        <Col xs={24} lg={12}>
          <Card title="Công đoạn sản xuất" bodyStyle={{ padding: "3%" }}>
            <Spin spinning={loading}>
              <ProductionTimeline data={data} isCustomer />
            </Spin>
          </Card>
        </Col>
      </Row>
    </>
  );
};

export default TraCuuCC;
