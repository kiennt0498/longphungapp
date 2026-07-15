import { Button, Card, Col, List, Row, Tag, Typography } from "antd";
import { IoBriefcaseOutline } from "react-icons/io5";
import { CiClock2, CiInboxIn } from "react-icons/ci";
import { FiCheckCircle } from "react-icons/fi";
import React, { use, useState } from "react";
import axios from "axios";
import { API_FILE } from "../../services/constans";
import { toast } from "react-toastify";
import { formatCurrency, formatDate } from "../../helpers/formatData";
import ModalDonCT from "../donHang/ModalDonCT";

const DonHangTabsDN = ({
  listDN,
  handleHoanDon,
  handleLamLai,
  handleopenModal,
}) => {
  const { Text } = Typography;
  const khu = localStorage.getItem("khu");
  const showNhanBtn = !!(khu && khu !== "null" && khu !== "undefined");
  const [bill, setBill] = useState({});
  const [isModalOpen, setIsModalOpen] = useState(false);

  const showModal = (data) => {
    setBill(data);
    setIsModalOpen(true);
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  return (
    <>
      <List
        grid={{ gutter: 16, column: 4 }}
        dataSource={listDN}
        renderItem={(i) => (
          <List.Item key={i.id}>
            <Card
              title={
                <div style={{ textAlign: "center", width: "100%" }}>
                  {i.maDonHang}
                </div>
              }
            >
              <div>
                <Text>Tình Trạng đơn: {!i.capToc ? "Thường" : "Cấp tốc"}</Text>
                <Row justify="space-between">
                  <Col>Hạn: {formatDate(i.ngayGiao)}</Col>
                </Row>
              </div>
              <Row>
                {!showNhanBtn && (
                  <Button
                    onClick={() => handleopenModal(i.maDonHang)}
                    type="primary"
                    style={{ width: "100%", marginTop: "3%" }}
                  >
                    Phân phối đơn hàng
                  </Button>
                )}
              </Row>
              <Row>
                <Button
                  variant="outlined"
                  color="red"
                  style={{ width: "100%", marginTop: "3%" }}
                  onClick={() => handleHoanDon(i)}
                >
                  Hoàn đơn
                </Button>
              </Row>
            </Card>
          </List.Item>
        )}
      />
      <ModalDonCT
        isModalOpen={isModalOpen}
        handleCancel={handleCancel}
        data={bill}
      />
    </>
  );
};

export default DonHangTabsDN;
