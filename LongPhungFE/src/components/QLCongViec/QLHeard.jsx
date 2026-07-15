import { Button, Col, Row, Select, Space } from "antd";
import React, { useMemo } from "react";
import { MdOutlineQrCodeScanner } from "react-icons/md";

export default function QLHeard({
  listCongDoan,
  selectedCongDoan,
  setSelectedCongDoan,

  listNhanVien,
  selectedNhanVien,
  setSelectedNhanVien,

  selectedTrangThai,
  setSelectedTrangThai,

  onFilter,
}) {
  const listTrangThai = [
    { value: null, label: "Tất cả trạng thái" },
    {value: 2, label:"Đơn chưa được nhận"},
    {value: 1, label:"Đơn đã được nhận"},
  ]
  const dataCongDoan = useMemo(
    () => [
      { value: null, label: "Tất cả công đoạn" },
      ...listCongDoan.map((item) => ({
        value: item.id,
        label: item.tenCongDoan,
      })),
    ],
    [listCongDoan],
  );

  const dataNhanVien = useMemo(
    () => [
      { value: null, label: "Tất cả nhân viên" },
      ...listNhanVien.map((item) => ({
        value: item.id,
        label: `${item.hoTen}`,
      })),
    ],
    [listNhanVien],
  );



  return (
    <Row gutter={[8, 8]} style={{ marginBottom: 12 }}>
      <Col xs={24} md={8}>
        <Select
          showSearch
          allowClear
          optionFilterProp="label"
          placeholder="Chọn công đoạn"
          options={dataCongDoan}
          value={selectedCongDoan}
          onChange={setSelectedCongDoan}
          style={{ width: "100%" }}
        />
      </Col>

      <Col xs={24} md={8}>
        <Select
          showSearch
          allowClear
          optionFilterProp="label"
          placeholder="Chọn nhân viên"
          options={dataNhanVien}
          value={selectedNhanVien}
          onChange={setSelectedNhanVien}
          style={{ width: "100%" }}
        />
      </Col>

      <Col xs={24} md={6}>
        <Select
          allowClear
          placeholder="Trạng thái"
          options={listTrangThai}
          value={selectedTrangThai}
          onChange={setSelectedTrangThai}
          style={{ width: "100%" }}
        />
      </Col>

      <Col xs={24} md={2}>
        <Button
          type="primary"
          onClick={onFilter}
          style={{ width: "100%" }}
        >
          Lọc
        </Button>
      </Col>
    </Row>
  );
}
