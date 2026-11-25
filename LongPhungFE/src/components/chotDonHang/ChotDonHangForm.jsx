import {
  Button,
  Card,
  Col,
  Form,
  Input,
  InputNumber,
  Row,
  Select,
  Switch,
} from "antd";
import React, { useEffect, useMemo, useState } from "react";
import { QuyTrinhEditor } from "../quyTrinh/quyTrinhSX/QuyTrinhEditor";
import { useSelector } from "react-redux";

export default function ChotDonHangForm() {
  const [hideFill, setHideFill] = useState(false);
  const [capToc, setCapToc] = useState(false);
  const [listSPs, setListSPs] = useState([]);
  const [openSkip, setOpenSkip] = useState(false);
  const [congDoanSelected, setCongDoanSelected] = useState([]);
  const [don0Dong, setDon0Dong] = useState(false);
  const congDoansRedux = useSelector((state) => state.CongDoan.congDoans);
  const [form] = Form.useForm();

  const onChangeSkip = () => {
    setOpenSkip(!openSkip);
  };

  const onChangeSP = () => {
    return null;
  };

  const handleChangeCDSkip = () => {};
  const handleSubmit = () => {};

  return (
    <Card
      title={
        <div style={{ textAlign: "center", width: "100%" }}>
          {hideFill ? "Sửa đơn hàng" : "Chốt đơn hàng"}
        </div>
      }
      style={{
        maxWidth: 900,
        width: "100%",
        margin: "20px auto",
        padding: "16px",
      }}
    >
      <Form form={form} layout="vertical">
        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} md={12}>
            <Form.Item label="Đơn gấp">
              <Switch
                checkedChildren="Gấp"
                unCheckedChildren="Thường"
                onChange={(checked) => setCapToc(checked)}
                checked={capToc}
              />
            </Form.Item>
          </Col>

          <Col xs={24} sm={12} md={12}>
            <Form.Item label="Đơn 0 đồng">
              <Switch
                checkedChildren="Đơn 0 đồng"
                unCheckedChildren="Thường"
                onChange={(checked) => setDon0Dong(checked)}
                checked={don0Dong}
              />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item
          name="maSanXuat"
          label="Mã sản xuất"
          rules={[{ required: true }]}
        >
          <Input />
        </Form.Item>

        <Form.Item name="sanPham" label="Sản phẩm" rules={[{ required: true }]}>
          <Select
            options={listSPs}
            onChange={onChangeSP}
            showSearch
            filterOption={(input, option) =>
              option?.label?.toLowerCase().includes(input.toLowerCase())
            }
          />
        </Form.Item>

        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} md={12}>
            <Form.Item name="chieuDai" label="Dài" rules={[{ required: true }]}>
              <InputNumber style={{ width: "100%" }} controls={false} />
            </Form.Item>
          </Col>

          <Col xs={24} sm={12} md={12}>
            <Form.Item
              name="chieuRong"
              label="Rộng"
              rules={[{ required: true }]}
            >
              <InputNumber style={{ width: "100%" }} controls={false} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} md={12}>
            <Form.Item
              name="soLuong"
              label="Số lượng"
              rules={[{ required: true }]}
            >
              <InputNumber style={{ width: "100%" }} controls={false} />
            </Form.Item>
          </Col>

          <Col xs={24} sm={12} md={12}>
            <Form.Item
              name="donGia"
              label="Đơn giá"
              rules={[{ required: true }]}
            >
              <InputNumber style={{ width: "100%" }} controls={false} />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item label="Thêm công đoạn bỏ qua" hidden={hideFill}>
          <Switch onChange={onChangeSkip} value={openSkip} />
        </Form.Item>

        <Form.Item
          hidden={!openSkip}
          name="congDoanSkip"
          label="Thêm công đoạn bỏ qua"
        >
          <Select
            mode="multiple"
            allowClear
            style={{ width: "100%" }}
            placeholder="Vui lòng chọn công đoạn bỏ qua"
            onChange={handleChangeCDSkip}
            options={congDoanSelected}
          />
        </Form.Item>

        <Form.Item
          name="congDoan"
          label="Công đoạn"
          hidden={hideFill}
          rules={[
            {
              validator: (_, value) =>
                value && value.length > 0
                  ? Promise.resolve()
                  : Promise.reject(new Error("Vui lòng chọn công đoạn")),
            },
          ]}
        >
          <QuyTrinhEditor options={congDoansRedux} />
        </Form.Item>

        <Button type="primary" block size="large" onClick={handleSubmit}>
          Lưu đơn hàng
        </Button>
      </Form>
    </Card>
  );
}
