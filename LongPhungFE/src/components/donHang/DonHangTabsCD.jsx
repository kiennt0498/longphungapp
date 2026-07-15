import { Button, Card, Col, List, Row, Space, Table, Tag, Typography } from "antd";
import { IoBriefcaseOutline } from "react-icons/io5";
import { CiClock2, CiInboxIn } from "react-icons/ci";
import { FiCheckCircle } from "react-icons/fi";
import React, { use, useEffect, useState } from "react";
import axios from "axios";
import { API_FILE } from "../../services/constans";
import { toast } from "react-toastify";
import { formatCurrency, formatDate } from "../../helpers/formatData";
import StatusTag from "../common/statusUtils";

const DonHangTabsCD = ({ listCD, handleDuyetSP, handleLamLai, handleTraCuu, showModalHuy }) => {
  const [data, setData] = useState([]);
  const { Text } = Typography;

  console.log("list CD: ", listCD);
  

   useEffect(() => {
    const formattedData = listCD.map((item, index) => ({
      key: index,
      iddh: item.donHang?.id,
      maDonHang: item.donHang?.maDonHang,
      ngayChotDon: formatDate(item.donHang?.ngayChotDon),
      trangThai: item.donHang?.trangThai,
      nhanVien: item.donHang?.nhanVien || 'N/A',
    }));
    setData(formattedData);
  }, [listCD]);


    const columns = [
  {
    title: 'STT',
    dataIndex: 'key',
    width: '10%',
    key: 'key',
  },
  {
    title: 'Mã đơn hàng',
    dataIndex: 'maDonHang',
    width: '30%',
    key: 'maDonHang',
  },

    {
    title: 'Ngày chốt đơn',
    dataIndex: 'ngayChotDon',
    width: '20%',
    key: 'ngayChotDon',
  },

  

  {
  title: 'Tình trạng',
  key: 'trangThai',
  dataIndex: 'trangThai',
  width: '20%',
  render: (_, { trangThai }) => (
    <StatusTag status={trangThai} />
  ),
},
  {
    title: 'Nhân viên',
    dataIndex: 'nhanVien',
    width: '20%',
    key: 'nhanVien',
    render: (_, { nhanVien }) => (
      <span>
        {nhanVien ? nhanVien.hoTen : "N/A"}
      </span>
    ),
  },
  {
    title: 'Hàng động',
    key: 'action',
    width: '20%',
    render: (_, record) => (
      <Space size="medium">
        <Button  color="green" variant="outlined" style={{ marginLeft: "5%" }} onClick={() => handleDuyetSP(record.iddh)}>      
          Duyệt đơn
        </Button>
      </Space>
    ),
  },
];

  return (
    <>
      <h2>Danh sách đơn hàng</h2>
    <Table columns={columns} dataSource={data} />
    </>
  );
};

export default DonHangTabsCD;
