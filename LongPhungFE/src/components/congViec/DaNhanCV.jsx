import React, { useEffect, useMemo, useState } from "react";
import {
  Button,
  Col,
  Divider,
  Form,
  List,
  Modal,
  Row,
  Select,
  Space,
  InputNumber,
} from "antd";
import JobCard from "../common/JobCard";
import ModalExcel from "../common/ModalExcel";
import { API_FILE } from "../../services/constans";
import DynamicForm from "../common/DynamicForm";
import { toast } from "react-toastify";

const DaNhanCV = ({
  listDaNhan,
  handleNopViec,
  handleCancel,
  isModalOpen,
  setIsUpload,
  setFileUp,
  handHoanDon,
  loadingNopId,
}) => {
  const [isOpen, setIsOpen] = useState(false);
  const [congViec, setCongViec] = useState({});
  const [isChecked, setIsChecked] = useState(true);

  const showModal = (data) => {
    setIsOpen(true);
    setCongViec(data);
  };

  useEffect(() => {
    const tacVu = localStorage.getItem("tacVu");
    if (tacVu === "THIET_KE") {
      setIsChecked(false);
    }
  }, []);

  const cancel = () => {
    setIsOpen(false);
  };

  // Tính màu dựa trên thời gian còn lại
  const getBackgroundColor = (createdAt, capToc) => {
    if (capToc) return "#ffb4b4"; // 🔴 đỏ rõ (antd red)

    const totalMs = 24 * 60 * 60 * 1000;
    const elapsed = Date.now() - new Date(createdAt).getTime();
    const ratio = Math.min(elapsed / totalMs, 1);

    if (ratio < 0.5) return "#ffffff";
    if (ratio < 0.8) return "#ffe5b4";
    return "#ffb4b4";
  };

  // Tính giờ còn lại
  const getRemainingHours = (createdAt) => {
    const deadline = new Date(createdAt).getTime() + 24 * 60 * 60 * 1000;
    return (deadline - Date.now()) / (1000 * 60 * 60);
  };

  // Sort theo thời gian còn lại
  const sortedList = useMemo(() => {
    return [...listDaNhan].sort((a, b) => {
      // ✅ Ưu tiên capToc trước
      if (a.capToc !== b.capToc) {
        return b.capToc - a.capToc; // true lên trước
      }

      // ✅ Nếu cùng capToc → sort theo thời gian
      return getRemainingHours(a.ngayTao) - getRemainingHours(b.ngayTao);
    });
  }, [listDaNhan]);

  return (
    <>
      <List
        className="CongViec"
        grid={{
          gutter: 16,
          xs: 1, // mobile: 1 cột
          sm: 2, // tablet nhỏ: 2 cột
          md: 2, // tablet lớn: 2 cột
          lg: 3, // desktop: 3 cột
          xl: 3,
          xxl: 4,
        }}
        dataSource={sortedList}
        renderItem={(i) => (
          <List.Item key={i.id}>
            <JobCard
              showTime={false}
              bgColor={getBackgroundColor(i.ngayTao, i.capToc)}
              item={i}
              showButton={true}
              loadingBtn1={Number(loadingNopId) === Number(i.id)}
              onButtonClick={handleNopViec}
              textButton="Đã làm xong"
              showButton2={false}
              showButton3={true}
              onButtonClick3={handHoanDon}
              extra={
                i.donHangCT?.images && (
                  <a
                    href={`${API_FILE}/image/${i.donHangCT.images.tenTep}?download=true`}
                    download={i.donHangCT.images.tenTep}
                    style={{ textDecoration: "none", color: "blue" }}
                  >
                    Tải mẫu
                  </a>
                )
              }
            />
          </List.Item>
        )}
      />
      <ModalExcel
        open={isModalOpen}
        onCloseM={handleCancel}
        API={API_FILE + "/upload/image"}
        isUpload={() => setIsUpload(true)}
        setFileUp={setFileUp}
      />
      {/* <Modal open={isOpen} title="Hoàn đơn" onCancel={cancel} footer={null}>
        <InputNumber
          style={{ width: "100%", marginBottom: "16px" }}
          placeholder="Số lượng hoàn"
          min={0}
          max={congViec.soLuong}
          value={congViec.soLuongHoan}
          onChange={(value) => setCongViec({ ...congViec, soLuongHoan: value })}
        />
        <Button
          type="primary"
          block
          onClick={() => {
            const soLuong = congViec.soLuongHoan;

            if (!soLuong || soLuong <= 0) {
              toast.error("Số lượng không hợp lệ");
              return;
            }

            if (soLuong > congViec.soLuong) {
              toast.error("Vượt quá số lượng cho phép");
              return;
            }

            handHoanDon(congViec);
            setIsOpen(false);
          }}
        >
          Xác nhận
        </Button>
      </Modal> */}
    </>
  );
};

export default DaNhanCV;
