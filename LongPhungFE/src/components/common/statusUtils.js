import { IoBriefcaseOutline, IoHourglassOutline } from "react-icons/io5";
import { AiOutlineCheck } from "react-icons/ai";
import { CiClock2, CiInboxIn } from "react-icons/ci";
import { FiCheckCircle } from "react-icons/fi";
import { Tag } from "antd";

export const getStatusColor = (status) => {
  switch (status) {
    case "DANG_SAN_XUAT":
      return "purple";
    case "CHO_TAO_CONG_VIEC":
      return "orange";
    case "CHO_NHAN_DON":
      return "blue";
    case "CHO_VAN_CHUYEN":
      return "green";
    case "CHO_DUYET":
      return "yellow";
    case "HUY":
      return "red";
    default:
      return "default";
  }
};

export const getStatusIcon = (status) => {
  switch (status) {
    case "DANG_SAN_XUAT":
      return <IoBriefcaseOutline size={16} />;
    case "CHO_TAO_CONG_VIEC":
      return <CiClock2 size={16} />;
    case "CHO_NHAN_DON":
      return <CiInboxIn size={16} />;
    case "CHO_VAN_CHUYEN":
      return <AiOutlineCheck size={16} />;
    case "DA_GIAO":
      return <FiCheckCircle size={16} />;
    case "CHO_DUYET":
      return <IoHourglassOutline size={16} />;
    case "HUY":
      return <FiCheckCircle size={16} />;
    default:
      return null;
  }
};

export const getStatusText = (status) => {
  switch (status) {
    case "DANG_SAN_XUAT":
      return "Đang sản xuất";
    case "CHO_TAO_CONG_VIEC":
      return "Chờ tạo công việc";
    case "CHO_NHAN_DON":
      return "Chờ nhận đơn";
    case "CHO_VAN_CHUYEN":
      return "Đã sản xuất xong";
    case "DA_GIAO":
      return "Đã giao";
    case "CHO_DUYET":
      return "Chờ duyệt";
    case "HUY":
      return "Đơn hủy";
    default:
      return null;
  }
};

export default function StatusTag({ status }) {
  return (
    <Tag
      color={getStatusColor(status)}
      style={{
        display: "inline-flex",
        alignItems: "center",
        gap: 6,
      }}
    >
      {getStatusIcon(status)}
      {getStatusText(status)}
    </Tag>
  );
}
