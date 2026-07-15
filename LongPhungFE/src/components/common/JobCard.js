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
import "./JobCardStyles.scss";
import Title from "antd/es/typography/Title";
const { Text } = Typography;

const JobCard = ({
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
          {item.congDoan ? (
            <>
              {showButton3 && (
                <Popconfirm
                  title="Xác nhận hoàn đơn"
                  description="Bạn có chắc chắn muốn hoàn đơn này?"
                  onConfirm={confirm}
                  onCancel={cancel}
                  okText="Đồng ý"
                  cancelText="Hủy"
                >
                  <FaArrowCircleLeft
                    className="btn-hoan-don"
                    style={{
                      color: "red",
                      fontSize: 18,
                      cursor: "pointer",
                    }}
                  />
                </Popconfirm>
              )}
              <span className="order-code">
                <strong>{item.congDoan?.tenCongDoan || "N/A"}</strong>
              </span>
              <br />
              <span className="order-code">
                {item.nhanVien?.hoTen || "Chưa được nhận"}
              </span>
              <br />
              <span className="order-code">
                {item.soGio ? getWaitingTime(item.soGio) : null}
                <br />
              </span>
            </>
          ) : (
            <span className="order-code">{item.maDonHang}</span>
          )}
        </div>

        <Divider />

        <div className="job-card__content">
          <div className="job-meta">
            <strong> Mã đơn hàng: </strong>
            {item.donHangCT?.donHang?.maDonHang || "N/A"}
          </div>
          <div className="job-meta">
            <strong>Tên sản phẩm:</strong> {item.donHangCT?.sanPham?.tenSP}
          </div>
          <div className="job-meta">
            <strong>Công đoạn đã xong: </strong>
            {item.congDoanHT || "N/A"} - {item.nhanVienHT || "N/A"}
          </div>

          <div className="job-meta">
            <strong>Số lượng: </strong> {item?.soLuongConLai}
          </div>
          <div className="meta-row">
            <span>Hạn: {formatDate(item.ngayGiao)}</span>
            <span>
              <strong> KPI:</strong> {item.kpi} kpi
            </span>
          </div>
        </div>

        {(showButton || showButton2) && (
          <div className="job-card__buttons">
            {showButton && (
              <Button
                color="cyan"
                variant="outlined"
                block
                onClick={() => onButtonClick(item)}
              >
                {textButton}
              </Button>
            )}
            {showButton2 && (
              <Button
                color="green"
                variant="outlined"
                block
                onClick={() => onButtonClick2(item)}
              >
                {textButton2}
              </Button>
            )}
          </div>
        )}
      </Card>
    </>
  );
};

export default JobCard;
