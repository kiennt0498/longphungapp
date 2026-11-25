import React, { useEffect, useMemo, useState } from "react";
import AccService from "../../services/AccService";
import {
  Button,
  Card,
  Col,
  ConfigProvider,
  Divider,
  Form,
  Row,
  Statistic,
  Table,
  DatePicker,
  Grid,
  Tag,
  Spin,
  Pagination,
  Empty,
} from "antd";
import viVN from "antd/es/locale/vi_VN";
import dayjs from "dayjs";
import { toast } from "react-toastify";
import { formatCurrency, formatDate } from "../../helpers/formatData";

const { useBreakpoint } = Grid;

function LichSuLamViec() {
  const screens = useBreakpoint();
  const isMobile = !screens.md;

  const [data, setData] = useState([]);
  const [kpitt, setKpiTT] = useState(null);
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 10;
  const [form] = Form.useForm();

  const service = new AccService();
  const maNV = localStorage.getItem("maNV");

  // ================= FETCH =================
  const fetchData = async (start, end) => {
    setLoading(true);

    try {
      const month = start.month() + 1;
      const year = start.year();

      const [res, resKpiTT] = await Promise.all([
        service.getListCV({ maNV, start, end }),
        service.getKpiTT({ maNV, start: month, end: year }),
      ]);

      setData(res.data || []);
      setCurrentPage(1);
      setKpiTT(resKpiTT.data?.kpiTT || null);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const today = dayjs();
    fetchData(today.startOf("month"), today);
  }, []);

  // ================= FILTER =================
  const handleFilter = () => {
    const { startDate, endDate } = form.getFieldsValue();

    if (!startDate || !endDate) {
      return toast.warning("Chọn khoảng thời gian");
    }

    if (endDate.isBefore(startDate)) {
      return toast.warning("Ngày không hợp lệ");
    }

    fetchData(startDate, endDate);
  };

  // ================= KPI =================
  const stats = useMemo(() => {
    const daNhan = data.length;
    const hoanThanh = data.filter((i) => i.trangThai === "DA_GIAO");
    const biHuy = data.filter((i) => i.trangThai === "HUY").length;

    const kpi = hoanThanh.reduce((s, i) => s + (i.kpi || 0), 0);

    return {
      daNhan,
      hoanThanh: hoanThanh.length,
      biHuy,
      tongKPI: kpi,
    };
  }, [data]);

  // ================= STATUS =================
  const renderStatus = (status) => {
    const map = {
      DA_GIAO: { text: "Đã giao", color: "green" },
      DANG_SAN_XUAT: { text: "Đang làm", color: "orange" },
      HUY: { text: "Hủy", color: "red" },
    };
    const s = map[status] || { text: status, color: "default" };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  // ================= TABLE =================
  const columns = [
    {
      title: "STT",
      width: 60,
      render: (_, __, index) => index + 1,
    },
    {
      title: "Công việc",
      render: (_, r) => {
        const cv = r.congViecCT;
        return `${cv?.congDoan?.tenCongDoan || ""} - ${cv?.donHangCT?.donHang?.maDonHang || ""}`;
      },
    },
    {
      title: "Ngày",
      responsive: ["md"],
      render: (_, r) => formatDate(r.ngayHoanThanh),
    },
    {
      title: "Trạng thái",
      render: (_, r) => renderStatus(r.trangThai),
    },
    {
      title: "KPI",
      render: (_, r) => `${r.kpi} kpi`,
    },
  ];

  // ================= MOBILE CARD =================
  const MobileItem = ({ item, index }) => {
    const cv = item.congViecCT;
    return (
      <Card size="small" style={{ marginBottom: 12 }}>
        <div>
          <b>
            {index + 1}. {cv?.congDoan?.tenCongDoan}
          </b>
        </div>
        <div>Đơn: {cv?.donHangCT?.donHang?.maDonHang}</div>
        <div>Ngày: {formatDate(item.ngayHoanThanh)}</div>
        <div>{renderStatus(item.trangThai)}</div>
        <div>KPI: {formatCurrency(item.kpi)}</div>
      </Card>
    );
  };

  return (
    <ConfigProvider locale={viVN}>
      {/* FILTER */}
      <Form form={form} layout="vertical">
        <Row gutter={[12, 12]}>
          <Col xs={24} sm={12}>
            <Form.Item label="Từ" name="startDate">
              <DatePicker style={{ width: "100%" }} format="DD-MM-YYYY" />
            </Form.Item>
          </Col>

          <Col xs={24} sm={12}>
            <Form.Item label="Đến" name="endDate">
              <DatePicker style={{ width: "100%" }} format="DD-MM-YYYY" />
            </Form.Item>
          </Col>

          <Col xs={24} sm={24}>
            <Button block type="primary" onClick={handleFilter}>
              Lọc
            </Button>
          </Col>
        </Row>
      </Form>

      {/* KPI */}
      <Row gutter={[12, 12]} style={{ marginTop: 16 }}>
        <Col xs={24} sm={12} md={6}>
          <Card style={{ textAlign: "center" }}>
            <Statistic title="Đã nhận" value={stats.daNhan} />
          </Card>
        </Col>

        <Col xs={24} sm={12} md={6}>
          <Card style={{ textAlign: "center" }}>
            <Statistic
              title="Hoàn thành"
              value={stats.hoanThanh}
              valueStyle={{ color: "green" }}
            />
          </Card>
        </Col>

        <Col xs={24} sm={12} md={6}>
          <Card style={{ textAlign: "center" }}>
            <Statistic
              title="Tổng KPI"
              value={stats.tongKPI}
              formatter={(v) => formatCurrency(v)}
            />
          </Card>
        </Col>

        <Col xs={24} sm={12} md={6}>
          <Card style={{ textAlign: "center" }}>
            <Statistic
              title="KPI thực tế"
              value={kpitt}
              formatter={(v) => formatCurrency(v)}
              valueStyle={{ color: "red" }}
            />
          </Card>
        </Col>
      </Row>

      <Divider />

      {/* DATA */}
      {isMobile ? (
        <Spin spinning={loading}>
          {data.length > 0 ? (
            <>
              {data
                .slice((currentPage - 1) * pageSize, currentPage * pageSize)
                .map((item, i) => (
                  <MobileItem
                    key={item.id}
                    item={item}
                    index={(currentPage - 1) * pageSize + i}
                  />
                ))}

              <Pagination
                current={currentPage}
                pageSize={pageSize}
                total={data.length}
                onChange={(page) => setCurrentPage(page)}
                size="small"
                showSizeChanger={false}
                showTotal={(total) => `Tổng ${total} công việc`}
                style={{
                  marginTop: 16,
                  marginBottom: 20,
                  textAlign: "center",
                }}
              />
            </>
          ) : (
            <Empty description="Chưa có lịch sử công việc" />
          )}
        </Spin>
      ) : (
        <Table
          loading={loading}
          columns={columns}
          dataSource={data}
          rowKey="id"
          pagination={{ pageSize: 10 }}
        />
      )}
    </ConfigProvider>
  );
}

export default LichSuLamViec;
