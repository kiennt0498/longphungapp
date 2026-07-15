import { Tag, Avatar, Tooltip } from "antd";
import { getStatusColor, getStatusText } from "./status.utils";
import { formatTimeRange, maskPhone } from "./format.utils";

const renderNhanViens = (list = [], isCustomer) => {
  if (!Array.isArray(list) || list.length === 0) {
    return <div>👤 Chưa phân công</div>;
  }

  console.log(list);
  

  return list.map((nv, index) => (
    <div key={index}>
      👤 {nv.hoTen} -{" "}
      {isCustomer ? maskPhone(nv.sdt) : nv.sdt || "-"}
    </div>
  ));
};

const TimelineItem = ({ item, isCustomer }) => {
  const color = getStatusColor(item.trangThai);

  return (
    <div>
      {/* Title */}
      <div style={{ fontWeight: 600 }}>
        {item.tenCongDoan}{" "}
        <Tag color={color}>{getStatusText(item.trangThai)}</Tag>
      </div>

      {/* Employees (multi-line) */}
      <div style={{ marginTop: 4 }}>
        {renderNhanViens(item.nhanViens, isCustomer)}
      </div>

      {/* Time */}
      <div style={{ marginTop: 4 }}>
        ⏱ {formatTimeRange(item.batDau, item.ketThuc)}
      </div>
    </div>
  );
};

export default TimelineItem;