import { Button, Card, List, Typography } from "antd";
import React, { useState } from "react";
import JobCard from "../common/JobCard";
import { API_PHIEU } from "../../services/constans";
import ModalNhanPhieu from "./ModalNhanPhieu";

import StatusTag from "../common/statusUtils";

export default function PhieuCanIn({
  listPhieu,
  handleXacNhan,
  handleNhan,
  bgColor,
  nhan,
}) {
  const [isChecked, setIsChecked] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [donHang, setDonHang] = useState({});
  const { Text } = Typography;

  const showData = (item) => {
    console.log("show data", item);
    dowloadFile(item);
  };

  const dowloadFile = (item) => {
      const link = document.createElement("a");
      link.href = API_PHIEU + "/download/" + item.phieu.tenTep;
      link.setAttribute("download", "file.pdf"); //or any other extension
      document.body.appendChild(link);
      link.click();
    };

  return (
    <>
      <List
        grid={{ gutter: 16, column: 4 }}
        dataSource={listPhieu}
        renderItem={(i) => (
          <List.Item key={i.id}>
            <Card

              
              bodyStyle={{
                padding: "5%",
                backgroundColor: bgColor(i.ngayGui),
              }}
            >
              <Text strong>Mã sản xuất: </Text>
              <Text>{i.maSanXuat}</Text> <br />
              <Text strong>Mã sản phẩm: </Text>
              <Text>{i.sanPham.tenSP}</Text> <br />
              <Text strong>Trạng thái: </Text>
              <StatusTag status={i.trangThai} /> <br />
              {nhan ? (
                <Button
                  block
                  style={{ margin: "1%" }}
                  color="primary"
                  variant="outlined"
                  onClick={() => handleNhan(i)}
                >
                  Nhận phiếu
                </Button>
              ) : (
                <>
                  <Button
                    block
                    style={{ margin: "1%" }}
                    color="primary"
                    variant="outlined"
                    onClick={() => showData(i)}
                  >
                    Tải phiếu
                  </Button>

                  <Button
                    block
                    color="primary"
                    variant="solid"
                    style={{ margin: "1%" }}
                    onClick={() => handleXacNhan(i)}
                  >
                    Đã gửi phiếu
                  </Button>
                </>
              )}
            </Card>
          </List.Item>
        )}
      />
      {/* <ModalNhanPhieu
        openPhieu={isModalOpen}
        setOpenPhieu={setIsModalOpen}
        congViec={donHang}
      /> */}
    </>
  );
}
