import {
  Button,
  Card,
  Col,
  Drawer,
  Input,
  List,
  Modal,
  Pagination,
  Row,
  Space,
  Table,
  Typography,
} from "antd";
import React, { useEffect, useState } from "react";
import JobCard from "../common/JobCard";
import { API_FILE } from "../../services/constans";
import ModalExcel from "../common/ModalExcel";
import ModalGuiPhieu from "./ModalGuiPhieu";
import DonHangService from "../../services/DonHangService";
import NhanVienSerivce from "../../services/NhanVienService";
import StatusTag from "../common/statusUtils";
import { formatDate } from "../../helpers/formatData";
import ChotDonForm from "./ChotDonForm";
import { FaSearch } from "react-icons/fa";

function DonGuiPhieu({
  listGuiPhieu,
  handleGuiPhieu,
  handleCancel,
  isModalOpen,
  setIsUpload,
  setFileUp,
  handleXacNhan,
  openHuy,
  setOpenHuy,
  handleTraCuu,
  handlePageChange,
  total,
  page,
}) {
  const [data, setData] = useState([]);
  const [open, setOpen] = useState(false);
  const [item, setItem] = useState({});
  const [listSearch, setListSearch] = useState([]);
  const [isSearching, setIsSearching] = useState(false);
  const chucVu = localStorage.getItem("chucVu");
  const service = new DonHangService();

  const onClose = () => {
    setOpen(false);
    setItem({});
  };

  const sourceData = isSearching ? listSearch : listGuiPhieu;

  console.log("chuc vu: ", chucVu);
  console.log(typeof chucVu);
  
  const showModal = (data,phuongThuc) => {
    const found = findDataItem(data);

    console.log("found",found);
    console.log("data ",data);

    const item = {
      id: found.id,
      maSanXuat: found ? found.donHang?.maDonHang : null,
      chieuDai: found.chieuDai,
      chieuRong: found.chieuRong,
      soLuong: found.soLuong,
      sanPham: found.sanPham?.id,
      phuongThuc: phuongThuc,
    };

    setItem(item);
    setOpen(true);
  };

  console.log("sourceData: ", sourceData);
  

  const findDataItem = (id) => {
    return sourceData.find((item) => item.donHang?.id === id);
  };

  const { Text } = Typography;

  useEffect(() => {
    console.log("sourceData changed", sourceData);

    const listData = sourceData.map((item) => item.donHang);

    const formattedData = listData.map((item, index) => ({
      key: index + 1,
      id: item.id,
      maDonHang: item.maDonHang,
      ngayChotDon: formatDate(item.ngayChotDon),
      trangThai: item.trangThai,
      nhanVien: item.nhanVien,
    }));

    console.log("formattedData", formattedData);

    setData(formattedData);
  }, [sourceData]);

  const columns = [
    {
      title: "STT",
      dataIndex: "key",
      width: "10%",
      key: "key",
    },
    {
      title: "Mã đơn hàng",
      dataIndex: "maDonHang",
      width: "30%",
      key: "maDonHang",
    },

    {
      title: "Ngày chốt đơn",
      dataIndex: "ngayChotDon",
      width: "20%",
      key: "ngayChotDon",
    },

    {
      title: "Tình trạng",
      key: "trangThai",
      dataIndex: "trangThai",
      width: "20%",
      render: (_, { trangThai }) => <StatusTag status={trangThai} />,
    },
    {
      title: "Nhân viên",
      dataIndex: "nhanVien",
      width: "20%",
      key: "nhanVien",
      render: (_, { nhanVien }) => (
        <span>{nhanVien ? nhanVien.hoTen : "N/A"}</span>
      ),
    },
    {
      title: "Hàng động",
      key: "action",
      width: "20%",
      render: (_, record) => (
        <Space size="medium">
          {chucVu !== "5" && record.trangThai === "CHO_TAO_CONG_VIEC" && (
            <Button type="primary" onClick={() => showModal(record.id,"createJob")}>
              Tạo công việc
            </Button>
          )}

          {chucVu !== "5" && (
            <Button type="default" onClick={() => showModal(record.id,"editDon")}>
              Sửa đơn hàng
            </Button>
          )}
        </Space>
      ),
    },
  ];

  const onSearch = async (value) => {
    if (!value.trim()) {
      setIsSearching(false);
      setListSearch([]);
      return;
    }

    const res = await service.searchDonHangCT(value);
    console.log("Search results:", res.data);
    setListSearch(res.data);
    setIsSearching(true);
  };

  return (
    <>
      <Row gutter={[8, 8]} align="middle" style={{ marginBottom: 12 }}>
        <Col xs={24} sm={12}>
          <h2 style={{ margin: 0 }}>Danh sách đơn hàng</h2>
        </Col>

        <Col xs={24} sm={12}>
          <Input.Search
            placeholder="Nhập mã đơn hàng..."
            enterButton={<FaSearch />}
            onSearch={onSearch}
            allowClear
          />
        </Col>
      </Row>
      <Table columns={columns} dataSource={data} pagination={false} />
      <Pagination
        align="center"
        defaultCurrent={page}
        pageSize={50}
        total={total}
        onChange={(page) => handlePageChange(page)}
        showSizeChanger={false}
      />

      <Drawer
        closable={{ "aria-label": "Close Button" }}
        size="large"
        onClose={onClose}
        open={open}
      >
        <ChotDonForm item={item} />
      </Drawer>
    </>
  );
}

export default DonGuiPhieu;
