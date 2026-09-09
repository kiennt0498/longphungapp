import React, { useEffect, useMemo, useState } from "react";
import {
  Button,
  Card,
  Space,
  Table,
  Modal,
  Tooltip,
  Form,
  Input,
  Col,
  Row,
} from "antd";
import { EditOutlined } from "@ant-design/icons";
import { toast } from "react-toastify";
import { FaCartPlus } from "react-icons/fa6";
import { useDispatch, useSelector } from "react-redux";
import {
  deleteQT,
  setList,
  updateQT,
} from "../../redux/slide/QuyTrinhSlice";
import QuyTrinhService from "../../services/QuyTrinhService";
import NhanVienService from "../../services/NhanVienService";
import QTChiTiet from "./QTChiTiet";
import { useFilters } from "../../contexts/FilterContext";
import { filterData } from "../../contexts/filterUtils";
import CongDoanService from "../../services/CongDoanService";
import { setListCD } from "../../redux/slide/CongDoanSlice";
import { formatDate } from "../../helpers/formatData";
import { FaSearch } from "react-icons/fa";

const QuyTrinhList = () => {
  const service = new QuyTrinhService();
  const congDoanService = new CongDoanService;



  const quyTrinhs = useSelector((state) => state.QuyTrinh.quyTrinhs);
  const dispatch = useDispatch();

  const [isModalVisible, setIsModalVisible] = useState(false);
  const [listSearch, setListSearch] = useState([]);
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 5,
    total: 0,
  });
  const [form] = Form.useForm();

  const [quyTrinhEdit, setQuyTrinhEdit] = useState([]);
  const [quyTrinh, setQuyTrinh] = useState({})

  const fieldMapping = {
    search: "tenQuyTrinh"
  }

  const {filters} = useFilters()
  const filtersData = useMemo(() => {
  return filterData(quyTrinhs, filters, fieldMapping, []);
}, [quyTrinhs, filters]);


  const processColumns = [
    {
      title: "Tên quy trình",
      dataIndex: "tenQuyTrinh",
      key: "tenQuyTrinh",
    },
    {
      title: "Số công đoạn",
      dataIndex: "quyTrinhCongDoans",
      key: "quyTrinhCongDoans",
      render: (quyTrinhCongDoans) => `${quyTrinhCongDoans?.length || 0} công đoạn`,
    },

    {
      title: "Ngày tạo",
      dataIndex: "ngayTao",
      key: "ngayTao",
      render: (ngayTao) => ngayTao ? formatDate(ngayTao) : "N/A",
    },
    {
      title: "Ngày cập nhật",
      dataIndex: "ngayUpdate",
      key: "ngayUpdate",
      render: (ngayUpdate) => ngayUpdate ? formatDate(ngayUpdate) : "N/A",
    },

    {
      title: "Hành động",
      key: "actions",
      align: "center",

      render: (_, record) => (
        <Space>
          <Tooltip title="Cập nhật" color="blue">
            <Button
              color="blue"
              variant="outlined"
              icon={<EditOutlined />}
              onClick={() => editProcess(record)}
            />
          </Tooltip>
        </Space>
      ),
    },
  ];

  // Edit process
  const editProcess = (data) => {
 
    setIsModalVisible(true);
    setQuyTrinh(data)
   
  };

  const handleDelete = async (id) => {
    try {
      const res = await service.deleteQT(id);
      if (res.status === 200) {
        dispatch(deleteQT(id));
        toast.success("Xóa thành công", {
          position: "top-center",
        });
      }
    } catch (error) {
      toast.error("Xóa thất bại", {
        position: "top-center",
      });
      console.log(error);
    }
  };


  const onSubmit = () => {

    

    
   
  };

  const getDataList = async () => {
    try {
      const res = await service.getListQT();
      const resCD = await congDoanService.getListCD();

      if (resCD.status === 200) {
        dispatch(setListCD(resCD.data));
      }
      

      if (res.status === 200) {
        dispatch(setList(res.data));
      }
     
    } catch (error) {
      console.log(error);
    }
  };


  useEffect(() => {
    getDataList();
  }, []);

  const onSearch = async (value) => {
    const data = value.trim().toUpperCase();
    const findData = filtersData.filter((item) => item.tenQuyTrinh.includes(data));
    setListSearch(findData);
  };

  return (
    <div >
<Row justify="end" style={{ marginBottom: 16 }}>
  <Col xs={24} sm={12} md={8} lg={6}>
    <Input.Search
      placeholder="Nhập tên quy trình..."
      enterButton={<FaSearch />}
      onSearch={onSearch}
      allowClear
    />
  </Col>
</Row>

      <Card
      title="Danh sách quy trình"
      extra={<Button type="primary" icon={<FaCartPlus />} onClick={() => setIsModalVisible(true)}>Thêm quy trình</Button>}
    >
      <Space direction="vertical" style={{ width: "100%", marginTop: 10 }}>
        <Table
          dataSource={listSearch.length > 0 ? listSearch : filtersData}
          columns={processColumns}
          rowKey="id"
          pagination={{
    ...pagination,
    showSizeChanger: true,
    pageSizeOptions: ["5", "10", "20", "50", "100"],
  }}
  onChange={(pager) => {
    setPagination(pager);
  }}
        />
      </Space>
      <QTChiTiet
        visible={isModalVisible}
        onClose={() => setIsModalVisible(false)}
        data={quyTrinh}
       />
    </Card>
    </div>
  );
};

export default QuyTrinhList;
