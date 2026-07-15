import { Button, Card, Col, Modal, Row, Select, Typography } from "antd";

import React, { use, useEffect, useState } from "react";
import ModalExcel from "../common/ModalExcel";
import { formatCurrency } from "../../helpers/formatData";
import { API_FILE, API_PHIEU } from "../../services/constans";
import PhieuInService from "../../services/PhieuInService";


function ModalNhanPhieu({
  openPhieu,
  setOpenPhieu,
  handleGuiPhieu,
  congViec,
 
}) {
  const { Text, Title } = Typography;
  const service = new PhieuInService();
  const maNV = localStorage.getItem("maNV");
  const [listPhieu, setListPhieu] = useState([]);

  console.log(congViec);

  const dowloadFile = (item) => {
    const link = document.createElement("a");
    link.href = API_PHIEU + "/download/" + item.phieu.tenTep;
    link.setAttribute("download", "file.pdf"); //or any other extension
    document.body.appendChild(link);
    link.click();
  };

  return (
    <>
      <Modal
        title="Nhận phiếu"
        footer={false}
        open={openPhieu}
        onCancel={() => setOpenPhieu(false)}
      >
        <Card title="Thông tin đơn hàng">
          <Text strong>Mã Đơn hàng: </Text>
          <Text>{congViec?.maDonHang || "Không xác định"}</Text> <br />
          <Text strong>Tổng giá tiền: </Text>
          <Text>{formatCurrency(congViec?.gia) || "Không xác định"}</Text>
        </Card>

        {listPhieu?.map((i) => {
          return (
            <Card key={i.id} style={{ marginTop: 10 }}>
              <Row gutter={24}>
                <Col>
                  <Text strong>Tên sản phẩm: </Text>
                  <Text>{i.donHangCT?.sanPham.tenSP}</Text>
                </Col>
                <Col>
                  <Text strong>Số lượng: </Text>
                  <Text>{i.donHangCT?.soLuong}</Text>
                </Col>
                <Col>
                  <Text strong>Chiều dài: </Text>
                  <Text>{i.donHangCT?.chieuDai}</Text>
                </Col>
                <Col>
                  <Text strong>Chiều rộng: </Text>
                  <Text>{i.donHangCT?.chieuRong}</Text>
                </Col>
              </Row>

              <Button
                style={{ marginTop: 10 }}
                onClick={() => dowloadFile(i)}
              >
                 Tải phiếu
              </Button>
            </Card>
          );
        })}
      </Modal>
    </>
  );
}

export default ModalNhanPhieu;
