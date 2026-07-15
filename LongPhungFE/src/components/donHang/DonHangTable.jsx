import { Button, Flex, Space, Table, Tag } from 'antd';
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import StatusTag from '../common/statusUtils';
import SockJS from 'sockjs-client';
import { API_SOCKET } from '../../services/constans';
import { Client } from '@stomp/stompjs';
import DonHangService from '../../services/DonHangService';
import { useNavigate } from 'react-router-dom';

export default function DonHangTable() {

  const [listDonHang, setListDonHang] = useState([]);
  const [listDonHangQL, setListDonHangQL] = useState([]);

    const stompClient = useRef(null);
    const service = useMemo(() => new DonHangService(), []);
    const navigate = useNavigate();
    const maNV = localStorage.getItem("maNV");

    const updateList = useCallback((msg, setList) => {
        try {
          const newData = JSON.parse(msg.body);
          setList(newData);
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
            ["/topic/donnhan", setListDonHangQL],
            // [`/topic/donchoduyet/${maNV}`, setListCD, setCountCD],
            // [`/topic/donduyet/${maNV}`, setListXN, setCountXN],
            [`/topic/donPhieu/${maNV}`, setListDonHang],
          ];
  
          subs.forEach(([topic, setList]) => {
            stompClient.current.subscribe(topic, (msg) =>
              updateList(msg, setList)
            );
          });
  
          // ["getDonHang", "getDonChoDuyet", "getDonDuyet", "getDonHT", "getDonHuy"].forEach(dest => {
          //   stompClient.current.publish({ destination: `/app/${dest}`, body: maNV });
          // });
          ["getDonHT", "getDonHuy", "getDonPhieu"].forEach((dest) => {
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

    const columns = [
  {
    title: 'STT',
    dataIndex: 'stt',
    width: '10%',
    key: 'stt',
  },
  {
    title: 'Mã đơn hàng',
    dataIndex: 'age',
    width: '50%',
    key: 'age',
  },

  {
  title: 'Tình trạng',
  key: 'tags',
  dataIndex: 'tags',
  width: '20%',
  render: (_, { tags }) => (
    <StatusTag status={tags} />
  ),
},
  {
    title: 'Hàng động',
    key: 'action',
    width: '20%',
    render: (_, record) => (
      <Space size="medium">
        <Button type="primary">Tra cứu</Button>
        <Button type="default" style={{marginLeft:"100%"}}>Hủy đơn</Button>
      </Space>
    ),
  },
];
const data = [
  {
    key: '1',
    stt: 1,
    name: 'John Brown',
    age: 32,
    address: 'New York No. 1 Lake Park',
    tags: "HUY",
  },
  {
    key: '2',
    stt: 2,     
    name: 'Jim Green',
    age: 42,
    address: 'London No. 1 Lake Park',
    tags: 'THIET_KE',
  },
  {
    key: '3',
    name: 'Joe Black',
    age: 32,
    address: 'Sydney No. 1 Lake Park',
    tags: 'SAN_XUAT',
  },
];

  return (
    <>
    <h2>Danh sách đơn hàng</h2>
    <Table columns={columns} dataSource={data} />
    </>
  )
}
