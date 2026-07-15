import {
  Button,
  Card,
  Col,
  Divider,
  Popconfirm,
  Row,
  Tooltip,
  Typography,
} from "antd";
import { formatCurrency, formatDate } from "../../helpers/formatData";
import { useState } from "react";
import { FaArrowCircleLeft } from "react-icons/fa";
import { RollbackOutlined } from "@ant-design/icons";
import "../common/JobCardStyles.scss";
import Title from "antd/es/typography/Title";
const { Text } = Typography;

const DHCTCard = ({
  item,
  showButton,
  onButtonClick,
  onButtonClick2,
  onButtonClick3,
  textButton,
  textButton2,
  textButton3,
  extra,
  showButton2,
  showButton3,
  bgColor,
  showTime,
}) => {
  const getWaitingTime = (hours) => {
    const days = Math.floor(hours / 24);
    const remainHours = hours % 24;

    if (days > 0) {
      return `${days} ngày ${remainHours} giờ`;
    }

    return `${hours} giờ`;
  };
  const confirm = () => {
    onButtonClick3(item);
  };
  const cancel = () => {
    // Không làm gì khi hủy
  };

  return (
    <>
      <Card
        className="job-card"
        style={{ backgroundColor: bgColor }}
        extra={extra}
      >
        <div className="job-card__header">
          <span className="order-code">
            <strong>{item.congViec || "N/A"}</strong>
          </span>
          <br />
          <span className="order-code">
            {item.nhanVien || "Chưa được nhận"}
          </span>
          <br />
          <span className="order-code">
            {item.soGio !== undefined && item.soGio !== null
              ? getWaitingTime(item.soGio)
              : null}
            <br />
          </span>
        </div>

        <Divider />

        <div className="job-card__content">
          <div className="job-meta">
            <strong>Mã đơn hàng:</strong> {item.maDonHang}
          </div>
          <div className="job-meta">
            <strong>Tên sản phẩm:</strong> {item.tenSanPham}
          </div>

          <div className="job-meta">
            <strong>Nhân viên theo đơn:</strong> {item.nhanVienTD || "N/A"}
          </div>

          <div className="job-meta">
            <strong>Số lượng: </strong> {item?.soLuong}
          </div>
          <div className="meta-row">
            <span>
              <strong>Ngày lên đơn: </strong>
              {formatDate(item.ngayTao)}
            </span>
          </div>
        </div>

        <div className="job-card__buttons">
          <Button color="green" variant="outlined" onClick={onButtonClick}>
            {textButton}
          </Button>
        </div>
      </Card>
    </>
  );
};

export default DHCTCard;
